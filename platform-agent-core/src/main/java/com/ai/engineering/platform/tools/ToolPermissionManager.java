package com.ai.engineering.platform.tools;

public interface ToolPermissionManager {
    boolean isAllowed(String agentKey, ToolDefinition tool);
}
