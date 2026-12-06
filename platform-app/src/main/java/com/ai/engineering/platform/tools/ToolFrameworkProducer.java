package com.ai.engineering.platform.tools;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class ToolFrameworkProducer {
    @Produces @ApplicationScoped
    ToolRegistry toolRegistry() {
        ToolRegistry registry = new ToolRegistry();
        registry.register(new ToolDefinition("text.analyze", "Text analysis",
                "Returns character and word counts for supplied text.",
                "{\\"type\\":\\"object\\",\\"required\\":[\\"text\\"]}",
                "{\\"type\\":\\"object\\"}", ToolRisk.READ_ONLY, true,
                "TEXT_ANALYSIS", Map.of("category", "text")),
                new TextAnalyzeToolHandler());
        return registry;
    }

    @Produces @ApplicationScoped
    ToolPermissionManager toolPermissionManager() {
        // Example least-privilege grant for the built-in, read-only demonstration tool.
        // Replace with project/tenant/agent policy storage before production.
        return new AllowListToolPermissionManager(
                Map.of("requirements-analyst", Set.of("text.analyze")));
    }

    @Produces @ApplicationScoped
    ToolExecutor toolExecutor(ToolRegistry registry, ToolPermissionManager permissions,
                              ToolAuditRepository audit) {
        return new ToolExecutor(registry, permissions, audit);
    }
}
