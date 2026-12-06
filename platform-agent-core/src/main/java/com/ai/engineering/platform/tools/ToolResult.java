package com.ai.engineering.platform.tools;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record ToolResult(UUID requestId, String toolKey, boolean success,
                         Map<String, Object> output, String error,
                         OffsetDateTime completedAt) {
    public ToolResult { output = output == null ? Map.of() : Map.copyOf(output); }
}
