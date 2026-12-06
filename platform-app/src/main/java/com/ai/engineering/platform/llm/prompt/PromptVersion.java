package com.ai.engineering.platform.llm.prompt;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PromptVersion(UUID id, UUID promptId, int version, String systemPrompt,
                             String userTemplate, String status, OffsetDateTime createdAt) {}
