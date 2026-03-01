package com.stocks.stock_news.builder;

import com.stocks.stock_news.dto.ai.ArticleInput;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class PromptBuilder {

    public String buildPrompt(String company, String industry, List<ArticleInput> articles) {

        StringBuilder sb = new StringBuilder();

        sb.append("""
            You are a professional financial analyst.

            Use only the provided data for this company and return strict JSON.
            Do not use markdown, no code fences, and no extra fields.

            JSON schema:
            {
              "company": "string",
              "industry": "string",
              "article_analysis": [
                {
                  "title": "string",
                  "summary": "string",
                  "sentiment_interpretation": "string",
                  "risk_flags": ["string"]
                }
              ],
              "overall_sentiment_assessment": "string",
              "key_positive_signals": ["string"],
              "key_risks": ["string"],
              "investment_outlook": "string",
              "confidence_level": "High|Medium|Low"
            }
            
            Company: """).append(company).append("\n");

        if(industry != null) {
            sb.append("Industry: ").append(industry).append("\n");
        }

        sb.append("\nArticles:\n\n");

        int index = 1;

        for(ArticleInput article: articles) {
            sb.append("Article ").append(index++).append(":\n");
            sb.append("Title: ").append(article.getTitle()).append("\n");
            sb.append("Published: ").append(article.getPublishedAt()).append("\n");
            sb.append("Snippet: ").append(article.getSnippet()).append("\n");

            if (article.getSentimentScore() != null) {
                sb.append("Sentiment Score: ")
                        .append(article.getSentimentScore())
                        .append("\n");
            } else {
                sb.append("Sentiment Score: Not provided\n");
            }

            sb.append("\n");
        }
        return sb.toString();
    }

    public String buildPortfolioPrompt(Map<String, String> industryBySymbol,
                                       Map<String, List<ArticleInput>> articlesBySymbol) {
        StringBuilder sb = new StringBuilder();

        sb.append("""
            You are a professional financial analyst.

            Analyze each company section below and return STRICT JSON only.
            Do not use markdown, code fences, or extra keys.
            Use only provided article data. No external assumptions.

            Output schema:
            {
              "reports": [
                {
                  "company": "SYMBOL",
                  "industry": "string",
                  "article_analysis": [
                    {
                      "title": "string",
                      "summary": "string",
                      "sentiment_interpretation": "string",
                      "risk_flags": ["string"]
                    }
                  ],
                  "overall_sentiment_assessment": "string",
                  "key_positive_signals": ["string"],
                  "key_risks": ["string"],
                  "investment_outlook": "string",
                  "confidence_level": "High|Medium|Low"
                }
              ]
            }

            STRICT OUTPUT RULES:
            1) Include one report object for every company section provided below.
            2) company must exactly match the symbol (e.g., TSLA, AAPL).
            3) Keep article_analysis grounded in that symbol's provided articles only.
            """);

        int section = 1;
        for (Map.Entry<String, List<ArticleInput>> entry : articlesBySymbol.entrySet()) {
            String symbol = entry.getKey();
            String industry = industryBySymbol.getOrDefault(symbol, "Unknown");
            List<ArticleInput> articles = entry.getValue();

            sb.append("\nCompany Section ").append(section++).append(":\n");
            sb.append("Symbol: ").append(symbol).append("\n");
            sb.append("Industry: ").append(industry).append("\n");
            sb.append("Articles:\n");

            int articleIndex = 1;
            for (ArticleInput article : articles) {
                sb.append("Article ").append(articleIndex++).append(":\n");
                sb.append("Title: ").append(article.getTitle()).append("\n");
                sb.append("Published: ").append(article.getPublishedAt()).append("\n");
                sb.append("Snippet: ").append(article.getSnippet()).append("\n");
                sb.append("Sentiment Score: ")
                        .append(article.getSentimentScore() == null ? "Not provided" : article.getSentimentScore())
                        .append("\n\n");
            }
        }

        return sb.toString();
    }
}
