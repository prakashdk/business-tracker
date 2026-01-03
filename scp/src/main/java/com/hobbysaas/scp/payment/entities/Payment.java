package com.hobbysaas.scp.payment.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments", indexes = {
    @Index(columnList = "reference_id", name = "idx_payments_reference_id"),
    @Index(columnList = "status", name = "idx_payments_status"),
    @Index(columnList = "transaction_date", name = "idx_payments_transaction_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private UUID id;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type")
    private ReferenceType referenceType;

    @Column(nullable = false, name = "reference_id", columnDefinition = "CHAR(36)")
    private UUID referenceId;

    @Column(nullable = false, name = "transaction_date")
    private LocalDateTime transactionDate;

    @Column(name = "gateway_transaction_id", length = 255)
    private String gatewayTransactionId;

    @Column(columnDefinition = "JSON")
    private String metadata;

    public enum Status {
        PENDING,
        SUCCESS,
        FAILED,
        REFUNDED
    }

    public enum ReferenceType {
        SUBSCRIPTION,
        INVOICE,
        ORDER
    }

    public enum PaymentProvider {
        PHONEPE,
        RAZORPAY,
        STRIPE,
        PAYPAL
        // Add more as needed
    }
}
