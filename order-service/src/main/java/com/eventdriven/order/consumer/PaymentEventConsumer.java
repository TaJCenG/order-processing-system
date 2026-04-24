package com.eventdriven.order.consumer;

import com.eventdriven.common.dto.PaymentProcessedEvent;
import com.eventdriven.common.enums.OrderStatus;
import com.eventdriven.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentEventConsumer.class);

    @Autowired
    private OrderService orderService;

    @KafkaListener(topics = "payment-events", groupId = "order-status-updater")
    public void consumePaymentEvent(PaymentProcessedEvent event) {
        logger.info("Received PaymentProcessedEvent for orderId: {}, status: {}",
                event.getData().getOrderId(), event.getData().getPaymentStatus());

        String orderId = event.getData().getOrderId();
        OrderStatus newStatus = switch (event.getData().getPaymentStatus()) {
            case SUCCESS -> OrderStatus.SUCCESS;
            case FAILED -> OrderStatus.FAILED;
        };
        orderService.updateOrderStatus(orderId, newStatus);
    }
}