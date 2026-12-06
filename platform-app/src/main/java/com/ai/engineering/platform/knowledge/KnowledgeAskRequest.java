package com.ai.engineering.platform.knowledge;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record KnowledgeAskRequest(UUID projectId, @NotBlank String question,
                                  @Min(1) @Max(20) int topK,
                                  String provider, String model) {}
