package com.ai.engineering.platform.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AgentDefinition(
        UUID id,
        String agentKey,
        String name,
        String category,
        String description,
        String version,
        boolean enabled,
        String configurationJson,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
