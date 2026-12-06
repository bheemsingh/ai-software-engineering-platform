package com.ai.engineering.platform.knowledge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Deterministic local development embedder. It is NOT a semantic embedding model.
 * Replace with an OpenAI/Claude-compatible embedding adapter for production RAG.
 */
public final class HashingEmbeddingProvider implements EmbeddingProvider {
    private final int dimensions;
    public HashingEmbeddingProvider(int dimensions) {
        if (dimensions < 8) throw new IllegalArgumentException("dimensions must be >= 8");
        this.dimensions = dimensions;
    }
    @Override public int dimensions() { return dimensions; }
    @Override public float[] embed(String text) {
        float[] vector = new float[dimensions];
        String normalized = text == null ? "" : text.toLowerCase().replaceAll("[^a-z0-9]+", " ").trim();
        for (String token : normalized.split("\\s+")) {
            if (token.isBlank()) continue;
            byte[] hash;
            try { hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)); }
            catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
            for (int i = 0; i < 4; i++) {
                int index = Math.floorMod(((hash[i*4] & 0xff) << 24) | ((hash[i*4+1] & 0xff) << 16)
                        | ((hash[i*4+2] & 0xff) << 8) | (hash[i*4+3] & 0xff), dimensions);
                vector[index] += (hash[16+i] & 1) == 0 ? 1f : -1f;
            }
        }
        double norm = 0;
        for (float value : vector) norm += value * value;
        if (norm > 0) {
            float scale = (float)(1.0 / Math.sqrt(norm));
            for (int i = 0; i < vector.length; i++) vector[i] *= scale;
        }
        return vector;
    }
}
