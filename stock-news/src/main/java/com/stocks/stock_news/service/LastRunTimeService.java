package com.stocks.stock_news.service;

import com.stocks.stock_news.exception.LastRunTimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Service
@RequiredArgsConstructor
public class LastRunTimeService {

    private static final String FILE_PATH = "last_run_time.txt";

    public  String getLastRunTime() {
        try {
            Path path = Paths.get(FILE_PATH);

            if (!Files.exists(path)) {
                return defaultLastRunTime();
            }

            String value = Files.readString(path).trim();
            OffsetDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return value;

        } catch(DateTimeParseException e) {
            return defaultLastRunTime();

        } catch(IOException e) {
            throw new LastRunTimeException("Failed to read last run time file", e);
        }
    }

    public void updateLastRunTime() {
        try {
            String now = OffsetDateTime.now(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            Files.writeString(
                    Paths.get(FILE_PATH),
                    now,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch(IOException e) {
            throw new LastRunTimeException("Failed to update last run time file", e);
        }
    }

    private String defaultLastRunTime() {
        return OffsetDateTime.now(ZoneOffset.UTC)
                .minusDays(1)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
}
