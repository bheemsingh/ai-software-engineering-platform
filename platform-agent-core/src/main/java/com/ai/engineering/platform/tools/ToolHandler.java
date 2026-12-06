package com.ai.engineering.platform.tools;

import java.util.Map;

public interface ToolHandler {
    Map<String, Object> execute(Map<String, Object> input);
}
