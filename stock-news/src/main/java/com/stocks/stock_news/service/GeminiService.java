package com.stocks.stock_news.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.errors.ApiException;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.stocks.stock_news.dto.ai.AiPortfolioReportResponse;
import com.stocks.stock_news.dto.ai.AiStockReport;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model:gemini-3-flash-preview}")
    private String model;

    @Value("${gemini.api.max-retries:3}")
    private int maxRetries;

    @Value("${gemini.api.retry-backoff-ms:5000}")
    private long retryBackoffMs;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiStockReport generateStockReport(String prompt) {
        String rawJson = generateRawJson(prompt);

        try {
            return objectMapper.readValue(rawJson, AiStockReport.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Gemini response is not valid report JSON: " + rawJson, e);
        }
    }

    public List<AiStockReport> generatePortfolioReports(String prompt) {
        String rawJson = generateRawJson(prompt);

        try {
            JsonNode root = objectMapper.readTree(rawJson);

            if (root.isArray()) {
                return objectMapper.readValue(rawJson, new TypeReference<>() {});
            }

            if (root.has("reports")) {
                AiPortfolioReportResponse response = objectMapper.treeToValue(root, AiPortfolioReportResponse.class);
                return response.getReports() == null ? List.of() : response.getReports();
            }

            AiStockReport single = objectMapper.readValue(rawJson, AiStockReport.class);
            return List.of(single);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Gemini response is not valid portfolio JSON: " + rawJson, e);
        }
    }

    public String generateRawJson(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Missing GEMINI_API_KEY environment variable.");
        }

        GenerateContentResponse response = callGeminiWithRetry(prompt);
        String text = response.text();
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Gemini returned empty text response.");
        }

        return cleanupJsonBlock(text);
    }

    private GenerateContentResponse callGeminiWithRetry(String prompt) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .temperature(0.2f)
                .build();

        int attempts = 0;
        while (true) {
            attempts++;
            try (Client client = Client.builder().apiKey(apiKey).build()) {
                return client.models.generateContent(model, prompt, config);
            } catch (ApiException e) {
                if (e.code() != 429 || attempts > maxRetries) {
                    throw e;
                }

                sleep(getRetryDelayMs(e));
            }
        }
    }

    private long getRetryDelayMs(ApiException e) {
        return Math.max(1000L, retryBackoffMs);
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for Gemini retry", ie);
        }
    }

    private String cleanupJsonBlock(String raw) {
        String cleaned = raw == null ? "" : raw.trim();

        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }

        int firstBrace = cleaned.indexOf('{');
        int lastBrace = cleaned.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            cleaned = cleaned.substring(firstBrace, lastBrace + 1);
        }

        return cleaned.trim();
    }
}
