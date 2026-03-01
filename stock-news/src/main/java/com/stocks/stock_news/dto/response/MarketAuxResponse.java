package com.stocks.stock_news.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.stocks.stock_news.entity.Article;
import com.stocks.stock_news.entity.Meta;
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
public class MarketAuxResponse {
    private List<String> warnings;
    private Meta meta;
    private List<Article> data;
}
