package com.example.gateway.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;

import org.apache.camel.Exchange;
import org.apache.camel.Message;

public class CurrentYearDateRangeEnricher {

    public void enrich(Exchange exchange) {
        Message message = exchange.getMessage();
        String from = message.getHeader("from", String.class);
        String to = message.getHeader("to", String.class);
        ZoneId zone = ZoneId.of("UTC");
        if (from == null || from.isBlank()) {
            LocalDate firstDay = LocalDate.now(zone).with(TemporalAdjusters.firstDayOfYear());
            ZonedDateTime startOfYear = firstDay.atStartOfDay(zone);
            message.setHeader("from", startOfYear.toInstant().toString());
        }
        if (to == null || to.isBlank()) {
            Instant now = Instant.now();
            message.setHeader("to", now.toString());
        }
    }
}


