CREATE TABLE prompt_templates (
    id UUID PRIMARY KEY,
    prompt_key VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE prompt_versions (
    id UUID PRIMARY KEY,
    prompt_id UUID NOT NULL REFERENCES prompt_templates(id) ON DELETE CASCADE,
    version INTEGER NOT NULL,
    system_prompt TEXT NOT NULL,
    user_template TEXT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(prompt_id, version),
    CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED'))
);
CREATE UNIQUE INDEX uq_prompt_one_published
    ON prompt_versions(prompt_id) WHERE status='PUBLISHED';

CREATE TABLE llm_usage_records (
    id UUID PRIMARY KEY,
    provider VARCHAR(32) NOT NULL,
    model VARCHAR(120) NOT NULL,
    input_tokens INTEGER NOT NULL DEFAULT 0,
    output_tokens INTEGER NOT NULL DEFAULT 0,
    estimated_cost_usd NUMERIC(14,8) NOT NULL DEFAULT 0,
    latency_ms BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(16) NOT NULL,
    prompt_key VARCHAR(80),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_llm_usage_created ON llm_usage_records(created_at DESC);
