package com.hobbysaas.scp.scp_product.entities;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plans", uniqueConstraints = {
    @UniqueConstraint(columnNames = "code", name = "uk_plans_code")
}, indexes = {
    @Index(columnList = "product_id", name = "idx_plans_product_id"),
    @Index(columnList = "is_active", name = "idx_plans_is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private UUID id;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(nullable = false, name = "product_id", columnDefinition = "CHAR(36)")
    private UUID productId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(precision = 10, scale = 2)
    private BigDecimal priceMonthly;

    @Column(precision = 10, scale = 2)
    private BigDecimal priceYearly;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
