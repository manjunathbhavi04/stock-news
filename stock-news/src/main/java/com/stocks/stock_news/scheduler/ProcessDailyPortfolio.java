package com.stocks.stock_news.scheduler;

import com.stocks.stock_news.builder.PromptBuilder;
import com.stocks.stock_news.dto.response.MarketAuxResponse;
import com.stocks.stock_news.entity.Article;
import com.stocks.stock_news.service.GeminiService;
import com.stocks.stock_news.service.LastRunTimeService;
import com.stocks.stock_news.service.NewsGroupingService;
import com.stocks.stock_news.service.StockNewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProcessDailyPortfolio {

    private final StockNewsService stockNewsService;
    private final LastRunTimeService lastRunTimeService;
    private final NewsGroupingService newsGroupingService;
    private final PromptBuilder promptBuilder;
    private final GeminiService geminiService;

    private static final String SYMBOLS = "TSLA,AAPL,MSFT";

    @Scheduled(cron = "0 0 18 * * ?") // 6 PM daily
    public void processDailyPortfolio() {

        try {
            String lastRunTime = lastRunTimeService.getLastRunTime();

            MarketAuxResponse response =
                    stockNewsService.retrievePortfolioNews(SYMBOLS, lastRunTime);

            //process data
            List<String> portfolioSymbols = List.of(SYMBOLS.split(","));
            List<Article> articles = response.getData();

            // group by symbols
            Map<String, List<Article>> grouped =
                    newsGroupingService.groupBySymbol(articles, portfolioSymbols);



            lastRunTimeService.updateLastRunTime();

        } catch (Exception e) {
            // log error
            System.err.println("Portfolio job failed: " + e.getMessage());
        }
    }
}