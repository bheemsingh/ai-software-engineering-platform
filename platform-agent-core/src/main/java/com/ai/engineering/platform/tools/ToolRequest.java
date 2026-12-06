package com.ai.engineering.platform.tools;

import java.util.Map;
import java.util.UUID;

public record ToolRequest(UUID requestId, String toolKey, Map<String, Object> input) {
    public ToolRequest {
        if (requestId == null) requestId = UUID.randomUUID();
        if (toolKey == null || toolKey.isBlank()) throw new IllegalArgumentException("toolKey is required");
        input = input == null ? Map.of() : Map.copyOf(input);
    }
}
