package com.hobbysaas.scp.payment;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.hobbysaas.scp.payment.entities.Payment.PaymentProvider;
import com.hobbysaas.scp.payment.services.IPaymentService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class PaymentServiceFactory {
    private final Map<PaymentProvider, IPaymentService> services;

    public PaymentServiceFactory(List<IPaymentService> serviceList) {
        services = serviceList.stream()
                .collect(Collectors.toMap(
                    s -> s.getProvider(),
                    s -> s
                ));
        log.info("PaymentServiceFactory initialized with {} payment providers", services.size());
    }

    public IPaymentService getService(PaymentProvider provider) {
        IPaymentService service = services.get(provider);
        if (service == null) {
            log.error("Payment service not found for provider: {}", provider);
            throw new IllegalArgumentException("Payment service not configured for provider: " + provider);
        }
        log.debug("Returning payment service for provider: {}", provider);
        return service;
    }

    public boolean isProviderSupported(PaymentProvider provider) {
        return services.containsKey(provider);
    }
}
