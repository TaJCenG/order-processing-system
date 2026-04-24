package com.eventdriven.common.dto;

import com.eventdriven.common.enums.PaymentStatus;
import java.time.Instant;
import java.util.UUID;

public class PaymentProcessedEvent {
    private String eventId;
    private String eventType = "PAYMENT_PROCESSED";
    private Instant timestamp;
    private String correlationId;
    private PaymentData data;

    public PaymentProcessedEvent() {}

    public PaymentProcessedEvent(String correlationId, PaymentData data) {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = Instant.now();
        this.correlationId = correlationId;
        this.data = data;
    }

    // Getters and setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventType() { return eventType; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public PaymentData getData() { return data; }
    public void setData(PaymentData data) { this.data = data; }

    public static class PaymentData {
        private String orderId;
        private String transactionId;
        private PaymentStatus paymentStatus;
        private String failureReason;
        private String paymentReference;

        // Getters and setters
        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public PaymentStatus getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
        public String getFailureReason() { return failureReason; }
        public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
        public String getPaymentReference() { return paymentReference; }
        public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    }
}