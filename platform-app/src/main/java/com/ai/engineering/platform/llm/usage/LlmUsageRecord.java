package com.ai.engineering.platform.llm.usage;

import java.util.UUID;

public record LlmUsageRecord(UUID id, String provider, String model, int inputTokens,
                             int outputTokens, double estimatedCostUsd, long latencyMs,
                             String status, String promptKey) {}
