package com.ai.engineering.platform.knowledge;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class RagContextBuilderTest {
    @Test void buildsSourceAttributedContext() {
        var result = new KnowledgeSearchResult(UUID.randomUUID(), "architecture.md", 2, "Service boundaries", 0.12);
        String context = RagContextBuilder.build(List.of(result));
        assertTrue(context.contains("architecture.md"));
        assertTrue(context.contains("Service boundaries"));
    }
}
