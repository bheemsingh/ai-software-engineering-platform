# AI Software Engineering Platform – Foundation

Greenfield multi-module Maven project using Java 21 and Quarkus.

## Included implementation (Modules 1–7)

This is the cumulative project ZIP: it includes the foundation and all implementation modules through Module 7.

- **Modules 1–2 – Foundation:** Maven multi-module structure, common/domain models, Quarkus application, project/agent APIs, persistence and database migrations.
- **Module 3 – Agent Factory:** agent specifications, factory, registry and instance APIs.
- **Module 4 – Agent Runtime:** task execution lifecycle, handlers, execution history and runtime APIs.
- **Module 5 – Tool Registry:** tool definitions, registration, permission checks, execution and audit APIs.
- **Module 6 – LLM and Prompt Management:** OpenAI/Claude provider adapters, prompt versioning/publishing, usage tracking and LLM APIs.
- **Module 7 – Knowledge and RAG:** document ingestion, chunking, embeddings, vector search and RAG-based question answering.

Maven modules:
- `platform-common`: shared API types and constants.
- `platform-domain`: domain records and enums.
- `platform-agent-core`: agent factory/runtime, tool framework and knowledge abstractions.
- `platform-app`: Quarkus REST application, providers, repositories, services and Flyway migrations.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop / Docker Engine (for Compose deployment)

Quarkus platform BOM is pinned to `3.20.2` for a reproducible baseline. Review the Quarkus upgrade guide and update the BOM deliberately before production rollout.

## Run locally

Start PostgreSQL:

```bash
docker compose up -d postgres
```

Run the application from the repository root:

```bash
mvn clean install
mvn -pl platform-app quarkus:dev
```

The application is available at `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/q/swagger-ui`
- OpenAPI: `http://localhost:8080/q/openapi`
- Health: `http://localhost:8080/q/health`
- Projects: `http://localhost:8080/api/v1/projects`
- Agents: `http://localhost:8080/api/v1/agents`

Flyway applies `V1__create_platform_schema.sql` at startup.

## Run tests

```bash
mvn clean verify
```

The Quarkus test profile uses an in-memory H2 database in PostgreSQL compatibility mode. The integration tests exercise the REST resources, validation, persistence and duplicate-key handling without requiring Docker.

## Run using Docker Compose

```bash
docker compose up --build
```

## Example: create a project

```bash
curl -i -X POST http://localhost:8080/api/v1/projects \
  -H 'Content-Type: application/json' \
  -d '{
    "projectKey": "TAC",
    "name": "TAC Engineering",
    "description": "Engineering project workspace"
  }'
```

## Example: register an agent

```bash
curl -i -X POST http://localhost:8080/api/v1/agents \
  -H 'Content-Type: application/json' \
  -d '{
    "agentKey": "solution-architect",
    "name": "Solution Architect Agent",
    "category": "ARCHITECTURE",
    "description": "Creates HLD and LLD proposals",
    "version": "1.0.0",
    "configuration": {
      "temperature": 0.2,
      "tools": ["repository-search"]
    }
  }'
```

## Important implementation notes

- This foundation deliberately does not execute LLM prompts or arbitrary tools yet. Those belong to the Agent Factory and Runtime modules in the next implementation phase.
- `configuration_json` is stored as text at this stage to keep the first migration portable between PostgreSQL and H2 tests. Production validation and schema evolution should be added when the Agent Registry is implemented.
- Authentication/authorization is not yet enabled. Do not expose this starter service to an untrusted network.
- Configure production secrets through a secret manager, not committed `.env` files.
- Docker Compose credentials are development-only.
- The initial API returns a generic error for unexpected server exceptions and does not expose stack traces.
## Kubernetes deployment

Kubernetes manifests and deployment instructions are available in [`k8s/README.md`](k8s/README.md). They include a Quarkus backend Deployment, PostgreSQL StatefulSet/PVC, ConfigMap, Secret instructions, Service, optional Ingress, and a GitHub Actions workflow to build and publish the backend image without requiring Docker on your workstation.


## Module 3 – Agent Factory

The `platform-agent-core` module provides reusable `AgentSpec`, `AgentFactory`, `AgentInstance`, `AgentRegistry`, `AgentType`, and `AgentStatus` types. The Quarkus API exposes `POST /api/v1/agents/{agentId}/instances` to create an instance from a registered agent definition and `GET /api/v1/agents/instances/{instanceId}` to retrieve it. Instances are currently held in an in-memory registry; they are not durable across application restarts. This module creates instance metadata only: LLM calls, tool execution, workflow orchestration, and persistent execution history are deliberately deferred to later modules.

### Build and test

```powershell
mvn clean verify
```

### Create an agent instance

```powershell
# First register an agent using POST /api/v1/agents, then use its returned id
curl.exe -X POST http://localhost:8080/api/v1/agents/AGENT_UUID/instances
```

## Module 4 – Agent Runtime

