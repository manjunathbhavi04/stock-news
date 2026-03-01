package com.stocks.stock_news.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
public class Article {
    private String uuid;
    private String title;
    private String description;
    private String snippet;
    private String url;

    @JsonProperty("published_at")
    private String publishedAt;

    private List<Entity> entities;

}
