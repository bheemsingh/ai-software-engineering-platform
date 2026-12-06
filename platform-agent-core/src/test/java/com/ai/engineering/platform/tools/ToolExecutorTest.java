
package com.ai.engineering.platform.tools;

import com.ai.engineering.platform.agent.core.*;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ToolExecutorTest {

    @Test
    void executesOnlyExplicitlyGrantedTool() {
        var registry = new ToolRegistry();

        var definition = new ToolDefinition(
                "text.analyze",
                "Text analysis",
                "Counts text",
                "{\"type\":\"object\"}",
                "{\"type\":\"object\"}",
                ToolRisk.READ_ONLY,
                true,
                "TEXT_ANALYSIS",
                Map.of()
        );

        registry.register(definition, new TextAnalyzeToolHandler());

        var audit = new InMemoryToolAuditRepository();

        var permissions = new AllowListToolPermissionManager(
                Map.of("requirements-analyst", Set.of("text.analyze"))
        );

        var executor = new ToolExecutor(registry, permissions, audit);

        var agent = new AgentInstance(
                UUID.randomUUID(),
                "requirements-analyst",
                "Requirements Analyst",
                "1.0",
                AgentType.REASONING,
                AgentStatus.INITIALIZED,
                OffsetDateTime.now()
        );

        var result = executor.execute(
                agent,
                new ToolRequest(
                        null,
                        "text.analyze",
                        Map.of("text", "hello world")
                )
        );

        assertTrue(result.success());
        assertEquals(2, result.output().get("words"));
        assertEquals(
                1,
                audit.findByAgentInstance(agent.instanceId()).size()
        );
    }

    @Test
    void deniesUnapprovedTool() {
        var registry = new ToolRegistry();

        var definition = new ToolDefinition(
                "text.analyze",
                "Text analysis",
                "Counts text",
                "{}",
                "{}",
                ToolRisk.READ_ONLY,
                true,
                "TEXT_ANALYSIS",
                Map.of()
        );

        registry.register(definition, new TextAnalyzeToolHandler());

        var executor = new ToolExecutor(
                registry,
                new DefaultDenyToolPermissionManager(),
                new InMemoryToolAuditRepository()
        );

        var agent = new AgentInstance(
                UUID.randomUUID(),
                "unknown-agent",
                "Unknown",
                "1.0",
                AgentType.REASONING,
                AgentStatus.INITIALIZED,
                OffsetDateTime.now()
        );

        assertThrows(
                ToolExecutionException.class,
                () -> executor.execute(
                        agent,
                        new ToolRequest(
                                null,
                                "text.analyze",
                                Map.of("text", "hello")
                        )
                )
        );
    }
}
