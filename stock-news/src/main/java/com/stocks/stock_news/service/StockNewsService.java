package com.stocks.stock_news.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stocks.stock_news.dto.response.MarketAuxResponse;
import com.stocks.stock_news.exception.NewsFetchException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StockNewsService {

    @Value("${marketaux.api.key}")
    private String apiKey;

    @Value("${marketaux.api.limit:5}")
    private int limit;

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public MarketAuxResponse retrievePortfolioNews(String symbols, String publishedAt) {
        String normalizedPublishedAt = normalizePublishedAt(publishedAt);

        try {
            String jsonResponse = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/news/all")
                            .queryParam("symbols", symbols)
                            .queryParam("filter_entities", true)
                            .queryParam("must_have_entities", true)
                            .queryParam("limit", limit)
                            .queryParam("api_token", apiKey)
                            .queryParamIfPresent("published_at", Optional.ofNullable(normalizedPublishedAt))
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (jsonResponse == null || jsonResponse.isBlank()) {
                throw new NewsFetchException("No response from MarketAux API");
            }

            return objectMapper.readValue(jsonResponse, MarketAuxResponse.class);

        } catch (WebClientResponseException e) {
            String details = "MarketAux request failed with status " + e.getStatusCode() +
                    ". Response: " + e.getResponseBodyAsString() +
                    ". Params: symbols=" + symbols +
                    ", published_at=" + normalizedPublishedAt +
                    ", limit=" + limit;
            throw new NewsFetchException(details, e);
        } catch (JsonProcessingException e) {
            throw new NewsFetchException("Failed to parse MarketAux response", e);
        } catch (Exception e) {
            throw new NewsFetchException("Failed to fetch news from MarketAux API", e);
        }
    }

    private String normalizePublishedAt(String publishedAt) {
        if (publishedAt == null || publishedAt.isBlank()) {
            return null;
        }

        try {
            return OffsetDateTime.parse(publishedAt)
                    .format(DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException ignored) {
            return publishedAt;
        }
    }
}
