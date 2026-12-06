package com.ai.engineering.platform.llm.api;

public class LlmException extends RuntimeException {
    private final boolean retryable;
    private final int statusCode;
    public LlmException(String message, boolean retryable, int statusCode) {
        super(message); this.retryable = retryable; this.statusCode = statusCode;
    }
    public LlmException(String message, Throwable cause, boolean retryable, int statusCode) {
        super(message, cause); this.retryable = retryable; this.statusCode = statusCode;
    }
    public boolean retryable() { return retryable; }
    public int statusCode() { return statusCode; }
}
