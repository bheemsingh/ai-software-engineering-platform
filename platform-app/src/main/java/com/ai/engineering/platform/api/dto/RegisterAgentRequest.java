package com.ai.engineering.platform.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;

public record RegisterAgentRequest(
        @NotBlank
        @Pattern(regexp = "[a-z][a-z0-9-]{2,63}",
                 message = "agentKey must be 3-64 lowercase letters, numbers or hyphens")
        String agentKey,

        @NotBlank
        @Size(max = 120)
        String name,

        @NotBlank
        @Pattern(regexp = "[A-Z_]{2,32}",
                 message = "category must use uppercase letters and underscores")
        String category,

        @Size(max = 2000)
        String description,

        @NotBlank
        @Pattern(regexp = "[0-9]+\\.[0-9]+\\.[0-9]+")
        String version,

        Map<String, Object> configuration) {
}
