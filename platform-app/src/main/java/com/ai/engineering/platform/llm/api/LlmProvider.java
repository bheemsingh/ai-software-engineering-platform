package com.ai.engineering.platform.llm.api;

public interface LlmProvider {
    String name();
    LlmResponse complete(ProviderRequest request);
}
