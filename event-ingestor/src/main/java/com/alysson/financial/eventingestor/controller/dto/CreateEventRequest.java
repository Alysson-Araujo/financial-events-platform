package com.alysson.financial.eventingestor.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEventRequest (

    @NotBlank(message = "eventType is mandatory")
    String eventType,

    @NotNull(message = "payload is mandatory")
    @Size(min = 1, message = "payload must not be empty")
    String payload
    ){
}
