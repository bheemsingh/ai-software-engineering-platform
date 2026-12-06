package com.ai.engineering.platform.tools;

/** Secure default: no agent can invoke a tool until an explicit policy implementation grants it. */
public class DefaultDenyToolPermissionManager implements ToolPermissionManager {
    @Override public boolean isAllowed(String agentKey, ToolDefinition tool) { return false; }
}
