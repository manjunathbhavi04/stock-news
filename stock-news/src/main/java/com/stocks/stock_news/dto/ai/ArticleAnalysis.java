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
public class ArticleAnalysis {
    private String title;
    private String summary;

    @JsonProperty("sentiment_interpretation")
    private String sentimentInterpretation;

    @JsonProperty("risk_flags")
    private List<String> riskFlags;
}
