package com.ai.engineering.platform.agent.core;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AgentRegistry {
    private final Map<UUID, AgentInstance> instances = new ConcurrentHashMap<>();

    public AgentInstance register(AgentInstance instance) {
        if (instance == null) throw new IllegalArgumentException("Agent instance is required");
        if (instances.putIfAbsent(instance.instanceId(), instance) != null)
            throw new IllegalStateException("Agent instance already registered");
        return instance;
    }

    public AgentInstance initialize(UUID id) {
        return transition(id, AgentStatus.INITIALIZED);
    }

    public AgentInstance stop(UUID id) {
        return transition(id, AgentStatus.STOPPED);
    }

    private AgentInstance transition(UUID id, AgentStatus status) {
        return instances.compute(id, (key, current) -> {
            if (current == null) throw new IllegalArgumentException("Agent instance not found: " + id);
            return new AgentInstance(current.instanceId(), current.agentKey(), current.name(),
                    current.version(), current.type(), status, current.createdAt());
        });
    }

    public Optional<AgentInstance> find(UUID id) { return Optional.ofNullable(instances.get(id)); }
    public Map<UUID, AgentInstance> findAll() { return Map.copyOf(instances); }
}
