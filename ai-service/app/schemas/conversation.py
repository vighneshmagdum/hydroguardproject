from typing import List, Optional

from pydantic import BaseModel


class ConversationRequest(BaseModel):
    farmId: int
    message: str

    currentPlan: Optional[dict] = None
    farmContext: Optional[dict] = None


class ConversationResponse(BaseModel):
    farmId: int

    intent: str

    response: str

    planModified: bool

    modifiedPlan: Optional[dict] = None

    requiresApproval: bool = False

    considerations: List[str] = []