package com.hobbysaas.scp.payment.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hobbysaas.scp.payment.entities.Payment;
import com.hobbysaas.scp.payment.entities.Payment.PaymentProvider;
import com.hobbysaas.scp.payment.entities.Payment.ReferenceType;
import com.hobbysaas.scp.payment.repositories.PaymentRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class PhonePePaymentService implements IPaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Payment createPayment(
            BigDecimal amount,
            String currency,
            PaymentProvider provider,
            ReferenceType referenceType,
            UUID referenceId,
            Map<String, Object> metadata
    ) {
        log.info("Creating PhonePe payment: amount={}, currency={}, referenceType={}, referenceId={}",
                amount, currency, referenceType, referenceId);

        // Create payment entity
        Payment payment = buildPayment(amount, currency, provider, referenceType, referenceId, metadata);

        // Persist to database
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created successfully with id={}", savedPayment.getId());

        // TODO: Call PhonePe API to create payment order
        // TODO: Save gatewayTransactionId if returned from PhonePe
        return savedPayment;
    }

    @Override
    @Transactional(readOnly = true)
    public Payment.Status getPaymentStatus(UUID paymentId) {
        log.debug("Fetching payment status for paymentId={}", paymentId);

        Payment payment = findPaymentOrThrow(paymentId);

        // TODO: Optionally call PhonePe API to get latest status from gateway
        log.debug("Payment status fetched: status={}", payment.getStatus());
        return payment.getStatus();
    }

    @Override
    public Payment confirmPayment(UUID paymentId, Map<String, Object> callbackData) {
        log.info("Confirming PhonePe payment with callbackData: paymentId={}", paymentId);

        Payment payment = findPaymentOrThrow(paymentId);

        // Extract and update status from callback
        String statusFromCallback = (String) callbackData.get("status");
        Payment.Status newStatus = Payment.Status.valueOf(statusFromCallback);

        payment.setStatus(newStatus);

        // Save gateway transaction ID if provided
        String gatewayTxnId = (String) callbackData.get("gatewayTransactionId");
        if (gatewayTxnId != null && !gatewayTxnId.isEmpty()) {
            payment.setGatewayTransactionId(gatewayTxnId);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Payment confirmed with status={}, gatewayTransactionId={}", newStatus, gatewayTxnId);

        return updatedPayment;
    }

    @Override
    public PaymentProvider getProvider() {
        return PaymentProvider.PHONEPE;
    }

    // Helper methods
    private Payment buildPayment(
            BigDecimal amount,
            String currency,
            PaymentProvider provider,
            ReferenceType referenceType,
            UUID referenceId,
            Map<String, Object> metadata
    ) {
        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setReferenceType(referenceType);
        payment.setReferenceId(referenceId);
        payment.setPaymentMethod(provider.toString());
        payment.setStatus(Payment.Status.PENDING);
        payment.setTransactionDate(LocalDateTime.now());
        payment.setMetadata(serializeMetadata(metadata));

        return payment;
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            log.error("Failed to serialize metadata", e);
            throw new RuntimeException("Failed to serialize metadata", e);
        }
    }

    private Payment findPaymentOrThrow(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> {
                    log.error("Payment not found with id={}", paymentId);
                    return new RuntimeException("Payment not found with id: " + paymentId);
                });
    }
}
