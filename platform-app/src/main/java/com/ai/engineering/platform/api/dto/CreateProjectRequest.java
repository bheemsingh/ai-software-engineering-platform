package com.ai.engineering.platform.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z][A-Za-z0-9_-]{1,19}",
                 message = "projectKey must be 2-20 characters and start with a letter")
        String projectKey,

        @NotBlank
        @Size(max = 120)
        String name,

        @Size(max = 2000)
        String description) {
}
