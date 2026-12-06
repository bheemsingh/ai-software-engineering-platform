
package com.ai.engineering.platform.knowledge;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class KnowledgeService {

    private final KnowledgeRepository repository;
    private final EmbeddingProvider embeddingProvider;
    private final TextChunker chunker;

    public KnowledgeService(
            KnowledgeRepository repository,
            EmbeddingProvider embeddingProvider) {

        this.repository = repository;
        this.embeddingProvider = embeddingProvider;
        this.chunker = new TextChunker(1200, 150);
    }

    @Transactional
    public KnowledgeDocumentResponse ingest(IngestKnowledgeRequest request) {

        if (request == null || request.sourceType() == null
                || request.content() == null || request.content().isBlank()) {
            throw new IllegalArgumentException(
                    "Source type and content are required"
            );
        }

        String type = request.sourceType().toUpperCase();

        if (!List.of("TXT", "TEXT", "MARKDOWN", "MD", "PDF", "DOCX")
                .contains(type)) {
            throw new IllegalArgumentException(
                    "Supported source types are TXT, TEXT, MARKDOWN, MD, PDF and DOCX"
            );
        }

        List<String> chunks = chunker.chunk(request.content());

        List<float[]> vectors = chunks.stream()
                .map(embeddingProvider::embed)
                .toList();

        return repository.save(request, chunks, vectors);
    }

    public KnowledgeSearchResponse search(
            UUID projectId,
            String query,
            int topK) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Query is required");
        }

        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException(
                    "topK must be between 1 and 20"
            );
        }

        List<KnowledgeSearchResult> results = repository.search(
                projectId,
                embeddingProvider.embed(query),
                topK
        );

        return new KnowledgeSearchResponse(
                query,
                results,
                RagContextBuilder.build(results)
        );
    }
}
