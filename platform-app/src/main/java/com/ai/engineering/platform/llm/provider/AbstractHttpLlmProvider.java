package com.ai.engineering.platform.llm.provider;

import com.ai.engineering.platform.llm.api.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.*;
import java.time.Duration;

abstract class AbstractHttpLlmProvider {
    protected final HttpClient client;
    protected final ObjectMapper mapper;
    private final Duration requestTimeout;
    protected AbstractHttpLlmProvider(ObjectMapper mapper, Duration timeout) {
        this.mapper = mapper;
        this.requestTimeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }
    protected JsonNode send(String url, String apiKey, String body, String authHeaderName,
                            String authHeaderValue, String extraHeaderName, String extraHeaderValue) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(java.net.URI.create(url))
                    .timeout(requestTimeout)
                    .header("Content-Type", "application/json")
                    .header(authHeaderName, authHeaderValue)
                    .POST(HttpRequest.BodyPublishers.ofString(body));
            if (extraHeaderName != null) builder.header(extraHeaderName, extraHeaderValue);
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                int status = response.statusCode();
                boolean retryable = status == 408 || status == 429 || status >= 500;
                throw new LlmException("LLM provider returned HTTP " + status + ": " +
                        safeError(response.body()), retryable, status);
            }
            return mapper.readTree(response.body());
        } catch (LlmException e) {
            throw e;
        } catch (java.net.http.HttpTimeoutException e) {
            throw new LlmException("LLM request timed out", e, true, 408);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LlmException("LLM request interrupted", e, false, 500);
        } catch (Exception e) {
            throw new LlmException("Unable to call LLM provider", e, true, 502);
        }
    }
    private String safeError(String body) {
        if (body == null) return "no error details";
        String oneLine = body.replaceAll("[\\r\\n]+", " ");
        return oneLine.length() > 500 ? oneLine.substring(0, 500) : oneLine;
    }
}
