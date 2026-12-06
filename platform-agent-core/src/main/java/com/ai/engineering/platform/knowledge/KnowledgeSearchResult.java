package com.ai.engineering.platform.knowledge;

import java.util.UUID;

public record KnowledgeSearchResult(UUID documentId, String sourceName, int chunkIndex,
                                    String content, double distance) {}
