package com.ai.engineering.platform.agent.runtime;

import com.ai.engineering.platform.agent.core.AgentInstance;
import com.ai.engineering.platform.agent.core.AgentType;
import java.time.OffsetDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class AgentRuntime {
    private final Map<AgentType, AgentHandler> handlers;
    private final AgentExecutionHistory history;

    public AgentRuntime(AgentExecutionHistory history) {
        this.history = history;
        this.handlers = new EnumMap<>(AgentType.class);
        handlers.put(AgentType.REASONING, new ReasoningAgentHandler());
        handlers.put(AgentType.EXECUTION, new ExecutionAgentHandler());
        handlers.put(AgentType.VALIDATION, new ValidationAgentHandler());
    }

    public AgentTaskResult execute(AgentInstance agent, AgentTask task) {
        if (agent == null || task == null) throw new IllegalArgumentException("Agent and task are required");
        if (agent.status() != com.ai.engineering.platform.agent.core.AgentStatus.CREATED
                && agent.status() != com.ai.engineering.platform.agent.core.AgentStatus.INITIALIZED) {
            throw new AgentExecutionException("Agent is not in an executable state: " + agent.status());
        }
        UUID executionId = UUID.randomUUID();
        OffsetDateTime started = OffsetDateTime.now();
        AgentExecutionContext context = new AgentExecutionContext(executionId, agent.instanceId(), started, Map.of());
        AgentTaskResult result;
        try {
            AgentHandler handler = handlers.get(agent.type());
            if (handler == null) throw new IllegalStateException("No handler registered for " + agent.type());
            result = handler.execute(agent, task, context);
            history.append(new AgentExecutionRecord(executionId, agent.instanceId(), task.taskId(),
                    result.status(), result.output(), null, started, result.completedAt()));
            return result;
        } catch (Exception e) {
            history.append(new AgentExecutionRecord(executionId, agent.instanceId(), task.taskId(),
                    ExecutionStatus.FAILED, null, e.getMessage(), started, OffsetDateTime.now()));
            if (e instanceof AgentExecutionException aee) throw aee;
            throw new AgentExecutionException("Agent execution failed: " + e.getMessage(), e);
        }
    }

    public AgentExecutionHistory history() { return history; }
}
