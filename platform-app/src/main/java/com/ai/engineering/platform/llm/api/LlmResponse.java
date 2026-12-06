package com.ai.engineering.platform.llm.api;

public record LlmResponse(String provider, String model, String content,
                          int inputTokens, int outputTokens, long latencyMs,
                          String requestId) {}
