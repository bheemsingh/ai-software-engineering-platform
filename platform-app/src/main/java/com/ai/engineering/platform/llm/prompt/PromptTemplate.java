package com.ai.engineering.platform.llm.prompt;

import java.util.UUID;

public record PromptTemplate(UUID id, String promptKey, String name, String description) {}
