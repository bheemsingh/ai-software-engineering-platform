package com.ai.engineering.platform.agent.runtime;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AgentExecutionContext(UUID executionId, UUID agentInstanceId,
                                    OffsetDateTime startedAt, Map<String, Object> metadata) {
    public AgentExecutionContext {
        if (executionId == null) executionId = UUID.randomUUID();
        if (startedAt == null) startedAt = OffsetDateTime.now();
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
