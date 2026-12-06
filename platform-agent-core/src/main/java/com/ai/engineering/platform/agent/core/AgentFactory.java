package com.ai.engineering.platform.agent.core;
import java.time.OffsetDateTime;
import java.util.UUID;
/** Creates configured agent instances without external side effects. */
public class AgentFactory {
 public AgentInstance create(AgentSpec spec){if(spec==null)throw new IllegalArgumentException("Agent specification is required");return new AgentInstance(UUID.randomUUID(),spec.agentKey(),spec.name(),spec.version(),spec.type(),AgentStatus.CREATED,OffsetDateTime.now());}
}
