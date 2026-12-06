package com.ai.engineering.platform.agent.runtime;

import com.ai.engineering.platform.agent.core.*;
import org.junit.jupiter.api.Test;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class AgentRuntimeTest {
    @Test
    void executesValidationAgentAndRecordsHistory() {
        var history = new InMemoryAgentExecutionHistory();
        var runtime = new AgentRuntime(history);
        var agent = new AgentInstance(UUID.randomUUID(), "input-validator", "Input Validator",
                "1.0", AgentType.VALIDATION, AgentStatus.INITIALIZED, OffsetDateTime.now());
        var result = runtime.execute(agent, new AgentTask(null, "check this", Map.of()));
        assertEquals(ExecutionStatus.SUCCEEDED, result.status());
        assertEquals(1, history.findByAgentInstance(agent.instanceId()).size());
    }

    @Test
    void rejectsStoppedAgent() {
        var runtime = new AgentRuntime(new InMemoryAgentExecutionHistory());
        var agent = new AgentInstance(UUID.randomUUID(), "stopped", "Stopped",
                "1.0", AgentType.REASONING, AgentStatus.STOPPED, OffsetDateTime.now());
        assertThrows(AgentExecutionException.class,
                () -> runtime.execute(agent, new AgentTask(null, "task", Map.of())));
    }
}
