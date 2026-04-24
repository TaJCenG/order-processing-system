package com.eventdriven.order.service;

import com.eventdriven.common.dto.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topic.order-events:order-events}")
    private String orderEventsTopic;

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {
        String key = event.getData().getOrderId();
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(orderEventsTopic, key, event);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("OrderCreatedEvent sent successfully: orderId={}, offset={}",
                        key, result.getRecordMetadata().offset());
            } else {
                logger.error("Failed to send OrderCreatedEvent for orderId={}", key, ex);
                // Circuit breaker / retry would be handled at a higher level
            }
        });
    }
}