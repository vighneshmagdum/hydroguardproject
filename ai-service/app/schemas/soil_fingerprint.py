from typing import Optional

from pydantic import BaseModel


class SoilBehaviorFingerprint(BaseModel):
    farmId: int

    absorptionRate: Optional[float] = None
    retentionScore: Optional[float] = None
    dryingRate: Optional[float] = None
    irrigationEfficiency: Optional[float] = None

    profileType: Optional[str] = None
    confidence: float = 0.0

    dataPointsUsed: int = 0