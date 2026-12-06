package com.ai.engineering.platform.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;

public record KnowledgeSearchRequest(UUID projectId, @NotBlank String query,
                                     @Min(1) @Max(20) int topK) {}
