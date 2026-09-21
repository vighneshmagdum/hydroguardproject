from typing import Optional

from pydantic import BaseModel


class IrrigationHistoryAnalysis(BaseModel):
    farmId: int

    totalSessions: int
    completedSessions: int
    incompleteSessions: int

    totalDurationSeconds: int
    averageDurationSeconds: float

    knownWaterUsageMillilitres: float
    sessionsWithKnownWaterUsage: int

    recentSessionsCount: int
    irrigationFrequencyPerDay: Optional[float] = None

    trend: str
    confidence: float