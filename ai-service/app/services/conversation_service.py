import json
import os

from dotenv import load_dotenv
from google import genai

from app.schemas.conversation import (
    ConversationRequest,
    ConversationResponse,
)


load_dotenv()

GEMINI_API_KEY = os.getenv("GEMINI_API_KEY")

if not GEMINI_API_KEY:
    raise RuntimeError("GEMINI_API_KEY is not configured")


client = genai.Client(api_key=GEMINI_API_KEY)


def process_conversation(
    request: ConversationRequest,
) -> ConversationResponse:

    current_plan = request.currentPlan or {}

    prompt = f"""
You are the HydroGuard Conversational AI Assistant.

Your job is to understand a farmer's request about an irrigation
recommendation or irrigation plan.

You may:

- explain an existing irrigation plan
- modify a proposed irrigation duration
- modify a proposed irrigation time
- explain why irrigation was or was not recommended
- propose saving a plan for later execution
- answer questions about the recommendation

You must NOT:

- control hardware
- issue MQTT commands
- claim that a pump has been switched on or off
- directly execute an irrigation plan

Any modification is only a PROPOSED plan modification.

The farmer must approve a modified irrigation plan before execution.

Possible intents include:

EXPLAIN_PLAN
MODIFY_DURATION
DELAY_IRRIGATION
ADVANCE_IRRIGATION
SAVE_PLAN
GENERAL_QUESTION
UNKNOWN

Current irrigation plan:

{json.dumps(current_plan, indent=2)}

Farmer message:

{request.message}

Interpret the farmer's request carefully.

If the farmer asks to change the plan:

1. Preserve all unchanged values from the current plan.
2. Modify only the values required by the farmer's request.
3. Mark planModified as true.
4. Set requiresApproval to true.
5. Put the complete modified plan in modifiedPlan.

If the farmer only asks for an explanation:

1. Do not modify the plan.
2. Set planModified to false.
3. Set requiresApproval to false.
4. Explain the recommendation clearly.

If the request cannot be safely understood:

1. Use intent UNKNOWN.
2. Do not modify the plan.
3. Ask the farmer for clarification.

Important:

- Never invent missing plan values.
- Never claim that an action has already been executed.
- A proposed change is not an executed change.
- Keep the response understandable to a farmer.
- Return ONLY valid JSON.

The JSON MUST have exactly this structure:

{{
  "intent": "EXPLAIN_PLAN",
  "response": "Explanation or response to the farmer.",
  "planModified": false,
  "modifiedPlan": null,
  "requiresApproval": false,
  "considerations": [
    "Important consideration"
  ]
}}
"""

    interaction = client.interactions.create(
        model="gemini-3.6-flash",
        input=prompt,
    )

    response_text = interaction.output_text.strip()

    result = json.loads(response_text)

    return ConversationResponse(
        farmId=request.farmId,
        intent=result["intent"],
        response=result["response"],
        planModified=result["planModified"],
        modifiedPlan=result.get("modifiedPlan"),
        requiresApproval=result.get("requiresApproval", False),
        considerations=result.get("considerations", []),
    )