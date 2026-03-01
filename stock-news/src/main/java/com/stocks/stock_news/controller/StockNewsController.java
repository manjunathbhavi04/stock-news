package com.stocks.stock_news.controller;

import com.stocks.stock_news.dto.response.MarketAuxResponse;
import com.stocks.stock_news.service.StockNewsService;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/news")
public class StockNewsController {

    private final StockNewsService stockNewsService;

    public StockNewsController(StockNewsService stockNewsService) {
        this.stockNewsService = stockNewsService;
    }

    @GetMapping
    public MarketAuxResponse getNews(@RequestParam String symbols,
                                     @RequestParam(required = false) String publishedAt) {
        String defaultWindowStart = OffsetDateTime.now(ZoneOffset.UTC)
                .minusDays(1)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        return stockNewsService.retrievePortfolioNews(symbols,
                publishedAt == null || publishedAt.isBlank() ? defaultWindowStart : publishedAt);
    }
}
