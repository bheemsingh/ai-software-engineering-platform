# AI Software Engineering Platform – Foundation

Greenfield multi-module Maven project using Java 21 and Quarkus.

## Modules

- `platform-common`: shared API types and constants.
- `platform-domain`: domain records and enums.
- `platform-app`: Quarkus REST application, JDBC repositories, services and Flyway migrations.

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
