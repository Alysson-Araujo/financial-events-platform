package com.alysson.financial.eventingestor.controller;


import com.alysson.financial.eventingestor.application.usecase.ReceiveEventUseCase;
import com.alysson.financial.eventingestor.controller.dto.CreateEventRequest;
import com.alysson.financial.eventingestor.controller.dto.CreateEventResponse;
import com.alysson.financial.eventingestor.domain.model.FinancialEvent;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/events")
public class EventController {

    private final ReceiveEventUseCase receiveEventUseCase;

    public EventController(ReceiveEventUseCase receiveEventUseCase) {
        this.receiveEventUseCase = receiveEventUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateEventResponse createEvent(
            @Valid @RequestBody CreateEventRequest request
    ) {
        FinancialEvent event = receiveEventUseCase.execute(request.eventType(), request.payload());

        return new CreateEventResponse(event.getId(), "RECEIVED");
    }
}