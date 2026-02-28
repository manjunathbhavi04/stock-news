package com.stocks.stock_news.builder;

import com.stocks.stock_news.dto.ai.ArticleInput;
import lombok.Builder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromptBuilder {

    public String buildPrompt(String company, String industry, List<ArticleInput> articles) {

        StringBuilder sb = new StringBuilder();

        sb.append("""
            You are a professional financial analyst.
            
            STRICT RULES:
            1. Use ONLY the provided article data.
            2. Do NOT fabricate financial numbers.
            3. Do NOT introduce external knowledge.
            4. Do NOT omit any article.
            5. Return response strictly in JSON format matching the schema.
            
            Company: """).append(company).append("\n");

        if(industry != null) {
            sb.append("industry: ").append(industry).append("\n");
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
}
