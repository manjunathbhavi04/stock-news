package com.stocks.stock_news.controller;

import com.stocks.stock_news.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/test")
public class TestController {

    private final EmailService emailService;

    @Value("${portfolio.report.recipient:${spring.mail.username}}")
    private String recipient;

    @GetMapping("/test-mail")
    public String testMail() {

        emailService.sendSimpleEmail(
                recipient,
                "Stock News Test Email",
                "If you are reading this, email integration works."
        );

        return "Mail Sent Successfully";
    }

    @GetMapping("/test-attachment")
    public String testAttachment() throws Exception {

        File file = new File("test-report.txt");

        emailService.sendEmailWithAttachment(
                recipient,
                "Stock News Attachment Test",
                "This email contains an attachment.",
                file
        );

        return "Attachment Mail Sent";
    }
}
