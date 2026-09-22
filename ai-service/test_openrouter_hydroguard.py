import json
import os
import requests
from dotenv import load_dotenv

load_dotenv()

api_key = os.getenv("OPENROUTER_API_KEY")

if not api_key:
    raise RuntimeError("OPENROUTER_API_KEY is not configured")

farm_context = {
    "farmId": 1,
    "farmName": "HydroGuard Test Farm",
    "farmLocation": "Kolhapur",
    "cropType": "Tomato",
    "soilType": "Loamy",
    "area": 500,
    "device": {
        "deviceId": 2,
        "deviceCode": "7f3c2a91-6d84-4b17-9e52-81a6c4d730fb",
        "status": "ONLINE"
    },
    "weather": {
        "temperature": 28.0,
        "humidity": 70.0,
        "precipitationProbability": 10.0,
        "rainfall": 0.0,
        "windSpeed": 8.0,
        "evapotranspiration": 0.0
    },
    "telemetry": {
        "soilMoisturePercentage": 83.01,
        "pumpState": True,
        "solenoidValveState": True,
        "waterFlowInProgress": True
    },
    "recentIrrigationSessions": [
        {
            "durationSeconds": 60,
            "waterUsedMillilitres": 8500,
            "completed": True
        },
        {
            "durationSeconds": 60,
            "waterUsedMillilitres": None,
            "completed": True
        }
    ],
    "irrigationSchedules": [
        {
            "startTime": "18:00:00",
            "durationMinutes": 10,
            "scheduleType": "ONCE",
            "scheduledDate": None,
            "daysOfWeek": None,
            "enabled": True,
            "currentlyRunning": True
        }
    ]
}

soil_fingerprint = {
    "farmId": 1,
    "absorptionRate": 0.83,
    "retentionScore": 0.12,
    "dryingRate": 0.88,
    "irrigationEfficiency": 0.10,
    "profileType": "FAST_DRYING",
    "confidence": 0.60,
    "dataPointsUsed": 5
}

history_analysis = {
    "farmId": 1,
    "totalSessions": 5,
    "completedSessions": 5,
    "incompleteSessions": 0,
    "totalDurationSeconds": 360,
    "averageDurationSeconds": 72,
    "knownWaterUsageMillilitres": 8500,
    "sessionsWithKnownWaterUsage": 1,
    "recentSessionsCount": 5,
    "irrigationFrequencyPerDay": 0.26,
    "trend": "INCREASING_FREQUENCY",
    "confidence": 0.50
}

prompt = f"""
You are the HydroGuard Irrigation Planning AI.

Analyze the complete farm context and determine whether irrigation
is currently appropriate.

Consider:
- crop type
- soil type
- farm area
- current soil moisture
- pump state
- solenoid valve state
- water-flow state
- weather
- rainfall
- precipitation probability
- temperature
- humidity
- wind speed
- evapotranspiration
- recent irrigation sessions
- irrigation schedule
- whether irrigation is already running
- soil behavior fingerprint
- irrigation history
- irrigation frequency and trend

Do NOT make the decision using one fixed soil-moisture threshold alone.

Important rules:
1. Do not control hardware.
2. Do not issue MQTT commands.
3. Consider whether irrigation is already running.
4. Consider recent irrigation history.
5. Consider weather and rainfall.
6. Consider the soil behavior fingerprint.
7. Do not over-rely on low-confidence fingerprint data.
8. Give an explainable reason.
9. Confidence must be between 0.0 and 1.0.
10. Recommended duration must be a non-negative integer.
11. If irrigation is not appropriate, recommended duration must be 0.
12. Return ONLY valid JSON.
13. Do not use Markdown code fences.
14. The JSON must contain exactly these fields:

{{
  "shouldIrrigate": true,
  "recommendedDurationMinutes": 10,
  "reason": "Explanation",
  "confidence": 0.85,
  "considerations": [
    "Important condition considered"
  ]
}}

Farm context:
{json.dumps(farm_context, indent=2)}

Soil behavior fingerprint:
{json.dumps(soil_fingerprint, indent=2)}

Irrigation history analysis:
{json.dumps(history_analysis, indent=2)}
"""

response = requests.post(
    "https://openrouter.ai/api/v1/chat/completions",
    headers={
        "Authorization": f"Bearer {api_key}",
        "Content-Type": "application/json",
    },
    json={
        "model": "openrouter/free",
        "messages": [
            {
                "role": "user",
                "content": prompt
            }
        ],
    },
    timeout=120,
)

print("HTTP STATUS:", response.status_code)

if response.status_code != 200:
    print("RESPONSE:")
    print(response.text)
    raise SystemExit(1)

data = response.json()

print("\nMODEL USED:")
print(data.get("model"))

content = data["choices"][0]["message"]["content"]

print("\nMODEL RAW OUTPUT:")
print(content)

print("\nJSON VALIDATION:")

try:
    result = json.loads(content)

    required_fields = {
        "shouldIrrigate",
        "recommendedDurationMinutes",
        "reason",
        "confidence",
        "considerations",
    }

    missing = required_fields - set(result.keys())

    if missing:
        print("FAIL - Missing fields:", missing)
    else:
        print("PASS - Required fields present")

        if not isinstance(result["shouldIrrigate"], bool):
            print("FAIL - shouldIrrigate is not boolean")
        elif not isinstance(result["recommendedDurationMinutes"], int):
            print("FAIL - duration is not integer")
        elif not isinstance(result["confidence"], (int, float)):
            print("FAIL - confidence is not numeric")
        elif not 0 <= result["confidence"] <= 1:
            print("FAIL - confidence outside 0.0-1.0")
        else:
            print("PASS - Data types and confidence range are valid")

except json.JSONDecodeError as e:
    print("FAIL - Model did not return valid JSON")
    print("JSON ERROR:", e)