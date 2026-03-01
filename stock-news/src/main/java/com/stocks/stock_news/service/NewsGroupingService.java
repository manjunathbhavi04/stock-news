package com.stocks.stock_news.service;

import com.stocks.stock_news.entity.Article;
import com.stocks.stock_news.entity.Entity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class NewsGroupingService {
    public Map<String, List<Article>> groupBySymbol(
            List<Article> articles,
            List<String> portfolioSymbols
    ) {
        Map<String, List<Article>> grouped = new LinkedHashMap<>();
        Map<String, Set<String>> seenPerSymbol = new HashMap<>();

        for(String symbol: portfolioSymbols) {
            grouped.put(symbol, new ArrayList<>());
            seenPerSymbol.put(symbol, new HashSet<>());
        }

        if (articles == null) {
            return grouped;
        }

        for(Article article: articles) {
            if (article.getEntities() == null) {
                continue;
            }

            for(Entity entity: article.getEntities()) {
                if(grouped.containsKey(entity.getSymbol())) {
                    String symbol = entity.getSymbol();
                    String articleKey = buildArticleKey(article);
                    if (seenPerSymbol.get(symbol).add(articleKey)) {
                        grouped.get(symbol).add(article);
                    }
                }
            }
        }

        return grouped;
    }

    private String buildArticleKey(Article article) {
        if (article.getUuid() != null && !article.getUuid().isBlank()) {
            return article.getUuid();
        }

        return String.join("|",
                Objects.toString(article.getTitle(), ""),
                Objects.toString(article.getPublishedAt(), ""),
                Objects.toString(article.getUrl(), "")
        );
    }
}
