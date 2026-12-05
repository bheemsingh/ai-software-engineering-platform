package com.ai.engineering.platform.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Project(
        UUID id,
        String projectKey,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
