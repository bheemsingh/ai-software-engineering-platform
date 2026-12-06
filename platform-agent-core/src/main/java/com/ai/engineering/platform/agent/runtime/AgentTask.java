package com.ai.engineering.platform.agent.runtime;

import java.util.Map;
import java.util.UUID;

public record AgentTask(UUID taskId, String input, Map<String, Object> attributes) {
    public AgentTask {
        if (taskId == null) taskId = UUID.randomUUID();
        if (input == null || input.isBlank()) throw new IllegalArgumentException("Task input must not be blank");
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}
