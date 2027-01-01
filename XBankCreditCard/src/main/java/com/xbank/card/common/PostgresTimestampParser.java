package com.xbank.card.common;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public class PostgresTimestampParser {
    private static final DateTimeFormatter PG_TIMESTAMPTZ_FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 6, true)
            .appendPattern("[XXX][XX][X]")
            .toFormatter();

    public static OffsetDateTime parse(String pgTimestamp) {
        return OffsetDateTime.parse(pgTimestamp, PG_TIMESTAMPTZ_FORMATTER);
    }
}
