from fastapi import FastAPI, Request

from app.api.irrigation import router as irrigation_router
from app.schemas.health import HealthResponse


app = FastAPI(title="HydroGuard AI Service")


app.include_router(irrigation_router)


@app.get("/api/health", response_model=HealthResponse)
def health_check():
    return HealthResponse(
        service="HydroGuard AI Service",
        status="UP"
    )
@app.post("/api/debug/echo")
async def debug_echo(request: Request):
    body = await request.body()

    print("========== DEBUG ECHO ==========")
    print("HTTP version:", request.scope.get("http_version"))
    print("Method:", request.method)
    print("Headers:")

    for name, value in request.headers.items():
        print(f"  {name}: {value}")

    print("Content-Length header:",
          request.headers.get("content-length"))

    print("Transfer-Encoding header:",
          request.headers.get("transfer-encoding"))

    print("Raw body length:", len(body))
    print("Raw body:", body)
    print("================================")

    return {
        "received": True,
        "bodyLength": len(body),
        "contentLength": request.headers.get("content-length"),
        "transferEncoding": request.headers.get("transfer-encoding"),
        "httpVersion": request.scope.get("http_version")
    }