package com.hobbysaas.scp.scp_subscription.entities;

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
@Table(name = "subscriptions", indexes = {
    @Index(columnList = "tenant_id", name = "idx_subscriptions_tenant_id"),
    @Index(columnList = "plan_id", name = "idx_subscriptions_plan_id"),
    @Index(columnList = "status", name = "idx_subscriptions_status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private UUID id;

    @Column(nullable = false, name = "tenant_id", columnDefinition = "CHAR(36)")
    private UUID tenantId;

    @Column(nullable = false, name = "plan_id", columnDefinition = "CHAR(36)")
    private UUID planId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "billing_cycle")
    private BillingCycle billingCycle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false, name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    public enum BillingCycle {
        MONTHLY,
        YEARLY
    }

    public enum Status {
        TRIAL,
        ACTIVE,
        PAST_DUE,
        CANCELLED
    }
}
