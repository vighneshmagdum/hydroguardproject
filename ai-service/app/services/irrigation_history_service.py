from datetime import datetime
from statistics import mean

from app.schemas.farm_ai_context import FarmAiContext
from app.schemas.irrigation_history_analysis import IrrigationHistoryAnalysis


def analyze_irrigation_history(
    context: FarmAiContext,
) -> IrrigationHistoryAnalysis:

    sessions = context.recentIrrigationSessions

    total_sessions = len(sessions)

    completed_sessions = [
        session
        for session in sessions
        if session.completed
    ]

    completed_count = len(completed_sessions)
    incomplete_count = total_sessions - completed_count

    durations = [
        session.durationSeconds
        for session in completed_sessions
        if session.durationSeconds is not None
        and session.durationSeconds > 0
    ]

    total_duration_seconds = sum(durations)

    average_duration_seconds = (
        round(mean(durations), 2)
        if durations
        else 0.0
    )

    known_water_usage = [
        session.waterUsedMillilitres
        for session in completed_sessions
        if session.waterUsedMillilitres is not None
        and session.waterUsedMillilitres > 0
    ]

    known_water_usage_millilitres = round(
        sum(known_water_usage),
        2,
    )

    sessions_with_known_water_usage = len(
        known_water_usage
    )

    recent_sessions_count = len(
        [
            session
            for session in sessions
            if session.startedAt is not None
        ]
    )

    irrigation_frequency_per_day = _calculate_frequency(
        sessions
    )

    trend = _determine_trend(
        sessions
    )

    confidence = _calculate_confidence(
        total_sessions=total_sessions,
        completed_sessions=completed_count,
    )

    return IrrigationHistoryAnalysis(
        farmId=context.farmId,
        totalSessions=total_sessions,
        completedSessions=completed_count,
        incompleteSessions=incomplete_count,
        totalDurationSeconds=total_duration_seconds,
        averageDurationSeconds=average_duration_seconds,
        knownWaterUsageMillilitres=known_water_usage_millilitres,
        sessionsWithKnownWaterUsage=sessions_with_known_water_usage,
        recentSessionsCount=recent_sessions_count,
        irrigationFrequencyPerDay=irrigation_frequency_per_day,
        trend=trend,
        confidence=confidence,
    )


def _calculate_frequency(
    sessions,
) -> float | None:

    timestamps = [
        session.startedAt
        for session in sessions
        if session.startedAt is not None
    ]

    if len(timestamps) < 2:
        return None

    earliest = min(timestamps)
    latest = max(timestamps)

    elapsed_seconds = (
        latest - earliest
    ).total_seconds()

    elapsed_days = elapsed_seconds / 86400

    if elapsed_days <= 0:
        return None

    return round(
        len(timestamps) / elapsed_days,
        2,
    )


def _determine_trend(
    sessions,
) -> str:

    timestamps = [
        session.startedAt
        for session in sessions
        if session.startedAt is not None
    ]

    if len(timestamps) < 3:
        return "INSUFFICIENT_DATA"

    timestamps.sort()

    recent = timestamps[-3:]
    older = timestamps[:-3]

    if not older:
        return "INSUFFICIENT_DATA"

    recent_span = (
        recent[-1] - recent[0]
    ).total_seconds()

    older_span = (
        older[-1] - older[0]
    ).total_seconds()

    if older_span <= 0:
        return "STABLE"

    recent_interval = recent_span / max(
        len(recent) - 1,
        1,
    )

    older_interval = older_span / max(
        len(older) - 1,
        1,
    )

    if recent_interval < older_interval * 0.7:
        return "INCREASING_FREQUENCY"

    if recent_interval > older_interval * 1.3:
        return "DECREASING_FREQUENCY"

    return "STABLE"


def _calculate_confidence(
    total_sessions: int,
    completed_sessions: int,
) -> float:

    if total_sessions == 0:
        return 0.0

    completion_ratio = (
        completed_sessions / total_sessions
    )

    data_confidence = min(
        total_sessions / 10,
        1.0,
    )

    return round(
        data_confidence * completion_ratio,
        2,
    )