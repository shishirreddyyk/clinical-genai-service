package com.shishir.clinicalgenai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shishir.clinicalgenai.config.GenAiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Integrates a cloud GenAI service (Anthropic Messages API) into the Java
 * application. Active only under the {@code anthropic} profile and when an
 * API key is configured, so the default build and CI never require a secret.
 *
 * <p>The model is instructed to return strict JSON, which is parsed into the
 * provider-agnostic {@link GenAiResult}. Network and parsing failures are
 * surfaced as {@link GenAiException} for the global handler to translate.
 */
@Component
@Profile("anthropic")
public class AnthropicGenAiClient implements GenAiClient {

    private static final Logger log = LoggerFactory.getLogger(AnthropicGenAiClient.class);
    private static final String ENDPOINT = "https://api.anthropic.com/v1/messages";
    private static final String API_VERSION = "2023-06-01";

    private static final String SYSTEM_PROMPT = """
            You structure a clinical note into JSON. Return ONLY a JSON object,
            no prose and no markdown fences, with exactly these keys:
            "chiefComplaint" (string), "keyFindings" (array of strings),
            "suggestedFollowUp" (string). The input is synthetic, non-PHI text.
            """;

    private final GenAiProperties props;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public AnthropicGenAiClient(GenAiProperties props) {
        this.props = props;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public GenAiResult structure(String note) {
        if (props.getApiKey() == null || props.getApiKey().isBlank()) {
            throw new GenAiException("ANTHROPIC_API_KEY is not configured");
        }
        try {
            String body = buildRequestBody(note);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .timeout(Duration.ofSeconds(props.getTimeoutSeconds()))
                    .header("content-type", "application/json")
                    .header("x-api-key", props.getApiKey())
                    .header("anthropic-version", API_VERSION)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() / 100 != 2) {
                throw new GenAiException(
                        "GenAI provider returned status " + response.statusCode());
            }
            return parse(response.body());
        } catch (GenAiException e) {
            throw e;
        } catch (java.io.IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.warn("GenAI call failed: {}", e.getMessage());
            throw new GenAiException("GenAI call failed: " + e.getMessage());
        }
    }

    private String buildRequestBody(String note) {
        ObjectNode root = mapper.createObjectNode();
        root.put("model", props.getModel());
        root.put("max_tokens", 1024);
        root.put("system", SYSTEM_PROMPT);
        ArrayNode messages = root.putArray("messages");
        ObjectNode userMsg = messages.addObject();
        userMsg.put("role", "user");
        userMsg.put("content", "Clinical note:\n" + note);
        return root.toString();
    }

    private GenAiResult parse(String responseBody) {
        try {
            JsonNode root = mapper.readTree(responseBody);
            String text = root.path("content").path(0).path("text").asText("");
            String json = stripFences(text);
            JsonNode out = mapper.readTree(json);

            List<String> findings = new ArrayList<>();
            JsonNode arr = out.path("keyFindings");
            if (arr.isArray()) {
                arr.forEach(n -> findings.add(n.asText()));
            }
            return new GenAiResult(
                    out.path("chiefComplaint").asText("Not stated"),
                    findings.isEmpty() ? List.of("No findings returned") : findings,
                    out.path("suggestedFollowUp").asText("Routine follow-up recommended"),
                    props.getModel());
        } catch (Exception e) {
            throw new GenAiException("Could not parse GenAI response: " + e.getMessage());
        }
    }

    private String stripFences(String text) {
        String t = text.strip();
        if (t.startsWith("```")) {
            t = t.replaceFirst("^```[a-zA-Z]*\\s*", "").replaceFirst("```\\s*$", "");
        }
        return t.strip();
    }

    @Override
    public String modelName() {
        return props.getModel();
    }
}
