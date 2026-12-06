package com.ai.engineering.platform.agent;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record ExecuteAgentTaskRequest(@NotBlank String input, Map<String, Object> attributes) { }
