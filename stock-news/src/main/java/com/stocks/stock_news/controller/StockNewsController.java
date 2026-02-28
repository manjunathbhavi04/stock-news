package com.stocks.stock_news.controller;

import com.stocks.stock_news.dto.response.MarketAuxResponse;
import com.stocks.stock_news.service.StockNewsService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/news")
public class StockNewsController {

    private final StockNewsService stockNewsService;

    public StockNewsController(StockNewsService stockNewsService) {
        this.stockNewsService = stockNewsService;
    }

    @GetMapping
    public MarketAuxResponse getNews(@RequestParam String symbols) {
        return stockNewsService.retrievePortfolioNews(symbols, "2026-02-28");
    }
}
