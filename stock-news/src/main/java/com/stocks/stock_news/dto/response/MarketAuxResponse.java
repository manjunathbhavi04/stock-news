package com.stocks.stock_news.dto.response;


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
public class MarketAuxResponse {
    private List<String> warnings;
    private Meta meta;
    private List<Article> data;
}
