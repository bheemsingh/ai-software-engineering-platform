package com.ai.engineering.platform.llm.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.Map;

public record LlmRequest(
        @Size(max=100000) String prompt,
        String systemPrompt,
        String provider,
        String model,
        @Min(0) @Max(2) Double temperature,
        @Min(1) @Max(32000) Integer maxOutputTokens,
        Map<String, String> variables,
        String promptKey,
        String promptVersion) {}
