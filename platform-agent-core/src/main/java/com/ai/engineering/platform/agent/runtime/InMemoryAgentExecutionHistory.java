package com.ai.engineering.platform.agent.runtime;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

public class InMemoryAgentExecutionHistory implements AgentExecutionHistory {
    private final ConcurrentLinkedDeque<AgentExecutionRecord> records = new ConcurrentLinkedDeque<>();
    @Override public void append(AgentExecutionRecord record) { records.addFirst(record); }
    @Override public List<AgentExecutionRecord> findByAgentInstance(UUID id) {
        return records.stream().filter(r -> r.agentInstanceId().equals(id)).toList();
    }
    @Override public List<AgentExecutionRecord> findAll() { return List.copyOf(records); }
}
