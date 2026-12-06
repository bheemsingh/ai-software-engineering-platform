
package com.ai.engineering.platform.knowledge;

import com.ai.engineering.platform.llm.provider.OpenAiEmbeddingProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class KnowledgeProducer {

    private final String provider;
    private final String apiKey;
    private final String model;
    private final String endpoint;
    private final int dimensions;
    private final ObjectMapper mapper;

    public KnowledgeProducer(
            ObjectMapper mapper,
            @ConfigProperty(
                    name = "knowledge.embedding.provider",
                    defaultValue = "hashing"
            ) String provider,
            @ConfigProperty(
                    name = "llm.openai.api-key",
                    defaultValue = ""
            ) String apiKey,
            @ConfigProperty(
                    name = "llm.openai.embedding-model",
                    defaultValue = "text-embedding-3-small"
            ) String model,
            @ConfigProperty(
                    name = "llm.openai.embeddings-endpoint",
                    defaultValue = "https://api.openai.com/v1/embeddings"
            ) String endpoint,
            @ConfigProperty(
                    name = "llm.openai.embedding-dimensions",
                    defaultValue = "384"
            ) int dimensions) {

        this.mapper = mapper;
        this.provider = provider;
        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
        this.dimensions = dimensions;
    }

    @Produces
    @ApplicationScoped
    public EmbeddingProvider embeddingProvider() {

        if ("openai".equalsIgnoreCase(provider)) {

            if (dimensions != 384) {
                throw new IllegalArgumentException(
                        "The current pgvector schema requires exactly 384 embedding dimensions"
                );
            }

            return new OpenAiEmbeddingProvider(
                    mapper,
                    apiKey,
                    model,
                    endpoint,
                    dimensions
            );
        }

        if ("hashing".equalsIgnoreCase(provider)) {
            return new HashingEmbeddingProvider(384);
        }

        throw new IllegalArgumentException(
                "Unsupported knowledge.embedding.provider: " + provider
        );
    }
}
