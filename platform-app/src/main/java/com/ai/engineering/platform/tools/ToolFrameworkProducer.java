
package com.ai.engineering.platform.tools;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class ToolFrameworkProducer {

    @Produces
    @ApplicationScoped
    public ToolRegistry toolRegistry() {

        ToolRegistry registry = new ToolRegistry();

        ToolDefinition definition = new ToolDefinition(
                "text.analyze",
                "Text analysis",
                "Returns character and word counts for supplied text.",
                "{\"type\":\"object\",\"required\":[\"text\"]}",
                "{\"type\":\"object\"}",
                ToolRisk.READ_ONLY,
                true,
                "TEXT_ANALYSIS",
                Map.of("category", "text")
        );

        registry.register(
                definition,
                new TextAnalyzeToolHandler()
        );

        return registry;
    }

    @Produces
    @ApplicationScoped
    public ToolPermissionManager toolPermissionManager() {

        // Example least-privilege grant for the built-in,
        // read-only demonstration tool.
        // Replace with project/tenant/agent policy storage before production.

        return new AllowListToolPermissionManager(
                Map.of(
                        "requirements-analyst",
                        Set.of("text.analyze")
                )
        );
    }

    @Produces
    @ApplicationScoped
    public ToolExecutor toolExecutor(
            ToolRegistry registry,
            ToolPermissionManager permissions,
            ToolAuditRepository audit
    ) {

        return new ToolExecutor(
                registry,
                permissions,
                audit
        );
    }
}
