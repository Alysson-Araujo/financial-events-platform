package com.alysson.financial.eventingestor.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthCheckController {
    public static final Logger LOGGER = LoggerFactory.getLogger(HealthCheckController.class);
    @GetMapping("/health-check")
    public Map<String, String> healthCheck() {
        LOGGER.info("Health check endpoint called");
        return Map.of(
                "status", "UP",
                "service", "event-ingestor"
        );
    }
}
