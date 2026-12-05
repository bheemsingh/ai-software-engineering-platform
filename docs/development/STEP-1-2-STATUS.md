# Step 1–2 implementation status

## Included

- Java 21 Maven parent project.
- Three Maven modules: common, domain and Quarkus application.
- Quarkus REST/Jackson, PostgreSQL JDBC, Flyway, validation, OpenAPI, health and OpenTelemetry extensions.
- Project create/list/get endpoints.
- Agent register/list/get endpoints.
- PostgreSQL schema migration for foundational platform entities.
- H2-backed Quarkus REST integration tests.
- Dockerfile and Docker Compose.

## Deferred to subsequent modules

- Agent Factory user interface and dynamic agent authoring.
- Agent Registry version lifecycle and tool permission model.
- Agent Runtime and LLM integration.
- LangGraph orchestration.
- Authentication and authorization.
- Kafka event-driven execution.
- pgvector embedding storage and retrieval.
- Git/Jira/Jenkins integrations.

## Verification note

The source package was generated in an environment without Maven or Docker installed. Run `mvn clean verify` and `docker compose up --build` in a Java 21/Maven/Docker environment before treating the build and runtime as verified.
