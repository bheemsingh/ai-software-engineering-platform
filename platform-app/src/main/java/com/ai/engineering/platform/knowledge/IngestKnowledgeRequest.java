package com.ai.engineering.platform.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record IngestKnowledgeRequest(
        UUID projectId,
        @NotBlank @Size(max = 255) String sourceName,
        @NotBlank @Size(max = 32) String sourceType,
        @NotBlank @Size(max = 2_000_000) String content) {}
