package com.ai.engineering.platform.tools;

import com.ai.engineering.platform.agent.AgentInstanceService;
import com.ai.engineering.platform.agent.core.AgentInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ToolService {
    @Inject ToolRegistry registry;
    @Inject ToolExecutor executor;
    @Inject ToolAuditRepository audit;
    @Inject AgentInstanceService instances;

    public List<ToolDefinition> list() { return registry.definitions().values().stream().toList(); }

    public ToolResult execute(UUID instanceId, ExecuteToolRequest request) {
        AgentInstance agent = instances.find(instanceId);
        return executor.execute(agent, new ToolRequest(null, request.toolKey(), request.input()));
    }

    public List<ToolExecutionAudit> audit(UUID instanceId) {
        instances.find(instanceId);
        return audit.findByAgentInstance(instanceId);
    }
}
