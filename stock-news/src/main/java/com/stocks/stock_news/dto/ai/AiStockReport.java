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
public class AiStockReport{
    private String company;
    private String industry;

    private List<ArticleAnalysis> article_analysis;

    private String overall_sentiment_assessment;

    private List<String> key_positive_signals;

    private List<String> key_risks;

    private String investment_outlook;

    private String confidence_level;
}
