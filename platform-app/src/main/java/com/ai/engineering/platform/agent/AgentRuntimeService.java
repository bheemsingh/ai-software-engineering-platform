package com.ai.engineering.platform.agent;

import com.ai.engineering.platform.agent.core.AgentInstance;
import com.ai.engineering.platform.agent.core.AgentRegistry;
import com.ai.engineering.platform.agent.runtime.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class AgentRuntimeService {
    @Inject AgentInstanceService instances;
    @Inject AgentRegistry registry;
    @Inject AgentRuntime runtime;

    public AgentInstance initialize(UUID instanceId) {
        return registry.initialize(instanceId);
    }

    public AgentInstance stop(UUID instanceId) {
        return registry.stop(instanceId);
    }

    public AgentTaskResult execute(UUID instanceId, ExecuteAgentTaskRequest request) {
        AgentInstance agent = instances.find(instanceId);
        AgentTask task = new AgentTask(null, request.input(), request.attributes());
        return runtime.execute(agent, task);
    }

    public List<AgentExecutionRecord> history(UUID instanceId) {
        instances.find(instanceId);
        return runtime.history().findByAgentInstance(instanceId);
    }
}
