package com.ai.engineering.platform.agent.core;
import java.util.Map;
import java.util.Objects;
/** Immutable, validated factory input. */
public record AgentSpec(String agentKey, String name, String version, AgentType type, String instructions, Map<String,Object> configuration) {
 public AgentSpec { agentKey=requireText(agentKey,"agentKey"); name=requireText(name,"name"); version=requireText(version,"version"); Objects.requireNonNull(type,"type is required"); instructions=instructions==null?"":instructions; configuration=configuration==null?Map.of():Map.copyOf(configuration); }
 private static String requireText(String v,String field){if(v==null||v.isBlank())throw new IllegalArgumentException(field+" must not be blank");return v.trim();}
}
