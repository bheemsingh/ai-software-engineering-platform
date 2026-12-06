package com.ai.engineering.platform.tools;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ToolRegistry {
    private final Map<String, RegisteredTool> tools = new ConcurrentHashMap<>();

    public void register(ToolDefinition definition, ToolHandler handler) {
        if (definition == null || handler == null) throw new IllegalArgumentException("Definition and handler are required");
        if (tools.putIfAbsent(definition.toolKey(), new RegisteredTool(definition, handler)) != null)
            throw new IllegalStateException("Tool already registered: " + definition.toolKey());
    }

    public Optional<RegisteredTool> find(String toolKey) { return Optional.ofNullable(tools.get(toolKey)); }
    public Map<String, ToolDefinition> definitions() {
        return tools.entrySet().stream().collect(java.util.stream.Collectors.toUnmodifiableMap(
                Map.Entry::getKey, e -> e.getValue().definition()));
    }

    public record RegisteredTool(ToolDefinition definition, ToolHandler handler) { }
}
