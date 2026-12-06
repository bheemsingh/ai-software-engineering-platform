package com.ai.engineering.platform.tools;

import java.util.Map;

/** Safe demonstration tool: analyzes supplied text without network, filesystem or process access. */
public class TextAnalyzeToolHandler implements ToolHandler {
    @Override public Map<String, Object> execute(Map<String, Object> input) {
        Object value = input.get("text");
        if (!(value instanceof String text) || text.isBlank())
            throw new IllegalArgumentException("Input field 'text' must be a non-empty string");
        int words = text.trim().split("\\s+").length;
        return Map.of("characters", text.length(), "words", words);
    }
}
