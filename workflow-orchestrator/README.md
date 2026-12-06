# Module 8 – Workflow Orchestration and Master Agent

A separate Python service that uses LangGraph to plan, coordinate and persist multi-step AI workflows. It reuses the existing Quarkus Module 6 LLM API and the same PostgreSQL database.

## Architecture and boundaries

- **Master Agent:** asks the existing Quarkus LLM endpoint to produce a bounded JSON execution plan.
- **Plan validation:** validates unique step keys, dependency ordering, step count and retry bounds before execution.
- **Specialist execution:** each step invokes the existing `/api/v1/llm/chat/completions` endpoint with its role and instruction. Independent steps execute concurrently, respecting dependencies.
- **Durable graph state:** LangGraph `PostgresSaver` persists checkpoints in PostgreSQL.
- **Workflow records:** `workflow_runs` stores status, request, plan, outputs and timestamps.
- **Human approval:** workflows configured with `requires_approval=true` pause after planning. A reviewer must approve before execution.
- **Recovery:** a paused approval workflow can resume from its LangGraph checkpoint after service restart.

### Important integration limitation

The current Module 4 Agent Runtime handlers are starter adapters and explicitly do not invoke LLMs or tools. Therefore Module 8 invokes Module 6's LLM API for each specialist step rather than claiming to dispatch fully implemented LLM-backed Module 4 agents. The `agent_key` is the specialist role identifier in this release. Tool execution through Module 5 is not automatically enabled by the planner. Add explicit, permission-checked tool adapters before allowing tools in generated plans.

This service does not execute shell commands, modify repositories, commit code, deploy infrastructure, or perform other irreversible actions. Those require dedicated sandboxing and approval integrations.

## Prerequisites

- Python 3.11+ (Docker image uses Python 3.12)
- Existing Modules 1–7 Quarkus backend running on port 8080
- Existing PostgreSQL database with Modules 1–7 migrations applied
- An LLM provider configured in the Quarkus service

## Run locally on Windows PowerShell

Open a terminal in `workflow-orchestrator`:

```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
```

Set environment variables in the current PowerShell session (adjust credentials/host as required):

```powershell
$env:DATABASE_URL = "postgresql://platform:platform_dev_password@localhost:5432/ai_platform"
$env:PLATFORM_API_URL = "http://localhost:8080"
$env:LLM_PROVIDER = "openai"
$env:LLM_MODEL = "gpt-4o-mini"
uvicorn app.main:app --host 0.0.0.0 --port 8090 --reload
```

Health: `http://localhost:8090/health`
OpenAPI: `http://localhost:8090/docs`

## API workflow

1. Create a workflow:

```powershell
$body = @{
  request = "Analyze a new feature requirement, propose an architecture, create implementation tasks, and validate the proposal."
  provider = "openai"
  model = "gpt-4o-mini"
  requires_approval = $true
} | ConvertTo-Json -Depth 8
$workflow = Invoke-RestMethod -Uri "http://localhost:8090/api/v1/workflows" -Method POST -ContentType "application/json" -Body $body
$id = $workflow.workflow_id
```

2. Start planning:

```powershell
Invoke-RestMethod -Uri "http://localhost:8090/api/v1/workflows/$id/execute" -Method POST
```

3. Poll status until `WAITING_APPROVAL`:

```powershell
Invoke-RestMethod -Uri "http://localhost:8090/api/v1/workflows/$id" | ConvertTo-Json -Depth 15
```

4. Approve the plan:

```powershell
$approval = @{ approved = $true; comments = "Plan reviewed" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8090/api/v1/workflows/$id/approve" -Method POST -ContentType "application/json" -Body $approval | ConvertTo-Json -Depth 20
```

Use `approved = $false` to reject the plan.

## Other endpoints

- `POST /api/v1/workflows` – create
- `GET /api/v1/workflows?limit=50` – list
- `GET /api/v1/workflows/{id}` – details and results
- `POST /api/v1/workflows/{id}/execute` – queue execution
- `POST /api/v1/workflows/{id}/approve` – approve/reject and resume
- `POST /api/v1/workflows/{id}/cancel` – cancel before active execution

## Tests

```powershell
pip install pytest
pytest -q
```

## Operational notes

- `workflow_runs` is created by the service on startup. LangGraph checkpoint tables are initialized by `PostgresSaver.setup()`.
- Run only one orchestrator replica until distributed execution claiming/locking is added. The background task mechanism is intentionally a small starter; for multi-replica production use a durable queue/worker system.
- API authentication/authorization, tenant isolation, rate limits, execution quotas and reviewer identity are not implemented. Do not expose this service publicly without adding them.
- Active execution cancellation, per-step streaming, tool approvals and agent-instance dispatch are follow-up enhancements.
- The same provider/model settings and LLM usage tracking apply because all model calls go through the existing Quarkus Module 6 endpoint.
