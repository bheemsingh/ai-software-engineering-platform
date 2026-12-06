package com.ai.engineering.platform.tools;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

public class InMemoryToolAuditRepository implements ToolAuditRepository {
    private final ConcurrentLinkedDeque<ToolExecutionAudit> audits = new ConcurrentLinkedDeque<>();
    @Override public void append(ToolExecutionAudit audit) { audits.addFirst(audit); }
    @Override public List<ToolExecutionAudit> findByAgentInstance(UUID id) {
        return audits.stream().filter(a -> id.equals(a.agentInstanceId())).toList();
    }
}
