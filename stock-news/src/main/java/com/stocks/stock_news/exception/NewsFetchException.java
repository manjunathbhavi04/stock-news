package com.stocks.stock_news.exception;

public class NewsFetchException extends RuntimeException {
    public NewsFetchException(String message) {
        super(message);
    }

    public NewsFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
