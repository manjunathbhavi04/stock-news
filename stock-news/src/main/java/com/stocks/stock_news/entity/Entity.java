package com.stocks.stock_news.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Entity {
    private String symbol;
    private String name;
    private String type;
    private String industry;

    @JsonProperty("match_score")
    private Double matchScore;

    @JsonProperty("sentiment_score")
    private Double sentimentScore;
}
