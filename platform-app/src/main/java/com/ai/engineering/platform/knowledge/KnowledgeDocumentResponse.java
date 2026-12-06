package com.ai.engineering.platform.knowledge;

import java.time.OffsetDateTime;
import java.util.UUID;

public record KnowledgeDocumentResponse(UUID id, UUID projectId, String sourceName,
                                        String sourceType, int chunkCount, OffsetDateTime createdAt) {}
