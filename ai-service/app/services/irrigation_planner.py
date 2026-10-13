import json
import os

import requests
from dotenv import load_dotenv
from google import genai
from pydantic import ValidationError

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


def parse_irrigation_plan(response_text: str) -> dict:
    """Parse and validate an AI-generated irrigation plan."""

    if not isinstance(response_text, str) or not response_text.strip():
        raise ValueError("The AI provider returned an empty response.")

    text = response_text.strip()

    # Some providers may wrap JSON in Markdown despite the prompt.
    if text.startswith("```"):
        lines = text.splitlines()
        if len(lines) >= 3 and lines[-1].strip() == "```":
            text = "\n".join(lines[1:-1]).strip()
            if text.lower().startswith("json"):
                text = text[4:].strip()

    try:
        result = json.loads(text)
    except json.JSONDecodeError as exc:
        raise ValueError(
            "The AI provider did not return valid JSON."
        ) from exc

    if not isinstance(result, dict):
        raise ValueError("The AI provider returned an invalid plan format.")

    required_fields = {
        "shouldIrrigate",
        "recommendedDurationMinutes",
        "reason",
        "confidence",
    }

    if not required_fields.issubset(result):
        raise ValueError("The AI provider returned an incomplete plan.")

    should_irrigate = result["shouldIrrigate"]
    duration = result["recommendedDurationMinutes"]
    reason = result["reason"]
    confidence = result["confidence"]
    considerations = result.get("considerations", [])

    if not isinstance(should_irrigate, bool):
        raise ValueError("The irrigation decision must be a boolean.")

    if (
        not isinstance(duration, int)
        or isinstance(duration, bool)
        or duration < 0
    ):
        raise ValueError(
            "The recommended duration must be a non-negative integer."
        )

    if not should_irrigate and duration != 0:
        raise ValueError(
            "Duration must be zero when irrigation is not recommended."
        )

    if (
        not isinstance(confidence, (int, float))
        or isinstance(confidence, bool)
        or not 0.0 <= confidence <= 1.0
    ):
        raise ValueError("Confidence must be between 0.0 and 1.0.")

    if not isinstance(reason, str) or not reason.strip():
        raise ValueError("The AI provider returned no explanation.")

    if (
        not isinstance(considerations, list)
        or not all(isinstance(item, str) for item in considerations)
    ):
        raise ValueError("Considerations must be a list of strings.")

    return {
        "shouldIrrigate": should_irrigate,
        "recommendedDurationMinutes": duration,
        "reason": reason.strip(),
        "confidence": float(confidence),
        "considerations": considerations,
    }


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

The soil behavior fingerprint represents observed farm behavior.
Do not treat it as scientifically calibrated soil physics.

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

{json.dumps(farm_context.get("learning"), indent=2)}
"""

    response_text = None
    openrouter_error = None

    if AI_PROVIDER == "openrouter":
        try:
            response_text = generate_with_openrouter(prompt)

            print("========== OPENROUTER RAW RESPONSE ==========")
            print(response_text)
            print("=============================================")

            # Validate immediately so refusals and malformed responses
            # trigger the provider fallback below.
            parse_irrigation_plan(response_text)

        except Exception as exc:
            openrouter_error = exc

            print("========== OPENROUTER PLAN FAILED ==========")
            print(str(exc))
            print("Attempting Gemini fallback...")
            print("============================================")

            try:
                response_text = generate_with_gemini(prompt)
            except Exception as gemini_error:
                raise RuntimeError(
                    "Irrigation planning failed: OpenRouter did not return "
                    "a valid plan and Gemini fallback also failed."
                ) from gemini_error

    elif AI_PROVIDER == "gemini":
        response_text = generate_with_gemini(prompt)

    else:
        raise RuntimeError(
            f"Unsupported AI provider: {AI_PROVIDER}. "
            "Supported providers: gemini, openrouter"
        )

    try:
        result = parse_irrigation_plan(response_text)

    except ValueError as exc:
        if openrouter_error is not None:
            raise RuntimeError(
                "Neither OpenRouter nor Gemini returned a valid irrigation plan."
            ) from exc

        raise RuntimeError(
            "The AI provider could not produce a valid irrigation plan."
        ) from exc

    try:
        recommendation = IrrigationRecommendation(
            shouldIrrigate=result["shouldIrrigate"],
            recommendedDurationMinutes=result["recommendedDurationMinutes"],
            reason=result["reason"],
            confidence=result["confidence"],
        )

    except ValidationError as exc:
        raise RuntimeError(
            "The AI provider returned a plan that failed schema validation."
        ) from exc

    return IrrigationPlanResponse(
        farmId=context.farmId,
        recommendation=recommendation,
        considerations=result["considerations"],
    )


def generate_with_gemini(prompt: str) -> str:
    """Generate an irrigation plan using Gemini."""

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
    """Request a JSON irrigation plan from OpenRouter."""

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
            # Some models behind the free router may not support JSON mode.
            # If unsupported, the request fails safely and the existing
            # provider fallback/validation logic handles the failure.
            "response_format": {"type": "json_object"},
            "temperature": 0.2,
        },
        timeout=120,
    )

    if response.status_code != 200:
        raise RuntimeError(
            f"OpenRouter request failed with HTTP {response.status_code}."
        )

    try:
        data = response.json()
        content = data["choices"][0]["message"]["content"]

        if not isinstance(content, str) or not content.strip():
            raise ValueError("OpenRouter returned empty response content.")

        return content.strip()

    except (ValueError, KeyError, IndexError, TypeError) as exc:
        raise RuntimeError(
            "OpenRouter returned an invalid response format."
        ) from exc