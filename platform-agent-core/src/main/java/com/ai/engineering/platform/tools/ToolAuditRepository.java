package com.ai.engineering.platform.tools;

import java.util.List;
import java.util.UUID;

public interface ToolAuditRepository {
    void append(ToolExecutionAudit audit);
    List<ToolExecutionAudit> findByAgentInstance(UUID agentInstanceId);
}
