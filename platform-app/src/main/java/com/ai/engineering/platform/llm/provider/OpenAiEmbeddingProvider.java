
package com.ai.engineering.platform.llm.provider;

import com.ai.engineering.platform.knowledge.EmbeddingProvider;
import com.ai.engineering.platform.llm.api.LlmException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;


import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;

public class OpenAiEmbeddingProvider
        extends AbstractHttpLlmProvider
        implements EmbeddingProvider {

    private final String apiKey;
    private final String model;
    private final String endpoint;
    private final int dimensions;

    public OpenAiEmbeddingProvider(
            ObjectMapper mapper,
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

        super(mapper, Duration.ofSeconds(60));

        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
        this.dimensions = dimensions;
    }

    @Override
    public int dimensions() {
        return dimensions;
    }

    @Override
    public float[] embed(String text) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OPENAI_API_KEY is not configured for real embeddings"
            );
        }

        try {
            ObjectNode body = mapper.createObjectNode();

            body.put("model", model);
            body.put("input", text);
            body.put("dimensions", dimensions);

            var json = send(
                    endpoint,
                    apiKey,
                    mapper.writeValueAsString(body),
                    "Authorization",
                    "Bearer " + apiKey,
                    null,
                    null
            );

            var data = json.path("data")
                    .path(0)
                    .path("embedding");

            if (!data.isArray() || data.size() != dimensions) {
                throw new IllegalStateException(
                        "Embedding API returned unexpected vector dimensions"
                );
            }

            float[] vector = new float[dimensions];

            for (int i = 0; i < dimensions; i++) {
                vector[i] = (float) data.get(i).asDouble();
            }

            return vector;

        } catch (LlmException e) {
            throw e;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to create embedding",
                    e
            );
        }
    }
}
