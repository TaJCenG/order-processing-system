package com.eventdriven.common.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class OrderCreatedEvent {
    private String eventId;
    private String eventType = "ORDER_CREATED";
    private Instant timestamp;
    private String correlationId;
    private OrderData data;

    public OrderCreatedEvent() {}

    public OrderCreatedEvent(String correlationId, OrderData data) {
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
    public OrderData getData() { return data; }
    public void setData(OrderData data) { this.data = data; }

    public static class OrderData {
        private String orderId;
        private String transactionId;  // for idempotency
        private String customerId;
        private BigDecimal amount;
        private String currency;
        private String items; // simplified as JSON string

        // Getters and setters
        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getCustomerId() { return customerId; }
        public void setCustomerId(String customerId) { this.customerId = customerId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getItems() { return items; }
        public void setItems(String items) { this.items = items; }
    }
}