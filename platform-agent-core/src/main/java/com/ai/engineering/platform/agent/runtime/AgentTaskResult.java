package com.ai.engineering.platform.agent.runtime;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AgentTaskResult(UUID taskId, UUID executionId, String output,
                              ExecutionStatus status, OffsetDateTime completedAt,
                              Map<String, Object> metadata) {
    public AgentTaskResult {
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
