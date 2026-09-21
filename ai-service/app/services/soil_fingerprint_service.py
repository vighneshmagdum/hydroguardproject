from statistics import mean
from typing import List

from app.schemas.farm_ai_context import FarmAiContext
from app.schemas.soil_fingerprint import SoilBehaviorFingerprint


def generate_soil_fingerprint(
    context: FarmAiContext,
) -> SoilBehaviorFingerprint:

    sessions = context.recentIrrigationSessions

    # We need historical telemetry/session data to calculate
    # meaningful behavioral characteristics.
    if len(sessions) < 2:
        return SoilBehaviorFingerprint(
            farmId=context.farmId,
            profileType="INSUFFICIENT_DATA",
            confidence=0.0,
            dataPointsUsed=len(sessions),
        )

    completed_sessions = [
        session
        for session in sessions
        if session.completed
        and session.durationSeconds is not None
        and session.durationSeconds > 0
    ]

    if not completed_sessions:
        return SoilBehaviorFingerprint(
            farmId=context.farmId,
            profileType="INSUFFICIENT_DATA",
            confidence=0.0,
            dataPointsUsed=0,
        )

    durations = [
        session.durationSeconds
        for session in completed_sessions
    ]

    average_duration = mean(durations)

    # Current telemetry provides the latest soil-moisture state.
    current_moisture = None

    if context.telemetry is not None:
        current_moisture = context.telemetry.soilMoisturePercentage

    # Initial behavioral indicators.
    #
    # These are intentionally heuristic and data-derived.
    # They are not claimed to be physical soil measurements.

    absorption_rate = None
    retention_score = None
    drying_rate = None
    irrigation_efficiency = None

    if current_moisture is not None:

        # Higher moisture after irrigation indicates stronger
        # observed moisture response.
        absorption_rate = round(
            min(max(current_moisture / 100.0, 0.0), 1.0),
            3,
        )

        # Longer average intervals/durations are treated only as
        # a behavioral indicator until richer historical telemetry
        # is available.
        retention_score = round(
            min(max(average_duration / 600.0, 0.0), 1.0),
            3,
        )

        drying_rate = round(
            1.0 - retention_score,
            3,
        )

        irrigation_efficiency = round(
            absorption_rate * retention_score,
            3,
        )

    profile_type = _classify_profile(
        retention_score=retention_score,
        drying_rate=drying_rate,
    )

    confidence = _calculate_confidence(
        data_points=len(completed_sessions),
    )

    return SoilBehaviorFingerprint(
        farmId=context.farmId,
        absorptionRate=absorption_rate,
        retentionScore=retention_score,
        dryingRate=drying_rate,
        irrigationEfficiency=irrigation_efficiency,
        profileType=profile_type,
        confidence=confidence,
        dataPointsUsed=len(completed_sessions),
    )


def _classify_profile(
    retention_score: float | None,
    drying_rate: float | None,
) -> str:

    if retention_score is None or drying_rate is None:
        return "INSUFFICIENT_DATA"

    if retention_score >= 0.7:
        return "HIGH_RETENTION"

    if drying_rate >= 0.6:
        return "FAST_DRYING"

    return "BALANCED"


def _calculate_confidence(
    data_points: int,
) -> float:

    if data_points <= 0:
        return 0.0

    if data_points >= 10:
        return 0.9

    return round(
        min(0.3 + (data_points * 0.06), 0.9),
        2,
    )