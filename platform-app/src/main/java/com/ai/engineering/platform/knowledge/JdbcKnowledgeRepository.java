package com.ai.engineering.platform.knowledge;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.*;

@ApplicationScoped
public class JdbcKnowledgeRepository implements KnowledgeRepository {
    private final DataSource dataSource;
    public JdbcKnowledgeRepository(DataSource dataSource) { this.dataSource = dataSource; }

    @Override
    @Transactional
    public KnowledgeDocumentResponse save(IngestKnowledgeRequest request, List<String> chunks, List<float[]> vectors) {
        if (chunks.size() != vectors.size()) throw new IllegalArgumentException("Chunk/vector count mismatch");
        UUID documentId = UUID.randomUUID();
        String hash = sha256(request.content());
        try (Connection c = dataSource.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO knowledge_documents(id, project_id, source_name, source_type, content_hash, chunk_count)
                VALUES (?, ?, ?, ?, ?, ?)
                """)) {
                ps.setObject(1, documentId);
                ps.setObject(2, request.projectId());
                ps.setString(3, request.sourceName());
                ps.setString(4, request.sourceType().toUpperCase(Locale.ROOT));
                ps.setString(5, hash);
                ps.setInt(6, chunks.size());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO knowledge_chunks(id, document_id, chunk_index, content, embedding, metadata_json)
                VALUES (?, ?, ?, ?, ?::vector, ?)
                """)) {
                for (int i = 0; i < chunks.size(); i++) {
                    ps.setObject(1, UUID.randomUUID());
                    ps.setObject(2, documentId);
                    ps.setInt(3, i);
                    ps.setString(4, chunks.get(i));
                    ps.setString(5, vectorLiteral(vectors.get(i)));
                    ps.setString(6, "{}");
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return new KnowledgeDocumentResponse(documentId, request.projectId(), request.sourceName(),
                    request.sourceType().toUpperCase(Locale.ROOT), chunks.size(), OffsetDateTime.now());
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to persist knowledge document", e);
        }
    }

    @Override
    public List<KnowledgeSearchResult> search(UUID projectId, float[] queryVector, int topK) {
        String sql = """
            SELECT d.id, d.source_name, c.chunk_index, c.content, (c.embedding <=> ?::vector) AS distance
            FROM knowledge_chunks c
            JOIN knowledge_documents d ON d.id = c.document_id
            WHERE (?::uuid IS NULL OR d.project_id = ?::uuid)
            ORDER BY c.embedding <=> ?::vector
            LIMIT ?
            """;
        String vector = vectorLiteral(queryVector);
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, vector);
            ps.setObject(2, projectId);
            ps.setObject(3, projectId);
            ps.setString(4, vector);
            ps.setInt(5, topK);
            try (ResultSet rs = ps.executeQuery()) {
                List<KnowledgeSearchResult> results = new ArrayList<>();
                while (rs.next()) results.add(new KnowledgeSearchResult(
                        rs.getObject(1, UUID.class), rs.getString(2), rs.getInt(3),
                        rs.getString(4), rs.getDouble(5)));
                return results;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to search knowledge base", e);
        }
    }

    private static String vectorLiteral(float[] vector) {
        if (vector == null || vector.length != 384) throw new IllegalArgumentException("Embedding must have 384 dimensions");
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (float value : vector) {
            if (!Float.isFinite(value)) throw new IllegalArgumentException("Embedding contains a non-finite value");
            joiner.add(Float.toString(value));
        }
        return joiner.toString();
    }
    private static String sha256(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
