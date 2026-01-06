package com.alysson.financial.eventingestor.domain.model;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class FinancialEvent {

    private final String id;
    private final String type;
    private final String payload;
    private final Instant createdAt;

    public FinancialEvent(String type, String payload) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.payload = payload;
        this.createdAt = Instant.now();
    }
}