# Module 6 – LLM Provider Integration and Prompt Management

## Delivered

- Provider abstraction with OpenAI Chat Completions and Anthropic Messages adapters.
- Configurable default provider/model and Claude model selection.
- Bounded retries with exponential backoff for transient HTTP errors/timeouts.
- Configurable secondary-provider fallback.
- Prompt templates with draft, published and archived versions.
- PostgreSQL-backed prompt and LLM usage persistence (Flyway V4).
- Token usage, latency and configurable estimated cost records.
- OpenAI embedding adapter, selectable for Module 7.
- RAG answer endpoint that retrieves knowledge context and sends it to the selected LLM.

## Configuration

Set API keys in environment variables; never put keys in source code, Kubernetes ConfigMaps,
or checked-in files.

PowerShell example for the current session:

```powershell
$env:OPENAI_API_KEY = "YOUR_OPENAI_API_KEY"
$env:ANTHROPIC_API_KEY = "YOUR_ANTHROPIC_API_KEY"
$env:LLM_DEFAULT_PROVIDER = "openai"
$env:LLM_DEFAULT_MODEL = "gpt-4o-mini"
$env:LLM_FALLBACK_PROVIDER = "claude"
$env:LLM_FALLBACK_MODEL = "claude-3-5-haiku-latest"
```

Only configure the provider whose credentials you have. If the default provider fails with a
retryable error, the service attempts the configured fallback. Missing credentials and other
permanent errors are not retried/fallbacked.

### Real embeddings

Module 7 continues to default to the deterministic hashing embedder for no-key local testing.
To use OpenAI embeddings, set:

```powershell
$env:KNOWLEDGE_EMBEDDING_PROVIDER = "openai"
$env:OPENAI_API_KEY = "YOUR_OPENAI_API_KEY"
$env:OPENAI_EMBEDDING_MODEL = "text-embedding-3-small"
$env:OPENAI_EMBEDDING_DIMENSIONS = "384"
```

The vector schema is fixed at 384 dimensions. Do not change embedding models/provider on an
existing corpus without re-embedding all stored documents; vectors from different models are
not comparable even if dimensions match.

## APIs

### Execute a chat completion

`POST /api/v1/llm/chat/completions`

```json
{
  "provider": "openai",
  "model": "gpt-4o-mini",
  "systemPrompt": "You are a software architecture assistant.",
  "prompt": "Explain a modular agent runtime.",
  "temperature": 0.2,
  "maxOutputTokens": 1000
}
```

Set `provider` to `claude` to use Anthropic. Omit provider/model to use configured defaults.

### Create a prompt

`POST /api/v1/prompts`

```json
{
  "promptKey": "requirements.summary",
  "name": "Requirements summary",
  "description": "Summarizes software requirements",
  "systemPrompt": "You are a requirements analyst.",
  "userTemplate": "Summarize these requirements: {{requirements}}"
}
```

The first version is created as `DRAFT`. Publish it:

`POST /api/v1/prompts/{promptId}/publish/1`

Create later versions with `POST /api/v1/prompts/{promptId}/versions`, then publish the desired version.
Published prompts are versioned; a newly published version archives the previous one.

### Execute a published prompt

`POST /api/v1/llm/chat/completions`

```json
{
  "prompt": "",
  "promptKey": "requirements.summary",
  "variables": {
    "requirements": "The platform must support reusable agents and workflow execution."
  }
}
```

### Usage

`GET /api/v1/llm/usage?limit=50`

Usage records include provider-reported token counts, latency, status and estimated cost.
The default rates are illustrative configuration values, not guaranteed live prices. Set
`LLM_INPUT_COST_PER_MILLION` and `LLM_OUTPUT_COST_PER_MILLION` for the model/pricing you use.

### RAG answer

`POST /api/v1/knowledge/ask`

```json
{
  "projectId": null,
  "question": "What does the Agent Factory do?",
  "topK": 5,
  "provider": "openai",
  "model": "gpt-4o-mini"
}
```

The API retrieves knowledge chunks and passes them to the LLM with instructions to treat retrieved
content as untrusted reference data. It returns the generated answer and source chunks.

## Deployment

Flyway V4 creates prompt templates, prompt versions and usage records.
Docker Compose passes provider API keys from the host environment.
Kubernetes Deployment references an optional `ai-platform-llm-secret`; create it when you
configure real providers:

```powershell
kubectl create secret generic ai-platform-llm-secret -n ai-platform `
  --from-literal=openai-api-key='YOUR_OPENAI_API_KEY' `
  --from-literal=anthropic-api-key='YOUR_ANTHROPIC_API_KEY'
```

Restart the deployment after changing the secret:

```powershell
kubectl rollout restart deployment/ai-platform-backend -n ai-platform
```

## Validation boundaries

Source and configuration are implemented, but this build environment does not have Maven and
cannot call paid provider APIs. Run `mvn clean verify` and test with valid API credentials in
your environment. Provider-specific model availability and pricing can change; configure model
names and cost rates for your account.

The provider adapters currently support text chat completions and text embeddings. Streaming,
tool/function calling through provider-native APIs, image inputs, and provider-specific rate-limit
telemetry are not implemented here.
