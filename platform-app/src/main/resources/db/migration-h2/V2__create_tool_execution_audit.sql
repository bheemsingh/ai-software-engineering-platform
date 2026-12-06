CREATE TABLE tool_execution_audits (
    id UUID PRIMARY KEY,
    agent_instance_id UUID NOT NULL,
    agent_key VARCHAR(80) NOT NULL,
    tool_key VARCHAR(120) NOT NULL,
    success BOOLEAN NOT NULL,
    error_message VARCHAR(2000),
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tool_audit_agent_instance
    ON tool_execution_audits(agent_instance_id, created_at DESC);
