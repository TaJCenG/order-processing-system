package com.eventdriven.common.utils;

import org.slf4j.MDC;
import java.util.UUID;

public class CorrelationIdInterceptor {
    private static final String CORRELATION_ID = "correlationId";

    public static String generateAndSetCorrelationId() {
        String correlationId = UUID.randomUUID().toString();
        MDC.put(CORRELATION_ID, correlationId);
        return correlationId;
    }

    public static void setCorrelationId(String correlationId) {
        MDC.put(CORRELATION_ID, correlationId);
    }

    public static String getCorrelationId() {
        return MDC.get(CORRELATION_ID);
    }

    public static void clear() {
        MDC.clear();
    }
}