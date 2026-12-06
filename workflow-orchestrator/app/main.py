from contextlib import asynccontextmanager
from datetime import datetime, timezone
from uuid import UUID, uuid4
from fastapi import FastAPI, HTTPException, BackgroundTasks, Query
from langgraph.types import Command
from . import persistence
from .config import LLM_PROVIDER, LLM_MODEL
from .models import WorkflowCreateRequest
from .graph import create_checkpointer, build_graph, invoke_new, resume_graph

graph = None
checkpointer_cm = None

@asynccontextmanager
async def lifespan(app: FastAPI):
    global graph, checkpointer_cm
    persistence.init_db()
    checkpointer_cm, saver = create_checkpointer()
    graph = build_graph(saver)
    yield
    if checkpointer_cm:
        checkpointer_cm.__exit__(None, None, None)

app = FastAPI(title="AI Engineering Platform - Workflow Orchestrator",
              version="0.8.0", lifespan=lifespan,
              description="LangGraph Master Agent and durable workflow orchestration service")

@app.get("/health")
def health():
    return {"status": "UP", "service": "workflow-orchestrator", "module": 8}

@app.post("/api/v1/workflows", status_code=201)
def create_workflow(request: WorkflowCreateRequest):
    workflow_id = uuid4()
    provider = request.provider or LLM_PROVIDER
    model = request.model or LLM_MODEL
    persistence.create_run(workflow_id, request.model_dump(mode="json"), provider, model)
    return persistence.to_dict(persistence.get_run(workflow_id))

def _start_execution(workflow_id: UUID):
    row = persistence.get_run(workflow_id)
    if not row or row["status"] != "QUEUED":
        return
    persistence.update_run(workflow_id, status="RUNNING")
    state = {
        "workflow_id": str(workflow_id), "request": row["request_text"],
        "provider": row["provider"], "model": row["model"],
        "requires_approval": row["requires_approval"], "outputs": {}, "status": "RUNNING"
    }
    try:
        result = invoke_new(graph, state)
        if result.get("__interrupt__"):
            persistence.update_run(workflow_id, status="WAITING_APPROVAL")
        elif result.get("status") == "FAILED":
            persistence.update_run(workflow_id, status="FAILED", error_message=result.get("error", "Workflow planning failed"))
    except Exception as exc:
        persistence.update_run(workflow_id, status="FAILED", error_message=str(exc)[:2000])

@app.post("/api/v1/workflows/{workflow_id}/execute", status_code=202)
def execute_workflow(workflow_id: UUID, background_tasks: BackgroundTasks):
    row = persistence.get_run(workflow_id)
    if not row:
        raise HTTPException(404, "Workflow not found")
    if row["status"] not in ("CREATED",):
        raise HTTPException(409, f"Workflow cannot be executed from status {row['status']}")
    persistence.update_run(workflow_id, status="QUEUED")
    background_tasks.add_task(_start_execution, workflow_id)
    return {"workflow_id": workflow_id, "status": "QUEUED", "message": "Workflow execution accepted"}

@app.get("/api/v1/workflows")
def list_workflows(limit: int = Query(default=50, ge=1, le=200)):
    return [persistence.to_dict(row) for row in persistence.list_runs(limit)]

@app.get("/api/v1/workflows/{workflow_id}")
def get_workflow(workflow_id: UUID):
    row = persistence.get_run(workflow_id)
    if not row:
        raise HTTPException(404, "Workflow not found")
    return persistence.to_dict(row)

@app.post("/api/v1/workflows/{workflow_id}/approve")
def approve_workflow(workflow_id: UUID, decision: dict):
    row = persistence.get_run(workflow_id)
    if not row:
        raise HTTPException(404, "Workflow not found")
    if row["status"] != "WAITING_APPROVAL":
        raise HTTPException(409, f"Workflow is not waiting for approval (status={row['status']})")
    approved = decision.get("approved")
    if not isinstance(approved, bool):
        raise HTTPException(400, "'approved' must be a boolean")
    try:
        result = resume_graph(graph, str(workflow_id), approved, str(decision.get("comments", ""))[:2000])
        if result.get("status") == "REJECTED":
            persistence.update_run(workflow_id, status="REJECTED")
        elif result.get("status") == "FAILED":
            persistence.update_run(workflow_id, status="FAILED", error_message=result.get("error", "Workflow failed"))
        return persistence.to_dict(persistence.get_run(workflow_id))
    except Exception as exc:
        persistence.update_run(workflow_id, status="FAILED", error_message=str(exc)[:2000])
        raise HTTPException(500, "Unable to resume workflow") from exc

@app.post("/api/v1/workflows/{workflow_id}/cancel")
def cancel_workflow(workflow_id: UUID):
    row = persistence.get_run(workflow_id)
    if not row:
        raise HTTPException(404, "Workflow not found")
    if row["status"] not in ("CREATED", "QUEUED", "PLANNED", "WAITING_APPROVAL"):
        raise HTTPException(409, f"Workflow cannot be cancelled from status {row['status']}")
    persistence.update_run(workflow_id, status="CANCELLED")
    return persistence.to_dict(persistence.get_run(workflow_id))
