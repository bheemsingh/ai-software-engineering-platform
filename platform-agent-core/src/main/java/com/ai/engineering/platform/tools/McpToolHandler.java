package com.ai.engineering.platform.tools;

import java.util.Map;

public class McpToolHandler implements ToolHandler {
    private final McpToolClient client;
    private final String serverId;
    private final String remoteToolName;

    public McpToolHandler(McpToolClient client, String serverId, String remoteToolName) {
        this.client = client; this.serverId = serverId; this.remoteToolName = remoteToolName;
    }

    @Override public Map<String, Object> execute(Map<String, Object> input) {
        return client.callTool(serverId, remoteToolName, input);
    }
}
