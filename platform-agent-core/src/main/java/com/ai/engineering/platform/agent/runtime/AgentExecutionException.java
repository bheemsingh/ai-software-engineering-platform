package com.ai.engineering.platform.agent.runtime;

public class AgentExecutionException extends RuntimeException {
    public AgentExecutionException(String message, Throwable cause) { super(message, cause); }
    public AgentExecutionException(String message) { super(message); }
}
