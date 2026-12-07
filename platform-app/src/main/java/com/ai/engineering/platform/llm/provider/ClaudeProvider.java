package com.ai.engineering.platform.llm.provider;

import com.ai.engineering.platform.llm.api.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.time.Duration;

@Singleton

public class ClaudeProvider extends AbstractHttpLlmProvider implements LlmProvider {
    private final String apiKey;
    private final String endpoint;
    private final String apiVersion;
    public ClaudeProvider(ObjectMapper mapper,
                          @ConfigProperty(
                                  name = "llm.claude.api-key",
                                  defaultValue = "__NOT_CONFIGURED__"
                          ) String apiKey,
            @ConfigProperty(name="llm.claude.endpoint", defaultValue="https://api.anthropic.com/v1/messages") String endpoint,
            @ConfigProperty(name="llm.claude.api-version", defaultValue="2023-06-01") String apiVersion,
            @ConfigProperty(name="llm.request.timeout-seconds", defaultValue="90") int timeout) {
        super(mapper, Duration.ofSeconds(timeout));
        this.apiKey = apiKey; this.endpoint = endpoint; this.apiVersion = apiVersion;
    }
    @Override public String name() { return "claude"; }
    @Override public LlmResponse complete(ProviderRequest request) {

        if (apiKey == null || apiKey.isBlank() || "__NOT_CONFIGURED__".equals(apiKey)) throw new LlmException("ANTHROPIC_API_KEY is not configured", false, 500);
        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("model", request.model());
            body.put("max_tokens", request.maxOutputTokens());
            body.put("temperature", request.temperature());
            if (request.systemPrompt() != null && !request.systemPrompt().isBlank())
                body.put("system", request.systemPrompt());
            body.putArray("messages").addObject().put("role", "user").put("content", request.prompt());
            long start = System.nanoTime();
            var json = send(endpoint, apiKey, mapper.writeValueAsString(body),
                    "x-api-key", apiKey, "anthropic-version", apiVersion);
            long latency = (System.nanoTime() - start) / 1_000_000;
            StringBuilder content = new StringBuilder();
            json.path("content").forEach(node -> {
                if ("text".equals(node.path("type").asText())) content.append(node.path("text").asText());
            });
            if (content.isEmpty()) throw new LlmException("Claude returned an empty response", false, 502);
            return new LlmResponse(name(), request.model(), content.toString(),
                    json.path("usage").path("input_tokens").asInt(0),
                    json.path("usage").path("output_tokens").asInt(0), latency,
                    json.path("id").asText(null));
        } catch (LlmException e) { throw e; }
        catch (Exception e) { throw new LlmException("Unable to prepare Claude request", e, false, 500); }
    }
}
