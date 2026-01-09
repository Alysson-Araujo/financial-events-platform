package com.alysson.financial.common.correlation;


import org.slf4j.MDC;

import java.util.Optional;
import java.util.UUID;

public final class CorrelationIdHolder {

    private CorrelationIdHolder() {
    }

    public static void setCorrelationId(String correlationId) {
        MDC.put(CorrelationConstants.CORRELATION_ID_LOG_KEY, correlationId);
    }

    public static Optional<String> getCorrelationId() {
        return Optional. ofNullable(MDC. get(CorrelationConstants. CORRELATION_ID_LOG_KEY));
    }

    public static String getOrGenerate() {
        return getCorrelationId().orElseGet(CorrelationIdHolder::generate);
    }

    public static String generate() {
        return UUID.randomUUID().toString();
    }

    public static void clear() {
        MDC.remove(CorrelationConstants. CORRELATION_ID_LOG_KEY);
    }
}