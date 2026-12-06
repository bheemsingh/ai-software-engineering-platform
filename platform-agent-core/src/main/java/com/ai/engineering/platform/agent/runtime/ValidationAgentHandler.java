package com.ai.engineering.platform.agent.runtime;

import com.ai.engineering.platform.agent.core.AgentInstance;
import java.time.OffsetDateTime;
import java.util.Map;

public class ValidationAgentHandler implements AgentHandler {
    @Override public AgentTaskResult execute(AgentInstance agent, AgentTask task, AgentExecutionContext context) {
        boolean valid = !task.input().isBlank();
        String output = valid ? "Input validation passed." : "Input validation failed.";
        return new AgentTaskResult(task.taskId(), context.executionId(), output,
                valid ? ExecutionStatus.SUCCEEDED : ExecutionStatus.FAILED,
                OffsetDateTime.now(), Map.of("handler", "validation", "valid", valid));
    }
}
