package com.example.krikbuzz.ai;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Small Groq client. Returns null on any failure, so every caller needs a fallback. */
@Component
public class Llm {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final ObjectMapper json;
    private final String key;
    private final String model;

    Llm(ObjectMapper json, @Value("${GROQ_API_KEY:}") String key,
            @Value("${GROQ_MODEL:openai/gpt-oss-20b}") String model) {
        this.json = json;
        this.key = key;
        this.model = model;
    }

    public String chat(String system, String user) {
        if (key.isBlank()) return null;
        try {
            var body = Map.of("model", model, "reasoning_effort", "low", "max_completion_tokens", 500,
                    "messages", List.of(Map.of("role", "system", "content", system),
                            Map.of("role", "user", "content", user)));
            var request = HttpRequest.newBuilder(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return null;
            String text = json.readTree(response.body()).path("choices").path(0)
                    .path("message").path("content").asString("").trim();
            return text.isEmpty() ? null : text;
        } catch (Exception e) {
            return null;
        }
    }
}
