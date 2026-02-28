package com.stocks.stock_news.service;

import com.stocks.stock_news.dto.response.MarketAuxResponse;
import com.stocks.stock_news.exception.NewsFetchException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockNewsService {

    @Value("${marketaux.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public MarketAuxResponse retrievePortfolioNews(String symbols, String publishedAfter) {

        LocalDate date = LocalDate.now();

        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/news/all")
                            .queryParam("symbols", symbols)
                            .queryParam("filter_entities", true)
                            .queryParam("must_have_entities", true)
                            .queryParam("limit", 3)
                            .queryParam("api_token", apiKey)
                            .queryParam("published_at",date)
                            .build())
                    .retrieve()
                    .bodyToMono(MarketAuxResponse.class)
                    .block();

        } catch (Exception e) {
            throw new NewsFetchException("Failed to fetch news from MarketAux API", e);
        }
    }
}