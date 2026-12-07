package com.ai.engineering.platform.llm.provider;

import com.ai.engineering.platform.llm.api.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.time.Duration;

@Singleton
public class OpenAiProvider extends AbstractHttpLlmProvider implements LlmProvider {
    private final String apiKey;
    private final String endpoint;
    public OpenAiProvider(ObjectMapper mapper,
                          @ConfigProperty(
                                  name = "llm.openai.api-key",
                                  defaultValue = "__NOT_CONFIGURED__"
                          ) String apiKey,
            @ConfigProperty(name="llm.openai.endpoint", defaultValue="https://api.openai.com/v1/chat/completions") String endpoint,
            @ConfigProperty(name="llm.request.timeout-seconds", defaultValue="90") int timeout) {
        super(mapper, Duration.ofSeconds(timeout));
        this.apiKey = apiKey; this.endpoint = endpoint;
    }
    @Override public String name() { return "openai"; }
    @Override public LlmResponse complete(ProviderRequest request) {
        if (apiKey == null || apiKey.isBlank()  || "__NOT_CONFIGURED__".equals(apiKey)) throw new LlmException("OPENAI_API_KEY is not configured", false, 500);
        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("model", request.model());
            body.put("temperature", request.temperature());
            body.put("max_tokens", request.maxOutputTokens());
            var messages = body.putArray("messages");
            if (request.systemPrompt() != null && !request.systemPrompt().isBlank())
                messages.addObject().put("role", "system").put("content", request.systemPrompt());
            messages.addObject().put("role", "user").put("content", request.prompt());
            long start = System.nanoTime();
            var json = send(endpoint, apiKey, mapper.writeValueAsString(body), "Authorization", "Bearer " + apiKey, null, null);
            long latency = (System.nanoTime() - start) / 1_000_000;
            String content = json.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) throw new LlmException("OpenAI returned an empty response", false, 502);
            return new LlmResponse(name(), request.model(), content,
                    json.path("usage").path("prompt_tokens").asInt(0),
                    json.path("usage").path("completion_tokens").asInt(0), latency,
                    json.path("id").asText(null));
        } catch (LlmException e) { throw e; }
        catch (Exception e) { throw new LlmException("Unable to prepare OpenAI request", e, false, 500); }
    }
}
