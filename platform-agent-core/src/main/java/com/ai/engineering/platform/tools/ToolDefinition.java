package com.ai.engineering.platform.tools;

import java.util.Map;

public record ToolDefinition(String toolKey, String name, String description,
                             String inputSchemaJson, String outputSchemaJson,
                             ToolRisk risk, boolean enabled, String requiredPermission,
                             Map<String, Object> metadata) {
    public ToolDefinition {
        if (toolKey == null || toolKey.isBlank()) throw new IllegalArgumentException("toolKey is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        if (risk == null) throw new IllegalArgumentException("risk is required");
        inputSchemaJson = inputSchemaJson == null ? "{}" : inputSchemaJson;
        outputSchemaJson = outputSchemaJson == null ? "{}" : outputSchemaJson;
        requiredPermission = requiredPermission == null ? "" : requiredPermission;
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
