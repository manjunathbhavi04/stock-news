package com.stocks.stock_news.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleInput {
    private String title;
    private String snippet;
    private String publishedAt;
    private Double sentimentScore;
}
