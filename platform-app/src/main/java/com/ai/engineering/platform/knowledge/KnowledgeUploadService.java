package com.ai.engineering.platform.knowledge;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class KnowledgeUploadService {
    private final DocumentTextExtractor extractor;
    private final KnowledgeService knowledgeService;
    public KnowledgeUploadService(DocumentTextExtractor extractor, KnowledgeService knowledgeService) {
        this.extractor = extractor;
        this.knowledgeService = knowledgeService;
    }
    public KnowledgeDocumentResponse upload(UploadKnowledgeRequest request) {
        var extracted = extractor.extract(request);
        return knowledgeService.ingest(new IngestKnowledgeRequest(request.projectId(), extracted.fileName(),
                extracted.sourceType(), extracted.text()));
    }
}
