package com.stocks.stock_news.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiStockReport{
    private String company;
    private String industry;

    @JsonProperty("article_analysis")
    private List<ArticleAnalysis> articleAnalysis;

    @JsonProperty("overall_sentiment_assessment")
    private String overallSentimentAssessment;

    @JsonProperty("key_positive_signals")
    private List<String> keyPositiveSignals;

    @JsonProperty("key_risks")
    private List<String> keyRisks;

    @JsonProperty("investment_outlook")
    private String investmentOutlook;

    @JsonProperty("confidence_level")
    private String confidenceLevel;
}
