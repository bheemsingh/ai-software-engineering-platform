package com.ai.engineering.platform.knowledge;

public interface EmbeddingProvider {
    int dimensions();
    float[] embed(String text);
}
