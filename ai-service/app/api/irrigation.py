from fastapi import APIRouter, Request

from app.schemas.farm_ai_context import FarmAiContext
from app.schemas.irrigation_plan import IrrigationPlanResponse
from app.services.irrigation_planner import generate_irrigation_plan
from app.schemas.soil_fingerprint import SoilBehaviorFingerprint
from app.services.soil_fingerprint_service import generate_soil_fingerprint
from app.schemas.irrigation_history_analysis import IrrigationHistoryAnalysis
from app.services.irrigation_history_service import analyze_irrigation_history
from app.schemas.conversation import (
    ConversationRequest,
    ConversationResponse,
)
from app.services.conversation_service import process_conversation

router = APIRouter(
    prefix="/api/irrigation",
    tags=["Irrigation"]
)


@router.post("/plan", response_model=IrrigationPlanResponse)
async def generate_plan(
    request: Request,
    context: FarmAiContext
) -> IrrigationPlanResponse:

    print("========== FASTAPI REQUEST RECEIVED ==========")
    print("Content-Type:", request.headers.get("content-type"))
    print("Content-Length:", request.headers.get("content-length"))
    print("==============================================")

    return generate_irrigation_plan(context)

@router.post(
    "/soil-fingerprint",
    response_model=SoilBehaviorFingerprint
)
def generate_soil_fingerprint_endpoint(
    context: FarmAiContext,
) -> SoilBehaviorFingerprint:

    return generate_soil_fingerprint(context)

@router.post(
    "/history-analysis",
    response_model=IrrigationHistoryAnalysis
)
def analyze_history_endpoint(
    context: FarmAiContext,
) -> IrrigationHistoryAnalysis:

    return analyze_irrigation_history(context)

@router.post(
    "/conversation",
    response_model=ConversationResponse
)
def conversation_endpoint(
    request: ConversationRequest,
) -> ConversationResponse:

    return process_conversation(request)