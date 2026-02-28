package com.stocks.stock_news.service;

import com.stocks.stock_news.entity.Article;
import com.stocks.stock_news.entity.Entity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NewsGroupingService {
    public Map<String, List<Article>> groupBySymbol(
            List<Article> articles,
            List<String> portfolioSymbols
    ) {
        Map<String, List<Article>> grouped = new HashMap<>();

        for(String symbol: portfolioSymbols) {
            grouped.put(symbol, new ArrayList<>());
        }

        for(Article article: articles) {
            for(Entity entity: article.getEntities()) {
                if(grouped.containsKey(entity.getSymbol())) {
                    grouped.get(entity.getSymbol()).add(article);
                }
            }
        }

        return grouped;
    }
}
