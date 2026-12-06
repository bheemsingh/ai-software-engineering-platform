package com.ai.engineering.platform.agent.core;
import java.time.OffsetDateTime;
import java.util.UUID;
/** Runtime instance metadata; actual LLM/tool execution is added in later modules. */
public record AgentInstance(UUID instanceId,String agentKey,String name,String version,AgentType type,AgentStatus status,OffsetDateTime createdAt) {}
