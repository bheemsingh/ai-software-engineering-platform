package com.ai.engineering.platform.knowledge;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HashingEmbeddingProviderTest {
    @Test void returnsNormalizedDeterministicVector() {
        var provider = new HashingEmbeddingProvider(384);
        float[] first = provider.embed("agentic software engineering");
        float[] second = provider.embed("agentic software engineering");
        assertEquals(384, first.length);
        assertArrayEquals(first, second);
        double norm = 0;
        for (float value : first) norm += value * value;
        assertEquals(1.0, Math.sqrt(norm), 0.0001);
    }
}
