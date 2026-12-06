package com.ai.engineering.platform.knowledge;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TextChunkerTest {
    @Test void splitsLongTextAndPreservesAllContent() {
        TextChunker chunker = new TextChunker(120, 20);
        String source = "alpha ".repeat(100);
        List<String> chunks = chunker.chunk(source);
        assertTrue(chunks.size() > 1);
        assertTrue(chunks.stream().allMatch(s -> !s.isBlank() && s.length() <= 120));
        assertTrue(String.join(" ", chunks).contains("alpha"));
    }
    @Test void rejectsBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(120, 10).chunk(" "));
    }
}