Module 4 adds the runtime execution foundation:
- Lifecycle transitions: CREATED -> INITIALIZED -> STOPPED.
- AgentTask, AgentExecutionContext and AgentTaskResult contracts.
- Handler dispatch for REASONING, EXECUTION and VALIDATION agents.
- Execution exception handling and per-instance execution history.
- REST endpoints to initialize, stop, execute tasks and inspect history.

### Runtime APIs
- `POST /api/v1/agents/instances/{instanceId}/initialize`
- `POST /api/v1/agents/instances/{instanceId}/stop`
- `POST /api/v1/agents/instances/{instanceId}/tasks`
- `GET /api/v1/agents/instances/{instanceId}/executions`

Example task request:
```json
{"input":"Review these acceptance criteria","attributes":{"source":"manual"}}
```

**Implementation boundary:** The reasoning and execution handlers are safe starter adapters. They explicitly report that no LLM provider or tool has been invoked. Connect a real model provider and permission-checked tool registry in subsequent modules. Execution history is currently in-memory and is lost when the application restarts; persistent database history is a follow-up hardening task.

## Module 5 – Tool Registry and Tool Execution Framework

Module 5 introduces a controlled tool boundary:
- ToolDefinition metadata: key, description, input/output schema JSON, risk, enabled flag and required permission.
- ToolRegistry for registering and discovering tool handlers.
- ToolExecutor for dispatch, error handling and audit capture.
- Explicit agent-key/tool-key allow-list permission checks; unlisted combinations are denied.
- Tool request/result contracts and tool risk classification.
- PostgreSQL-backed tool execution audit using Flyway migration V2.
- MCP adapter interfaces (`McpToolClient`, `McpToolHandler`) ready for a transport implementation.

### Built-in demonstration tool
`text.analyze` counts characters and words in supplied text. It performs no filesystem, process or network access. The example policy grants it only to the `requirements-analyst` agent key.

### Tool APIs
- `GET /api/v1/tools`
- `POST /api/v1/tools/agents/{instanceId}/execute`
- `GET /api/v1/tools/agents/{instanceId}/audit`

Example request:
```json
{"toolKey":"text.analyze","input":{"text":"Review these acceptance criteria"}}
```

### Security and implementation boundaries
Git, Maven, SonarQube, arbitrary REST calls, database query execution and Jira are not enabled as executable tools in this module. They require dedicated implementations, credentials handling, network/command allow-lists, approval policies and sandboxing. The MCP client is an adapter interface only; an actual MCP transport/session implementation is a subsequent integration task. Tool permission grants are currently a code-configured demonstration allow-list and should move to tenant/project-scoped persistent policy before production.


## Module 7 – Knowledge Management and RAG

Module 7 adds text/Markdown ingestion, chunking, pluggable embeddings, pgvector persistence,
project-scoped semantic retrieval, and source-attributed RAG context assembly. See
`docs/development/MODULE-7-KNOWLEDGE-RAG.md` for API examples and implementation boundaries.

**Development note:** the included hashing embedder is a deterministic local placeholder,
not a semantic model. Configure a real embedding provider before relying on retrieval quality.
The PostgreSQL container image now uses `pgvector/pgvector:pg16` so Flyway can enable the
`vector` extension.


## Module 6 – LLM Provider Integration and Prompt Management

Module 6 adds OpenAI and Anthropic provider adapters, model selection, prompt versioning,
retry/fallback, persisted usage and estimated cost tracking, OpenAI embeddings, and a RAG
answer endpoint. See `docs/development/MODULE-6-LLM-PROMPT-MANAGEMENT.md`.


## Module 8 – Workflow Orchestration and Master Agent

Module 8 adds a separate Python 3.12 FastAPI service using LangGraph and PostgreSQL checkpoints. The Master Agent creates a bounded JSON plan through the existing Quarkus Module 6 LLM API. Plan validation checks unique keys and dependency ordering. Independent specialist steps can run concurrently; dependent steps wait for successful prerequisites. Workflow records and LangGraph checkpoints are persisted in the existing PostgreSQL database.

- Service source: `workflow-orchestrator/`
- API docs: `http://localhost:8090/docs`
- Health: `http://localhost:8090/health`
- Workflow API: `POST /api/v1/workflows`, `POST /api/v1/workflows/{id}/execute`, `GET /api/v1/workflows/{id}`, `POST /api/v1/workflows/{id}/approve`
- Human approval: optional plan approval gate, with durable LangGraph resume.
- Local setup and PowerShell examples: `workflow-orchestrator/README.md`
- Docker Compose includes the orchestrator service.
- Kubernetes manifest: `k8s/05-workflow-orchestrator.yaml`

**Module 8 implementation boundary:** The existing Module 4 handlers are starter adapters and do not yet call an LLM. Module 8 therefore invokes the Module 6 LLM API directly for specialist steps; `agent_key` labels the specialist role. The planner does not execute Module 5 tools, shell commands, repository changes or deployments. Authentication, authorization, multi-replica worker claiming, active-run cancellation and reviewer identity are not yet production-ready.
