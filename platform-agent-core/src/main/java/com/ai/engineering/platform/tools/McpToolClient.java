package com.ai.engineering.platform.tools;

import java.util.Map;

/** Adapter boundary for an MCP client transport. Implementations must enforce server and tool allow-lists. */
public interface McpToolClient {
    Map<String, Object> callTool(String serverId, String toolName, Map<String, Object> arguments);
}
