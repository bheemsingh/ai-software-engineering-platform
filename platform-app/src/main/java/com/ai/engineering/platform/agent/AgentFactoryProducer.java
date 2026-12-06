package com.ai.engineering.platform.agent;

import com.ai.engineering.platform.agent.core.AgentFactory;
import com.ai.engineering.platform.agent.core.AgentRegistry;
import com.ai.engineering.platform.agent.runtime.AgentExecutionHistory;
import com.ai.engineering.platform.agent.runtime.AgentRuntime;
import com.ai.engineering.platform.agent.runtime.InMemoryAgentExecutionHistory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

@ApplicationScoped
public class AgentFactoryProducer {
    @Produces @ApplicationScoped
    AgentFactory agentFactory() { return new AgentFactory(); }

    @Produces @ApplicationScoped
    AgentRegistry agentRegistry() { return new AgentRegistry(); }

    @Produces @ApplicationScoped
    AgentExecutionHistory executionHistory() { return new InMemoryAgentExecutionHistory(); }

    @Produces @ApplicationScoped
    AgentRuntime agentRuntime(AgentExecutionHistory history) { return new AgentRuntime(history); }
}
