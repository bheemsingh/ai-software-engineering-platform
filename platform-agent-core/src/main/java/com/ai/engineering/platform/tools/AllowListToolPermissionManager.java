package com.ai.engineering.platform.tools;

import java.util.Map;
import java.util.Set;

/** Explicit agent-key to tool-key allow-list. Unlisted combinations are denied. */
public class AllowListToolPermissionManager implements ToolPermissionManager {
    private final Map<String, Set<String>> grants;
    public AllowListToolPermissionManager(Map<String, Set<String>> grants) {
        this.grants = Map.copyOf(grants);
    }
    @Override public boolean isAllowed(String agentKey, ToolDefinition tool) {
        return grants.getOrDefault(agentKey, Set.of()).contains(tool.toolKey());
    }
}
