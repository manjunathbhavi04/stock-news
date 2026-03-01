package com.stocks.stock_news.scheduler;

import com.stocks.stock_news.builder.PromptBuilder;
import com.stocks.stock_news.dto.ai.AiStockReport;
import com.stocks.stock_news.dto.ai.ArticleInput;
import com.stocks.stock_news.dto.response.MarketAuxResponse;
import com.stocks.stock_news.entity.Article;
import com.stocks.stock_news.entity.Entity;
import com.stocks.stock_news.service.EmailService;
import com.stocks.stock_news.service.GeminiService;
import com.stocks.stock_news.service.LastRunTimeService;
import com.stocks.stock_news.service.NewsGroupingService;
import com.stocks.stock_news.service.PdfService;
import com.stocks.stock_news.service.StockNewsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProcessDailyPortfolio {

    private static final Logger log = LoggerFactory.getLogger(ProcessDailyPortfolio.class);

    private final StockNewsService stockNewsService;
    private final LastRunTimeService lastRunTimeService;
    private final NewsGroupingService newsGroupingService;
    private final PromptBuilder promptBuilder;
    private final GeminiService geminiService;
    private final PdfService pdfService;
    private final EmailService emailService;

    @Value("${portfolio.symbols}")
    private String portfolioSymbolsConfig;

    @Value("${portfolio.report.recipient:${spring.mail.username}}")
    private String reportRecipient;

    @Value("${portfolio.report.subject-prefix:Daily Portfolio Stock News}")
    private String reportSubjectPrefix;

    @Scheduled(cron = "${portfolio.cron:0 0 18 * * *}", zone = "${portfolio.zone:America/New_York}")
    public void processDailyPortfolio() {
        runPortfolioProcess();
    }

    public void runPortfolioProcess() {
        try {
            String lastRunTime = lastRunTimeService.getLastRunTime();
            List<String> portfolioSymbols = parseSymbols(portfolioSymbolsConfig);

            if (portfolioSymbols.isEmpty()) {
                log.warn("No portfolio symbols configured. Skipping daily process.");
                return;
            }

            String symbolsCsv = String.join(",", portfolioSymbols);
            MarketAuxResponse response = stockNewsService.retrievePortfolioNews(symbolsCsv, lastRunTime);
            Map<String, List<Article>> grouped =
                    newsGroupingService.groupBySymbol(response.getData(), portfolioSymbols);

            Map<String, List<ArticleInput>> aiArticlesBySymbol = new LinkedHashMap<>();
            Map<String, String> industryBySymbol = new LinkedHashMap<>();

            for (String symbol : portfolioSymbols) {
                try {
                    List<Article> companyArticles = grouped.getOrDefault(symbol, Collections.emptyList());

                    if (companyArticles.isEmpty()) {
                        log.info("No news found for {} in this run window", symbol);
                        continue;
                    }

                    List<ArticleInput> aiArticles = companyArticles.stream()
                            .map(article -> {
                                Double sentiment = findEntityForSymbol(article.getEntities(), symbol)
                                        .map(Entity::getSentimentScore)
                                        .orElse(null);

                                return ArticleInput.builder()
                                        .title(article.getTitle())
                                        .snippet(article.getSnippet())
                                        .publishedAt(article.getPublishedAt())
                                        .sentimentScore(sentiment)
                                        .build();
                            })
                            .toList();

                    String industry = findEntityForSymbol(companyArticles.get(0).getEntities(), symbol)
                            .map(Entity::getIndustry)
                            .orElse("Unknown");

                    aiArticlesBySymbol.put(symbol, aiArticles);
                    industryBySymbol.put(symbol, industry);
                } catch (Exception symbolError) {
                    log.error("Failed to prepare prompt data for symbol {}", symbol, symbolError);
                }
            }

            if (aiArticlesBySymbol.isEmpty()) {
                log.info("No analyzable portfolio news reports generated.");
                lastRunTimeService.updateLastRunTime();
                return;
            }

            String portfolioPrompt = promptBuilder.buildPortfolioPrompt(industryBySymbol, aiArticlesBySymbol);
            List<AiStockReport> reports = geminiService.generatePortfolioReports(portfolioPrompt);
            reports = normalizeReports(reports, industryBySymbol);

            if (reports.isEmpty()) {
                log.info("No analyzable portfolio news reports generated.");
                lastRunTimeService.updateLastRunTime();
                return;
            }

            LocalDate today = LocalDate.now();
            File pdfReport = pdfService.createDailyReportPdf(today, reports, grouped);

            String subject = reportSubjectPrefix + " - " + today;
            String body = "Attached is your daily portfolio stock news report. " +
                    "Symbols: " + String.join(", ", portfolioSymbols);

            emailService.sendEmailWithAttachment(reportRecipient, subject, body, pdfReport);
            lastRunTimeService.updateLastRunTime();
            log.info("Daily stock-news report generated and emailed to {}", reportRecipient);

        } catch (Exception e) {
            log.error("Portfolio job failed", e);
        }
    }

    private Optional<Entity> findEntityForSymbol(List<Entity> entities, String symbol) {
        if (entities == null) {
            return Optional.empty();
        }

        return entities.stream()
                .filter(Objects::nonNull)
                .filter(entity -> symbol.equals(entity.getSymbol()))
                .findFirst();
    }

    private List<String> parseSymbols(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }

        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();
    }

    private List<AiStockReport> normalizeReports(List<AiStockReport> reports,
                                                 Map<String, String> industryBySymbol) {
        if (reports == null || reports.isEmpty()) {
            return List.of();
        }

        List<AiStockReport> normalized = new ArrayList<>();
        for (AiStockReport report : reports) {
            if (report == null) {
                continue;
            }

            String company = report.getCompany();
            if (company != null) {
                company = company.trim();
                report.setCompany(company);
            }

            if ((company != null && !company.isBlank()) &&
                    (report.getIndustry() == null || report.getIndustry().isBlank())) {
                String fallbackIndustry = industryBySymbol.get(company);
                if (fallbackIndustry != null && !fallbackIndustry.isBlank()) {
                    report.setIndustry(fallbackIndustry);
                }
            }

            normalized.add(report);
        }

        return normalized;
    }
}
