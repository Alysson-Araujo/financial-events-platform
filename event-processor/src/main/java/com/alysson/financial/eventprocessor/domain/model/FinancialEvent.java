package com.alysson.financial.eventprocessor.domain.model;

import com.alysson.financial.eventprocessor.domain.valueobject.EventStatus;

import java.util.UUID;



import java.time.OffsetDateTime;

public class FinancialEvent {

    private final UUID id;
    private final String type;
    private final String payload;
    private final EventStatus status;
    private final OffsetDateTime createdAt;

    public FinancialEvent(
            UUID id,
            String type,
            String payload,
            EventStatus status,
            OffsetDateTime createdAt
    ) {
        this.id = id;
        this.type = type;
        this.payload = payload;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public EventStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
    }