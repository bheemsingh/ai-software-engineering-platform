package com.ai.engineering.platform.tools;

import com.ai.engineering.platform.agent.core.AgentInstance;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public class ToolExecutor {
    private final ToolRegistry registry;
    private final ToolPermissionManager permissions;
    private final ToolAuditRepository audit;

    public ToolExecutor(ToolRegistry registry, ToolPermissionManager permissions, ToolAuditRepository audit) {
        this.registry = registry; this.permissions = permissions; this.audit = audit;
    }

    public ToolResult execute(AgentInstance agent, ToolRequest request) {
        if (agent == null || request == null) throw new IllegalArgumentException("Agent and request are required");
        UUID auditId = UUID.randomUUID();
        OffsetDateTime started = OffsetDateTime.now();
        boolean success = false;
        String error = null;
        Map<String, Object> output = Map.of();
        try {
            ToolRegistry.RegisteredTool registered = registry.find(request.toolKey())
                    .orElseThrow(() -> new ToolExecutionException("Unknown tool: " + request.toolKey()));
            ToolDefinition definition = registered.definition();
            if (!definition.enabled()) throw new ToolExecutionException("Tool is disabled: " + request.toolKey());
            if (!permissions.isAllowed(agent.agentKey(), definition))
                throw new ToolExecutionException("Agent is not permitted to invoke tool: " + request.toolKey());
            output = registered.handler().execute(request.input());
            if (output == null) output = Map.of();
            success = true;
            return new ToolResult(request.requestId(), request.toolKey(), true, output, null, OffsetDateTime.now());
        } catch (Exception e) {
            error = e.getMessage();
            if (e instanceof ToolExecutionException tee) throw tee;
            throw new ToolExecutionException("Tool execution failed", e);
        } finally {
            audit.append(new ToolExecutionAudit(auditId, agent.instanceId(), agent.agentKey(),
                    request.toolKey(), success, error, started, OffsetDateTime.now()));
        }
    }
}
