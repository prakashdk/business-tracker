package com.hobbysaas.scp.scp_subscription.repositories;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.hobbysaas.scp.scp_subscription.entities.Subscription;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    /**
     * Find subscription by tenant
     */
    Optional<Subscription> findByTenantId(UUID tenantId);

    /**
     * Find all subscriptions for a tenant
     */
    Page<Subscription> findByTenantIdOrderByStartDateDesc(UUID tenantId, Pageable pageable);

    /**
     * Find subscriptions by plan
     */
    Page<Subscription> findByPlanId(UUID planId, Pageable pageable);

    /**
     * Find subscriptions by status
     */
    Page<Subscription> findByStatus(Subscription.Status status, Pageable pageable);

    /**
     * Find active subscriptions for a tenant
     */
    Optional<Subscription> findByTenantIdAndStatus(UUID tenantId, Subscription.Status status);

    /**
     * Find subscriptions by billing cycle
     */
    Page<Subscription> findByBillingCycle(Subscription.BillingCycle billingCycle, Pageable pageable);

    /**
     * Find subscriptions by tenant and status
     */
    Page<Subscription> findByTenantIdAndStatusOrderByStartDateDesc(UUID tenantId, Subscription.Status status, Pageable pageable);

    /**
     * Find subscriptions by tenant and plan
     */
    Optional<Subscription> findByTenantIdAndPlanId(UUID tenantId, UUID planId);

    /**
     * Find subscriptions ending after a date
     */
    Page<Subscription> findByEndDateAfter(LocalDateTime endDate, Pageable pageable);

    /**
     * Find subscriptions ending before a date
     */
    Page<Subscription> findByEndDateBefore(LocalDateTime endDate, Pageable pageable);

    /**
     * Find subscriptions started after a date
     */
    Page<Subscription> findByStartDateAfter(LocalDateTime startDate, Pageable pageable);

    /**
     * Find past due subscriptions
     */
    @Query("SELECT s FROM Subscription s WHERE s.status = 'PAST_DUE' ORDER BY s.startDate DESC")
    Page<Subscription> findPastDueSubscriptions(Pageable pageable);

    /**
     * Find active subscriptions
     */
    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' ORDER BY s.startDate DESC")
    Page<Subscription> findActiveSubscriptions(Pageable pageable);

    /**
     * Find trial subscriptions
     */
    @Query("SELECT s FROM Subscription s WHERE s.status = 'TRIAL' ORDER BY s.startDate DESC")
    Page<Subscription> findTrialSubscriptions(Pageable pageable);

    /**
     * Count subscriptions by status
     */
    long countByStatus(Subscription.Status status);

    /**
     * Count subscriptions for a tenant
     */
    long countByTenantId(UUID tenantId);

    /**
     * Count subscriptions for a plan
     */
    long countByPlanId(UUID planId);

    /**
     * Check if tenant has active subscription
     */
    boolean existsByTenantIdAndStatus(UUID tenantId, Subscription.Status status);

    /**
     * Check if tenant has subscription for plan
     */
    boolean existsByTenantIdAndPlanId(UUID tenantId, UUID planId);
}
