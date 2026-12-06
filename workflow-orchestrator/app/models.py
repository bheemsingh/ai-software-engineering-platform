from typing import Any, Literal
from pydantic import BaseModel, Field, ConfigDict
from uuid import UUID

class WorkflowCreateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    request: str = Field(min_length=5, max_length=20000)
    project_id: UUID | None = None
    provider: str | None = None
    model: str | None = None
    requires_approval: bool = False
    metadata: dict[str, Any] = Field(default_factory=dict)

class WorkflowStep(BaseModel):
    key: str = Field(pattern=r"^[a-zA-Z0-9_-]{1,64}$")
    name: str = Field(min_length=1, max_length=160)
    agent_key: str = Field(min_length=1, max_length=80)
    instruction: str = Field(min_length=1, max_length=4000)
    depends_on: list[str] = Field(default_factory=list)
    max_attempts: int = Field(default=2, ge=1, le=4)

class WorkflowPlan(BaseModel):
    title: str = Field(min_length=1, max_length=200)
    summary: str = Field(min_length=1, max_length=2000)
    steps: list[WorkflowStep] = Field(min_length=1, max_length=8)

class WorkflowRunResponse(BaseModel):
    workflow_id: UUID
    status: str
    title: str | None = None
    plan: dict[str, Any] | None = None
    outputs: dict[str, Any] = Field(default_factory=dict)
    error: str | None = None
    created_at: str | None = None
    updated_at: str | None = None
