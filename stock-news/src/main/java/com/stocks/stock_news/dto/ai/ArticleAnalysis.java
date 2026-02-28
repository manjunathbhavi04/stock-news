package com.stocks.stock_news.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleAnalysis {
    private String title;
    private String summary;
    private String sentiment_interpretation;
    private List<String> risk_flags;
}
