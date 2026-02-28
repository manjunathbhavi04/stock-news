package com.stocks.stock_news.entity;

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
public class Article {
    private String uuid;
    private String title;
    private String description;
    private String snippet;
    private String url;

    @JsonProperty("published_at")
    private String published_at;
    private List<Entity> entities;
}
