import os

DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://platform:platform_dev_password@localhost:5432/ai_platform")
PLATFORM_API_URL = os.getenv("PLATFORM_API_URL", "http://localhost:8080").rstrip("/")
SERVICE_PORT = int(os.getenv("WORKFLOW_SERVICE_PORT", "8090"))
LLM_PROVIDER = os.getenv("LLM_PROVIDER", "openai")
LLM_MODEL = os.getenv("LLM_MODEL", "gpt-4o-mini")
LLM_MAX_OUTPUT_TOKENS = int(os.getenv("LLM_MAX_OUTPUT_TOKENS", "2500"))
WORKFLOW_MAX_STEPS = int(os.getenv("WORKFLOW_MAX_STEPS", "8"))
WORKFLOW_MAX_PARALLEL_STEPS = int(os.getenv("WORKFLOW_MAX_PARALLEL_STEPS", "3"))
WORKFLOW_DEFAULT_RETRIES = int(os.getenv("WORKFLOW_DEFAULT_RETRIES", "2"))
