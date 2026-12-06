package com.ai.engineering.platform.agent.runtime;

import com.ai.engineering.platform.agent.core.AgentInstance;

public interface AgentHandler {
    AgentTaskResult execute(AgentInstance agent, AgentTask task, AgentExecutionContext context);
}
