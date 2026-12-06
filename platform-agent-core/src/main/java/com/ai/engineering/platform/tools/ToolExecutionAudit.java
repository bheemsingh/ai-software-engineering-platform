package com.ai.engineering.platform.tools;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ToolExecutionAudit(UUID id, UUID agentInstanceId, String agentKey,
                                  String toolKey, boolean success, String error,
                                  OffsetDateTime startedAt, OffsetDateTime completedAt) { }
