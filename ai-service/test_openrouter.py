import os
import requests
from dotenv import load_dotenv

load_dotenv()

api_key = os.getenv("OPENROUTER_API_KEY")

if not api_key:
    raise RuntimeError("OPENROUTER_API_KEY is not configured")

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
                "content": (
                    "You are testing the HydroGuard AI system. "
                    "Reply with exactly one sentence explaining "
                    "whether soil moisture of 83% normally suggests "
                    "immediate irrigation is necessary."
                ),
            }
        ],
    },
    timeout=60,
)

print("HTTP STATUS:", response.status_code)
print("RESPONSE:")
print(response.text)