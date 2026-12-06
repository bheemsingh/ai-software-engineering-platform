package com.ai.engineering.platform.llm.prompt;

import jakarta.validation.constraints.NotBlank;

public record CreatePromptVersionRequest(@NotBlank String systemPrompt,
                                         @NotBlank String userTemplate) {}
