import json
import os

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

if not GEMINI_API_KEY:
    raise RuntimeError("GEMINI_API_KEY is not configured")

client = genai.Client(api_key=GEMINI_API_KEY)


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
11. Give an explainable reason.
12. Confidence must be between 0.0 and 1.0.
13. Recommended duration must be a non-negative integer.
14. If irrigation is not appropriate, recommended duration should be 0.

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
"""

    interaction = client.interactions.create(
        model="gemini-3.6-flash",
        input=prompt,
    )

    response_text = interaction.output_text.strip()

    print("========== GEMINI RAW RESPONSE ==========")
    print(response_text)
    print("==========================================")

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