package com.alysson.financial.eventingestor.application.usecase;

import com.alysson.financial.eventingestor.domain.model.FinancialEvent;
import org.springframework.stereotype.Component;

@Component
public class ReceiveEventUseCase {

    public FinancialEvent execute(String eventType, String payload) {
        return new FinancialEvent(eventType, payload);
    }
}