package com.eventdriven.payment.consumer;

import com.eventdriven.common.dto.OrderCreatedEvent;
import com.eventdriven.common.dto.PaymentProcessedEvent;
import com.eventdriven.common.enums.PaymentStatus;
import com.eventdriven.payment.entity.PaymentTransaction;
import com.eventdriven.payment.producer.PaymentEventProducer;
import com.eventdriven.payment.service.PaymentProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);

    @Autowired
    private PaymentProcessor paymentProcessor;

    @Autowired
    private PaymentEventProducer paymentEventProducer;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 1000, multiplier = 2),
            autoCreateTopics = "true",
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            dltTopicSuffix = "-dlq"
    )
    @KafkaListener(topics = "order-events", groupId = "payment-processor", concurrency = "1")
    public void consumeOrderEvent(OrderCreatedEvent event,
                                  @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                  @Header(KafkaHeaders.OFFSET) long offset) {
        logger.info("Received OrderCreatedEvent: orderId={}, transactionId={}, partition={}, offset={}",
                event.getData().getOrderId(), event.getData().getTransactionId(), partition, offset);

        // Process payment (idempotent)
        PaymentTransaction transaction = paymentProcessor.processPayment(event.getData());

        // Publish PaymentProcessedEvent
        PaymentProcessedEvent.PaymentData paymentData = new PaymentProcessedEvent.PaymentData();
        paymentData.setOrderId(transaction.getOrderId());
        paymentData.setTransactionId(transaction.getTransactionId());
        paymentData.setPaymentStatus(transaction.getStatus());
        paymentData.setFailureReason(transaction.getFailureReason());
        paymentData.setPaymentReference(transaction.getPaymentReference());

        PaymentProcessedEvent paymentEvent = new PaymentProcessedEvent(event.getCorrelationId(), paymentData);
        paymentEventProducer.sendPaymentProcessedEvent(paymentEvent);

        logger.info("Payment processed and event published for orderId={}, status={}",
                transaction.getOrderId(), transaction.getStatus());
    }
}