import json
import httpx
from .config import PLATFORM_API_URL, LLM_PROVIDER, LLM_MODEL, LLM_MAX_OUTPUT_TOKENS

class PlatformLlmClient:
    def __init__(self):
        self.url = f"{PLATFORM_API_URL}/api/v1/llm/chat/completions"

    def complete(self, prompt: str, system_prompt: str, provider: str | None = None, model: str | None = None) -> str:
        body = {
            "prompt": prompt,
            "systemPrompt": system_prompt,
            "provider": provider or LLM_PROVIDER,
            "model": model or LLM_MODEL,
            "temperature": 0.2,
            "maxOutputTokens": LLM_MAX_OUTPUT_TOKENS
        }
        try:
            with httpx.Client(timeout=120.0) as client:
                response = client.post(self.url, json=body)
                response.raise_for_status()
                data = response.json()
                content = data.get("content")
                if not content:
                    raise RuntimeError("Platform LLM API returned an empty response")
                return content
        except httpx.HTTPStatusError as exc:
            # Do not include request headers or credentials in surfaced errors.
            raise RuntimeError(f"Platform LLM request failed with HTTP {exc.response.status_code}") from exc
        except httpx.RequestError as exc:
            raise RuntimeError(f"Platform LLM API is unreachable: {type(exc).__name__}") from exc
