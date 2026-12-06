package com.ai.engineering.platform.tools;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record ExecuteToolRequest(@NotBlank String toolKey, Map<String, Object> input) { }
