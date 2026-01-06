package com.alysson.financial.eventingestor.controller.dto;

public record CreateEventResponse(
        String eventId,
        String status
) {
}