package com.ai.engineering.platform.knowledge;

import java.util.ArrayList;
import java.util.List;

public final class TextChunker {
    private final int maxCharacters;
    private final int overlap;
    public TextChunker(int maxCharacters, int overlap) {
        if (maxCharacters < 100 || overlap < 0 || overlap >= maxCharacters)
            throw new IllegalArgumentException("Invalid chunk size/overlap");
        this.maxCharacters = maxCharacters;
        this.overlap = overlap;
    }
    public List<String> chunk(String content) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Content is required");
        String text = content.replace("\r\n", "\n").trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + maxCharacters, text.length());
            if (end < text.length()) {
                int boundary = text.lastIndexOf(' ', end);
                int paragraph = text.lastIndexOf("\n", end);
                boundary = Math.max(boundary, paragraph);
                if (boundary > start + maxCharacters / 2) end = boundary;
            }
            String part = text.substring(start, end).trim();
            if (!part.isEmpty()) chunks.add(part);
            if (end >= text.length()) break;
            start = Math.max(start + 1, end - overlap);
        }
        return List.copyOf(chunks);
    }
}
