package com.stocks.stock_news.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entity {
    private String symbol;
    private String name;
    private String type;
    private String industry;
    private Double match_score;
    private Double sentiment_score;
}
