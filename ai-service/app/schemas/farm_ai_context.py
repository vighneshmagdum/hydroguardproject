from datetime import datetime, date, time
from typing import Optional, List

from pydantic import BaseModel


class DeviceContext(BaseModel):
    deviceId: int
    deviceCode: str
    status: Optional[str] = None
    lastSeen: Optional[datetime] = None


class WeatherContext(BaseModel):
    temperature: Optional[float] = None
    humidity: Optional[float] = None
    precipitationProbability: Optional[float] = None
    rainfall: Optional[float] = None
    windSpeed: Optional[float] = None
    evapotranspiration: Optional[float] = None
    observedAt: Optional[datetime] = None


class TelemetryContext(BaseModel):
    soilMoisturePercentage: Optional[float] = None
    pumpState: Optional[bool] = None
    solenoidValveState: Optional[bool] = None
    waterFlowInProgress: Optional[bool] = None
    timestamp: Optional[datetime] = None


class IrrigationContext(BaseModel):
    startedAt: Optional[datetime] = None
    endedAt: Optional[datetime] = None
    durationSeconds: Optional[int] = None
    waterUsedMillilitres: Optional[float] = None
    completed: Optional[bool] = None


class ScheduleContext(BaseModel):
    startTime: time
    durationMinutes: int
    scheduleType: str
    scheduledDate: Optional[date] = None
    daysOfWeek: Optional[str] = None
    enabled: bool
    currentlyRunning: bool

class LearningContext(BaseModel):
    totalAiPlans: int = 0
    executedPlans: int = 0
    completedPlans: int = 0
    failedPlans: int = 0
    completionRate: float = 0.0
    averageRecommendedDurationMinutes: float = 0.0
    averageActualDurationSeconds: float = 0.0
    averageAiConfidence: float = 0.0
    outcomeTrend: str = "NO_DATA"

class FarmAiContext(BaseModel):
    farmId: int
    farmName: str
    farmLocation: Optional[str] = None
    cropType: Optional[str] = None
    soilType: Optional[str] = None
    area: Optional[float] = None
    device: Optional[DeviceContext] = None
    weather: Optional[WeatherContext] = None
    telemetry: Optional[TelemetryContext] = None
    recentIrrigationSessions: List[IrrigationContext] = []
    irrigationSchedules: List[ScheduleContext] = []
    learning: Optional[LearningContext] = None