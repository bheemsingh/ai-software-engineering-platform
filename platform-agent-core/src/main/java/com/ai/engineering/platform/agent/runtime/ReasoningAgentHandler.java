package com.ai.engineering.platform.agent.runtime;

import com.ai.engineering.platform.agent.core.AgentInstance;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Safe baseline handler. It packages the task for a future LLM provider;
 * it does not pretend to call an LLM.
 */
public class ReasoningAgentHandler implements AgentHandler {
    @Override public AgentTaskResult execute(AgentInstance agent, AgentTask task, AgentExecutionContext context) {
        String output = "Task accepted for reasoning by agent '" + agent.name()
                + "'. LLM provider integration is not configured. Input: " + task.input();
        return new AgentTaskResult(task.taskId(), context.executionId(), output,
                ExecutionStatus.SUCCEEDED, OffsetDateTime.now(),
                Map.of("handler", "reasoning", "llmInvoked", false));
    }
}
