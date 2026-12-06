package com.ai.engineering.platform.knowledge;

import com.ai.engineering.platform.knowledge.KnowledgeSearchResult;
import java.util.List;
import java.util.UUID;

public interface KnowledgeRepository {
    KnowledgeDocumentResponse save(IngestKnowledgeRequest request, List<String> chunks, List<float[]> vectors);
    List<KnowledgeSearchResult> search(UUID projectId, float[] queryVector, int topK);
}
