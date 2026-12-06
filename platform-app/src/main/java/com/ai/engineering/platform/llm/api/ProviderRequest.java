package com.ai.engineering.platform.llm.api;

public record ProviderRequest(String model, String systemPrompt, String prompt,
                              double temperature, int maxOutputTokens) {}
