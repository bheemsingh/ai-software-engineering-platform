package com.ai.engineering.platform.agent.runtime;

import java.util.List;
import java.util.UUID;

public interface AgentExecutionHistory {
    void append(AgentExecutionRecord record);
    List<AgentExecutionRecord> findByAgentInstance(UUID agentInstanceId);
    List<AgentExecutionRecord> findAll();
}
