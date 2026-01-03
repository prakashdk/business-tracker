package com.hobbysaas.scp.payment.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hobbysaas.scp.payment.entities.Payment;
import com.hobbysaas.scp.payment.entities.Payment.ReferenceType;
import com.hobbysaas.scp.payment.entities.Payment.Status;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    // Find by status
    List<Payment> findByStatus(Status status);

    Page<Payment> findByStatus(Status status, Pageable pageable);

    // Find by reference ID
    List<Payment> findByReferenceId(UUID referenceId);

    Page<Payment> findByReferenceId(UUID referenceId, Pageable pageable);

    // Find by reference type and ID
    List<Payment> findByReferenceTypeAndReferenceId(ReferenceType referenceType, UUID referenceId);

    Page<Payment> findByReferenceTypeAndReferenceId(ReferenceType referenceType, UUID referenceId, Pageable pageable);

    // Find by reference type
    List<Payment> findByReferenceType(ReferenceType referenceType);

    Page<Payment> findByReferenceType(ReferenceType referenceType, Pageable pageable);

    // Find by gateway transaction ID
    Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

    // Find by date range
    List<Payment> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    Page<Payment> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Find by status and date range
    List<Payment> findByStatusAndTransactionDateBetween(Status status, LocalDateTime startDate, LocalDateTime endDate);

    Page<Payment> findByStatusAndTransactionDateBetween(Status status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Count by status
    long countByStatus(Status status);

    // Count by reference type
    long countByReferenceType(ReferenceType referenceType);

    // Count by status and reference type
    long countByStatusAndReferenceType(Status status, ReferenceType referenceType);

    // Exists by gateway transaction ID
    boolean existsByGatewayTransactionId(String gatewayTransactionId);

    // Find successful payments
    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.SUCCESS")
    List<Payment> findSuccessfulPayments();

    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.SUCCESS")
    Page<Payment> findSuccessfulPayments(Pageable pageable);

    // Find pending payments
    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.PENDING")
    List<Payment> findPendingPayments();

    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.PENDING")
    Page<Payment> findPendingPayments(Pageable pageable);

    // Find failed payments
    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.FAILED")
    List<Payment> findFailedPayments();

    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.FAILED")
    Page<Payment> findFailedPayments(Pageable pageable);

    // Find refunded payments
    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.REFUNDED")
    List<Payment> findRefundedPayments();

    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.REFUNDED")
    Page<Payment> findRefundedPayments(Pageable pageable);

    // Aggregate queries
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = :status")
    java.math.BigDecimal sumAmountByStatus(@Param("status") Status status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = :status AND p.transactionDate BETWEEN :startDate AND :endDate")
    java.math.BigDecimal sumAmountByStatusAndDateRange(@Param("status") Status status, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Find payments by payment method
    List<Payment> findByPaymentMethod(String paymentMethod);

    Page<Payment> findByPaymentMethod(String paymentMethod, Pageable pageable);

    // Count by payment method
    long countByPaymentMethod(String paymentMethod);

    // Complex queries
    @Query("SELECT p FROM Payment p WHERE p.referenceType = :referenceType AND p.referenceId = :referenceId AND p.status = :status ORDER BY p.transactionDate DESC")
    List<Payment> findLatestPaymentsByReferenceAndStatus(@Param("referenceType") ReferenceType referenceType, @Param("referenceId") UUID referenceId, @Param("status") Status status);

    // Payments without gateway transaction ID (failed to sync)
    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.SUCCESS AND p.gatewayTransactionId IS NULL")
    List<Payment> findSuccessfulPaymentsWithoutGatewayId();

    // Oldest pending payments (for reconciliation)
    @Query("SELECT p FROM Payment p WHERE p.status = com.hobbysaas.scp.payment.entities.Payment$Status.PENDING ORDER BY p.transactionDate ASC")
    List<Payment> findOldestPendingPayments(Pageable pageable);
}
