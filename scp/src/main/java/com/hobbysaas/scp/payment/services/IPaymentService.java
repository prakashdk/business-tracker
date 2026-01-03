package com.hobbysaas.scp.payment.services;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import com.hobbysaas.scp.payment.entities.Payment;
import com.hobbysaas.scp.payment.entities.Payment.PaymentProvider;
import com.hobbysaas.scp.payment.entities.Payment.ReferenceType;

public interface IPaymentService {
    Payment createPayment(
        BigDecimal amount,
        String currency,
        PaymentProvider provider,
        ReferenceType referenceType,
        UUID referenceId,
        Map<String, Object> metadata
    );

    Payment.Status getPaymentStatus(UUID paymentId);

    Payment confirmPayment(UUID paymentId, Map<String, Object> callbackData);

    PaymentProvider getProvider();
}
