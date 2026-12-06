package com.ai.engineering.platform.agent.runtime;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AgentExecutionRecord(UUID executionId, UUID agentInstanceId, UUID taskId,
                                   ExecutionStatus status, String output, String error,
                                   OffsetDateTime startedAt, OffsetDateTime completedAt) {
}
