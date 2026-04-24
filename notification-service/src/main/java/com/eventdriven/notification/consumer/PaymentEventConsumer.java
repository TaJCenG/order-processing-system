package com.eventdriven.notification.consumer;

import com.eventdriven.common.dto.PaymentProcessedEvent;
import com.eventdriven.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentEventConsumer.class);

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(topics = "payment-events", groupId = "notification-group")
    public void consumePaymentEvent(PaymentProcessedEvent event,
                                    @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                    @Header(KafkaHeaders.OFFSET) long offset) {
        logger.info("Received PaymentProcessedEvent: orderId={}, status={}, partition={}, offset={}",
                event.getData().getOrderId(),
                event.getData().getPaymentStatus(),
                partition,
                offset);

        notificationService.sendNotification(event);
    }
}