package com.ai.engineering.platform.llm.prompt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePromptRequest(@NotBlank @Size(max=80) String promptKey,
                                  @NotBlank @Size(max=120) String name,
                                  @Size(max=1000) String description,
                                  @NotBlank String systemPrompt,
                                  @NotBlank String userTemplate) {}
