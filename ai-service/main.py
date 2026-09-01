from fastapi import FastAPI

from app.schemas.health import HealthResponse


app = FastAPI(title="HydroGuard AI Service")


@app.get("/api/health", response_model=HealthResponse)
def health_check():
    return HealthResponse(
        service="HydroGuard AI Service",
        status="UP"
    )