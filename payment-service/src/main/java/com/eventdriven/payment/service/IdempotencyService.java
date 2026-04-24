package com.eventdriven.payment.service;

import com.eventdriven.payment.entity.PaymentTransaction;
import com.eventdriven.payment.repository.PaymentTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class IdempotencyService {

    @Autowired
    private PaymentTransactionRepository repository;

    public boolean isAlreadyProcessed(String transactionId) {
        return repository.findByTransactionId(transactionId).isPresent();
    }

    public Optional<PaymentTransaction> getExistingTransaction(String transactionId) {
        return repository.findByTransactionId(transactionId);
    }
}