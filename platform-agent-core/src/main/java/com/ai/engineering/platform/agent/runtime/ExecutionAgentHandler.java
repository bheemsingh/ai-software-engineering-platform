package com.ai.engineering.platform.agent.runtime;

import com.ai.engineering.platform.agent.core.AgentInstance;
import java.time.OffsetDateTime;
import java.util.Map;

/** Execution handler placeholder: real tools must be explicitly registered and permission-checked. */
public class ExecutionAgentHandler implements AgentHandler {
    @Override public AgentTaskResult execute(AgentInstance agent, AgentTask task, AgentExecutionContext context) {
        String output = "Task accepted by execution agent '" + agent.name()
                + "'. No execution tool is registered. Input: " + task.input();
        return new AgentTaskResult(task.taskId(), context.executionId(), output,
                ExecutionStatus.SUCCEEDED, OffsetDateTime.now(),
                Map.of("handler", "execution", "toolInvoked", false));
    }
}
