package com.eventdriven.payment.producer;

import com.eventdriven.common.dto.PaymentProcessedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentEventProducer.class);

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topic.payment-events:payment-events}")
    private String paymentEventsTopic;

    public void sendPaymentProcessedEvent(PaymentProcessedEvent event) {
        String key = event.getData().getOrderId();
        kafkaTemplate.send(paymentEventsTopic, key, event);
        logger.info("PaymentProcessedEvent sent: orderId={}, status={}", key, event.getData().getPaymentStatus());
    }
}