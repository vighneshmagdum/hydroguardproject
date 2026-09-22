import json
import os

import requests
from dotenv import load_dotenv
from google import genai

from app.schemas.farm_ai_context import FarmAiContext
from app.schemas.irrigation_plan import (
    IrrigationPlanResponse,
    IrrigationRecommendation,
)
from app.services.irrigation_history_service import analyze_irrigation_history
from app.services.soil_fingerprint_service import generate_soil_fingerprint


load_dotenv()

GEMINI_API_KEY = os.getenv("GEMINI_API_KEY")
OPENROUTER_API_KEY = os.getenv("OPENROUTER_API_KEY")
AI_PROVIDER = os.getenv("HYDROGUARD_AI_PROVIDER", "gemini").lower()


gemini_client = None

if GEMINI_API_KEY:
    gemini_client = genai.Client(api_key=GEMINI_API_KEY)


def generate_irrigation_plan(
    context: FarmAiContext,
) -> IrrigationPlanResponse:

    farm_context = context.model_dump(mode="json")

    history_analysis = analyze_irrigation_history(context)
    history_analysis_data = history_analysis.model_dump(mode="json")

    soil_fingerprint = generate_soil_fingerprint(context)
    soil_fingerprint_data = soil_fingerprint.model_dump(mode="json")

    prompt = f"""
You are the HydroGuard Irrigation Planning AI.

Analyze the complete farm context and the dynamically generated
soil behavior fingerprint below.

Determine whether irrigation is currently appropriate.

Consider ALL relevant information, including:

- crop type
- soil type
- farm area
- current soil moisture
- current pump state
- current solenoid valve state
- current water-flow state
- weather conditions
- rainfall
- precipitation probability
- temperature
- humidity
- wind speed
- evapotranspiration
- recent irrigation sessions
- irrigation schedules
- whether irrigation is already running
- soil behavior fingerprint
- observed absorption behavior
- observed moisture retention behavior
- observed drying behavior
- irrigation efficiency
- fingerprint confidence
- irrigation history analysis
- irrigation frequency
- recent irrigation trend
- irrigation history confidence
- AI learning history
- previous AI plan execution outcomes
- AI plan completion rate
- average AI recommendation duration
- average actual irrigation duration
- historical AI confidence
- historical outcome trend

The AI learning history represents observed outcomes from
previous AI irrigation plans.

Use AI learning history as historical evidence, not as a
guarantee about the current irrigation requirement.

In particular:

- A high completion rate means previous approved executions
  generally completed successfully.
- A low completion rate or failed executions may indicate that
  previous recommendations or execution conditions require
  additional caution.
- Compare average recommended duration with average actual
  irrigation duration when considering historical behavior.
- Historical AI confidence describes the confidence of previous
  recommendations. It is not evidence that the current
  recommendation should have the same confidence.
- An outcome trend of NO_DATA means there is insufficient
  historical AI execution data.
- Do not increase irrigation duration merely because historical
  actual duration was longer than historical recommended duration.
- Do not treat learning statistics as physical soil measurements.
- Current telemetry, weather, irrigation history, schedules,
  and the soil behavior fingerprint remain important inputs.
- Never use learning history by itself to decide that irrigation
  is required.

The soil behavior fingerprint represents observed farm behavior.Do not treat it as scientifically calibrated soil physics.

Do NOT make the decision using one fixed soil-moisture threshold alone.

Reason about the overall condition.

Important rules:

1. Do not control hardware.
2. Do not issue MQTT commands.
3. Do not assume irrigation is required only because soil moisture is low.
4. If irrigation is already running, take that into account.
5. Consider recent irrigation history to avoid unnecessary watering.
6. Consider weather and rainfall conditions.
7. Consider existing irrigation schedules.
8. Consider the soil behavior fingerprint when making the recommendation.
9. If fingerprint confidence is low, do not over-rely on it.
10. Consider irrigation history confidence when making the recommendation.
11. Consider AI learning history when making the recommendation.
12. Give an explainable reason.
13. Confidence must be between 0.0 and 1.0.
14. Recommended duration must be a non-negative integer.
15. If irrigation is not appropriate, recommended duration should be 0.
16. The recommendation must never be interpreted as a direct hardware command.
17. Do not instruct the user or backend to publish MQTT commands.
18. Do not use the recommendation to directly control any hardware.
19. Do not make decisions based solely on historical data.
20. Always consider the current context and conditions.

Return ONLY valid JSON.
Do not wrap the JSON in Markdown code fences.
Do not include any text before or after the JSON.

The JSON MUST have exactly this structure:

{{
  "shouldIrrigate": true,
  "recommendedDurationMinutes": 10,
  "reason": "Explanation of the recommendation.",
  "confidence": 0.85,
  "considerations": [
    "Important condition considered"
  ]
}}

Farm context:

{json.dumps(farm_context, indent=2)}

Soil behavior fingerprint:

{json.dumps(soil_fingerprint_data, indent=2)}

Irrigation history analysis:

{json.dumps(history_analysis_data, indent=2)}

AI learning history:

{json.dumps(
    farm_context.get("learning"),
    indent=2
)}
"""

    if AI_PROVIDER == "openrouter":
        try:
            response_text = generate_with_openrouter(prompt)

            print("========== OPENROUTER RAW RESPONSE ==========")
            print(response_text)
            print("=============================================")

        except Exception as openrouter_error:
            print("========== OPENROUTER FAILED ==========")
            print(str(openrouter_error))
            print("Falling back to Gemini...")
            print("=======================================")

            response_text = generate_with_gemini(prompt)

    elif AI_PROVIDER == "gemini":
        response_text = generate_with_gemini(prompt)

    else:
        raise RuntimeError(
            f"Unsupported AI provider: {AI_PROVIDER}. "
            f"Supported providers: gemini, openrouter"
        )

    result = json.loads(response_text)

    recommendation = IrrigationRecommendation(
        shouldIrrigate=result["shouldIrrigate"],
        recommendedDurationMinutes=result["recommendedDurationMinutes"],
        reason=result["reason"],
        confidence=result["confidence"],
    )

    return IrrigationPlanResponse(
        farmId=context.farmId,
        recommendation=recommendation,
        considerations=result.get("considerations", []),
    )


def generate_with_gemini(prompt: str) -> str:

    if not gemini_client:
        raise RuntimeError("GEMINI_API_KEY is not configured")

    interaction = gemini_client.interactions.create(
        model="gemini-3.6-flash",
        input=prompt,
    )

    response_text = interaction.output_text.strip()

    print("========== GEMINI RAW RESPONSE ==========")
    print(response_text)
    print("==========================================")

    return response_text


def generate_with_openrouter(prompt: str) -> str:

    if not OPENROUTER_API_KEY:
        raise RuntimeError("OPENROUTER_API_KEY is not configured")

    response = requests.post(
        "https://openrouter.ai/api/v1/chat/completions",
        headers={
            "Authorization": f"Bearer {OPENROUTER_API_KEY}",
            "Content-Type": "application/json",
        },
        json={
            "model": "openrouter/free",
            "messages": [
                {
                    "role": "user",
                    "content": prompt,
                }
            ],
        },
        timeout=120,
    )

    if response.status_code != 200:
        raise RuntimeError(
            f"OpenRouter request failed with HTTP "
            f"{response.status_code}: {response.text}"
        )

    data = response.json()

    try:
        return data["choices"][0]["message"]["content"].strip()
    except (KeyError, IndexError, TypeError) as exc:
        raise RuntimeError(
            "OpenRouter returned an unexpected response format."
        ) from exc