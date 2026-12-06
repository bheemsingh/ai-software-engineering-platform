package com.ai.engineering.platform.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UploadKnowledgeRequest(
        UUID projectId,
        @NotBlank @Size(max = 255) String fileName,
        @NotBlank @Size(max = 14_000_000) String contentBase64) {}
