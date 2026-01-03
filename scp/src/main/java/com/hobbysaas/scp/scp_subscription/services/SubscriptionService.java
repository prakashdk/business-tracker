package com.hobbysaas.scp.scp_subscription.services;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.scp_subscription.entities.Subscription;
import com.hobbysaas.scp.scp_subscription.repositories.SubscriptionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    /**
     * Create a new subscription
     */
    public Subscription createSubscription(UUID tenantId, UUID planId, Subscription.BillingCycle billingCycle, 
                                          Subscription.Status status, LocalDateTime startDate, LocalDateTime endDate) {
        validateSubscriptionInput(tenantId, planId, billingCycle, status, startDate);

        if (subscriptionRepository.existsByTenantIdAndPlanId(tenantId, planId)) {
            throw new IllegalArgumentException("Subscription already exists for this tenant and plan");
        }

        Subscription subscription = Subscription.builder()
                .tenantId(tenantId)
                .planId(planId)
                .billingCycle(billingCycle)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);
        log.info("Subscription created: {} for tenant {} on plan {}", saved.getId(), tenantId, planId);
        return saved;
    }

    /**
     * Get subscription by ID
     */
    @Transactional(readOnly = true)
    public Subscription getSubscriptionById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Subscription ID cannot be null");
        }
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + id));
    }

    /**
     * Get subscription for a tenant
     */
    @Transactional(readOnly = true)
    public Subscription getTenantSubscription(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        return subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found for tenant: " + tenantId));
    }

    /**
     * Get all subscriptions for a tenant
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getTenantSubscriptions(UUID tenantId, Pageable pageable) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        return subscriptionRepository.findByTenantIdOrderByStartDateDesc(tenantId, pageable);
    }

    /**
     * Get active subscription for a tenant
     */
    @Transactional(readOnly = true)
    public Subscription getActiveTenantSubscription(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        return subscriptionRepository.findByTenantIdAndStatus(tenantId, Subscription.Status.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("No active subscription for tenant: " + tenantId));
    }

    /**
     * Get subscriptions by plan
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getSubscriptionsByPlan(UUID planId, Pageable pageable) {
        if (planId == null) {
            throw new IllegalArgumentException("Plan ID cannot be null");
        }
        return subscriptionRepository.findByPlanId(planId, pageable);
    }

    /**
     * Get subscriptions by status
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getSubscriptionsByStatus(Subscription.Status status, Pageable pageable) {
        validateStatus(status);
        return subscriptionRepository.findByStatus(status, pageable);
    }

    /**
     * Get subscriptions by tenant and status
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getTenantSubscriptionsByStatus(UUID tenantId, Subscription.Status status, Pageable pageable) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        validateStatus(status);
        return subscriptionRepository.findByTenantIdAndStatusOrderByStartDateDesc(tenantId, status, pageable);
    }

    /**
     * Get subscriptions by billing cycle
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getSubscriptionsByBillingCycle(Subscription.BillingCycle billingCycle, Pageable pageable) {
        validateBillingCycle(billingCycle);
        return subscriptionRepository.findByBillingCycle(billingCycle, pageable);
    }

    /**
     * Get active subscriptions
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getActiveSubscriptions(Pageable pageable) {
        return subscriptionRepository.findActiveSubscriptions(pageable);
    }

    /**
     * Get trial subscriptions
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getTrialSubscriptions(Pageable pageable) {
        return subscriptionRepository.findTrialSubscriptions(pageable);
    }

    /**
     * Get past due subscriptions
     */
    @Transactional(readOnly = true)
    public Page<Subscription> getPastDueSubscriptions(Pageable pageable) {
        return subscriptionRepository.findPastDueSubscriptions(pageable);
    }

    /**
     * Update subscription status
     */
    public Subscription updateSubscriptionStatus(UUID id, Subscription.Status status) {
        validateStatus(status);
        Subscription subscription = getSubscriptionById(id);
        subscription.setStatus(status);
        Subscription updated = subscriptionRepository.save(subscription);
        log.info("Subscription status updated: {} to {}", id, status);
        return updated;
    }

    /**
     * Update subscription end date
     */
    public Subscription updateSubscriptionEndDate(UUID id, LocalDateTime endDate) {
        Subscription subscription = getSubscriptionById(id);
        subscription.setEndDate(endDate);
        Subscription updated = subscriptionRepository.save(subscription);
        log.info("Subscription end date updated: {}", id);
        return updated;
    }

    /**
     * Cancel subscription
     */
    public Subscription cancelSubscription(UUID id) {
        Subscription subscription = getSubscriptionById(id);
        subscription.setStatus(Subscription.Status.CANCELLED);
        subscription.setEndDate(LocalDateTime.now());
        Subscription updated = subscriptionRepository.save(subscription);
        log.info("Subscription cancelled: {}", id);
        return updated;
    }

    /**
     * Delete subscription
     */
    public void deleteSubscription(UUID id) {
        if (!subscriptionRepository.existsById(id)) {
            throw new IllegalArgumentException("Subscription not found: " + id);
        }
        subscriptionRepository.deleteById(id);
        log.info("Subscription deleted: {}", id);
    }

    /**
     * Count subscriptions by status
     */
    @Transactional(readOnly = true)
    public long countSubscriptionsByStatus(Subscription.Status status) {
        validateStatus(status);
        return subscriptionRepository.countByStatus(status);
    }

    /**
     * Count subscriptions for a tenant
     */
    @Transactional(readOnly = true)
    public long countTenantSubscriptions(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        return subscriptionRepository.countByTenantId(tenantId);
    }

    /**
     * Count subscriptions for a plan
     */
    @Transactional(readOnly = true)
    public long countPlanSubscriptions(UUID planId) {
        if (planId == null) {
            throw new IllegalArgumentException("Plan ID cannot be null");
        }
        return subscriptionRepository.countByPlanId(planId);
    }

    /**
     * Check if tenant has active subscription
     */
    @Transactional(readOnly = true)
    public boolean hasActiveSubscription(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        return subscriptionRepository.existsByTenantIdAndStatus(tenantId, Subscription.Status.ACTIVE);
    }

    /**
     * Check if tenant has subscription for plan
     */
    @Transactional(readOnly = true)
    public boolean hasSubscriptionForPlan(UUID tenantId, UUID planId) {
        if (tenantId == null || planId == null) {
            throw new IllegalArgumentException("Tenant ID and Plan ID cannot be null");
        }
        return subscriptionRepository.existsByTenantIdAndPlanId(tenantId, planId);
    }

    /* ================ Validation Helpers ================ */

    private void validateSubscriptionInput(UUID tenantId, UUID planId, Subscription.BillingCycle billingCycle, 
                                          Subscription.Status status, LocalDateTime startDate) {
        validateTenantId(tenantId);
        validatePlanId(planId);
        validateBillingCycle(billingCycle);
        validateStatus(status);
        validateStartDate(startDate);
    }

    private void validateTenantId(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
    }

    private void validatePlanId(UUID planId) {
        if (planId == null) {
            throw new IllegalArgumentException("Plan ID cannot be null");
        }
    }

    private void validateBillingCycle(Subscription.BillingCycle billingCycle) {
        if (billingCycle == null) {
            throw new IllegalArgumentException("Billing cycle cannot be null");
        }
    }

    private void validateStatus(Subscription.Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
    }

    private void validateStartDate(LocalDateTime startDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date cannot be null");
        }
    }
}
