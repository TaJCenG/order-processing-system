package com.eventdriven.notification.service;

import com.eventdriven.common.dto.PaymentProcessedEvent;
import com.eventdriven.notification.entity.NotificationLog;
import com.eventdriven.notification.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationLogRepository repository;

    @Transactional
    public void sendNotification(PaymentProcessedEvent event) {
        PaymentProcessedEvent.PaymentData data = event.getData();

        // Simulate sending email/SMS
        String message = String.format(
                "Notification for Order %s: Payment %s. Reference: %s. Reason: %s",
                data.getOrderId(),
                data.getPaymentStatus(),
                data.getPaymentReference() != null ? data.getPaymentReference() : "N/A",
                data.getFailureReason() != null ? data.getFailureReason() : "N/A"
        );
        logger.info("SENDING NOTIFICATION: {}", message);
        // In a real system, call email/SMS gateway here

        // Store log in database
        NotificationLog log = new NotificationLog();
        log.setOrderId(data.getOrderId());
        log.setTransactionId(data.getTransactionId());
        log.setPaymentStatus(data.getPaymentStatus().toString());
        log.setMessage(message);
        repository.save(log);

        logger.info("Notification log saved for orderId={}", data.getOrderId());
    }
}