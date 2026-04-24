package com.eventdriven.payment.service;

import com.eventdriven.common.dto.OrderCreatedEvent;
import com.eventdriven.common.enums.PaymentStatus;
import com.eventdriven.payment.dto.PaymentRequest;
import com.eventdriven.payment.entity.PaymentTransaction;
import com.eventdriven.payment.repository.PaymentTransactionRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class PaymentProcessor {

    private static final Logger logger = LoggerFactory.getLogger(PaymentProcessor.class);

    @Autowired
    private PaymentTransactionRepository repository;

    @Autowired
    private IdempotencyService idempotencyService;

    /**
     * Simulates calling an external payment gateway.
     * Returns SUCCESS if amount is even, FAILURE if odd (for demo purposes).
     * Throws RuntimeException if amount is a multiple of 100 (to simulate gateway timeout).
     */
    private PaymentStatus callExternalGateway(OrderCreatedEvent.OrderData data) {
        double amount = data.getAmount().doubleValue();
        // Simulate failure for odd amounts
        if (amount % 2 == 1) {
            return PaymentStatus.FAILED;
        }
        // Simulate gateway timeout for amounts that are multiples of 100
        if (amount % 100 == 0) {
            throw new RuntimeException("External payment gateway timeout");
        }
        return PaymentStatus.SUCCESS;
    }

    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "fallbackProcess")
    @Transactional
    public PaymentTransaction processPayment(OrderCreatedEvent.OrderData data) {
        String transactionId = data.getTransactionId();

        // Idempotency check
        PaymentTransaction existing = repository.findByTransactionId(transactionId).orElse(null);
        if (existing != null) {
            logger.info("Duplicate transactionId={}, skipping payment", transactionId);
            return existing;
        }

        // Call external gateway (simulated)
        PaymentStatus status;
        String failureReason = null;
        String paymentReference = null;

        try {
            status = callExternalGateway(data);
            if (status == PaymentStatus.SUCCESS) {
                paymentReference = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                logger.info("Payment SUCCESS for orderId={}, transactionId={}", data.getOrderId(), transactionId);
            } else {
                failureReason = "Insufficient funds / payment declined";
                logger.warn("Payment FAILED for orderId={}, transactionId={}, reason={}", data.getOrderId(), transactionId, failureReason);
            }
        } catch (Exception e) {
            logger.error("Exception during payment processing for transactionId={}", transactionId, e);
            throw e; // will cause retry
        }

        // Save transaction record
        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionId(transactionId);
        tx.setOrderId(data.getOrderId());
        tx.setStatus(status);
        tx.setFailureReason(failureReason);
        tx.setPaymentReference(paymentReference);
        return repository.save(tx);
    }

    // Fallback for circuit breaker
    public PaymentTransaction fallbackProcess(OrderCreatedEvent.OrderData data, Throwable t) {
        logger.error("Circuit breaker fallback for transactionId={}, error={}", data.getTransactionId(), t.getMessage());
        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionId(data.getTransactionId());
        tx.setOrderId(data.getOrderId());
        tx.setStatus(PaymentStatus.FAILED);
        tx.setFailureReason("Circuit breaker open: " + t.getMessage());
        return tx;
    }
}