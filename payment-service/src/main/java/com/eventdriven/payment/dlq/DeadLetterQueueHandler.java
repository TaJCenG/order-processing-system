package com.eventdriven.payment.dlq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class DeadLetterQueueHandler {

    private static final Logger logger = LoggerFactory.getLogger(DeadLetterQueueHandler.class);

    @DltHandler
    public void handleDlt(@Payload String message,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        logger.error("DLQ message received from topic: {}, offset: {}, message: {}", topic, offset, message);
        // Here you could send an alert, store in DB, or forward to admin UI
    }
}