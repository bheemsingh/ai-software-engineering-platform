package com.ai.engineering.platform.knowledge;

import java.util.List;
import java.util.stream.Collectors;

public final class RagContextBuilder {
    private RagContextBuilder() {}
    public static String build(List<KnowledgeSearchResult> results) {
        if (results == null || results.isEmpty()) return "No relevant knowledge was retrieved.";
        return results.stream().map(r -> "[Source: " + r.sourceName() + ", chunk: " + r.chunkIndex() + "]\n" + r.content())
                .collect(Collectors.joining("\n\n---\n\n"));
    }
}
