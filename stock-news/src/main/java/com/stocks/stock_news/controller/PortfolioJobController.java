package com.stocks.stock_news.controller;

import com.stocks.stock_news.scheduler.ProcessDailyPortfolio;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/portfolio")
public class PortfolioJobController {

    private final ProcessDailyPortfolio processDailyPortfolio;

    @PostMapping("/run-once")
    public String runOnce() {
        processDailyPortfolio.runPortfolioProcess();
        return "Portfolio report trigger completed. Check logs and email inbox.";
    }
}
