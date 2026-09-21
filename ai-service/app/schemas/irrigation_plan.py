from typing import List

from pydantic import BaseModel


class IrrigationRecommendation(BaseModel):
    shouldIrrigate: bool
    recommendedDurationMinutes: int
    reason: str
    confidence: float


class IrrigationPlanResponse(BaseModel):
    farmId: int
    recommendation: IrrigationRecommendation
    considerations: List[str] = []