package com.stocks.stock_news.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(LastRunTimeException.class)
    public ResponseEntity<String> handleLastRunTimeException(LastRunTimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error handling last run time: " + ex.getMessage());
    }

    @ExceptionHandler(NewsFetchException.class)
    public ResponseEntity<String> handleNewsFetchException(NewsFetchException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Error fetching news: " + ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Unexpected error occurred");
    }
}
