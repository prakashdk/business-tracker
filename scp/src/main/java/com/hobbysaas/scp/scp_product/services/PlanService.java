package com.hobbysaas.scp.scp_product.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.scp_product.entities.Plan;
import com.hobbysaas.scp.scp_product.repositories.PlanRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class PlanService {

    private final PlanRepository planRepository;

    /**
     * Create a new plan
     */
    public Plan createPlan(String code, UUID productId, String name, BigDecimal priceMonthly, 
                          BigDecimal priceYearly, String currency) {
        validatePlanInput(code, productId, name, priceMonthly, priceYearly, currency);

        if (planRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Plan code already exists: " + code);
        }

        Plan plan = Plan.builder()
                .code(code.trim())
                .productId(productId)
                .name(name.trim())
                .priceMonthly(priceMonthly)
                .priceYearly(priceYearly)
                .currency(currency.trim().toUpperCase())
                .isActive(true)
                .build();

        Plan saved = planRepository.save(plan);
        log.info("Plan created: {} with code {} for product {}", saved.getId(), saved.getCode(), productId);
        return saved;
    }

    /**
     * Get plan by ID
     */
    @Transactional(readOnly = true)
    public Plan getPlanById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Plan ID cannot be null");
        }
        return planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + id));
    }

    /**
     * Get plan by code
     */
    @Transactional(readOnly = true)
    public Plan getPlanByCode(String code) {
        validateCode(code);
        return planRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found for code: " + code));
    }

    /**
     * Get all plans for a product
     */
    @Transactional(readOnly = true)
    public Page<Plan> getPlansByProduct(UUID productId, Pageable pageable) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        return planRepository.findByProductId(productId, pageable);
    }

    /**
     * Get active plans for a product
     */
    @Transactional(readOnly = true)
    public Page<Plan> getActivePlansByProduct(UUID productId, Pageable pageable) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        return planRepository.findByProductIdAndIsActiveTrue(productId, pageable);
    }

    /**
     * Get active plans for a product as list (for dropdowns/selects)
     */
    @Transactional(readOnly = true)
    public List<Plan> getActivePlansByProductAsList(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        return planRepository.findByProductIdAndIsActiveTrueOrderByPriceMonthlyAsc(productId);
    }

    /**
     * Get all active plans
     */
    @Transactional(readOnly = true)
    public Page<Plan> getAllActivePlans(Pageable pageable) {
        return planRepository.findByIsActiveTrueOrderByPriceMonthlyAsc(pageable);
    }

    /**
     * Update plan
     */
    public Plan updatePlan(UUID id, String name, BigDecimal priceMonthly, BigDecimal priceYearly, 
                          String currency, Boolean isActive) {
        Plan plan = getPlanById(id);

        if (name != null && !name.isBlank()) {
            plan.setName(name.trim());
        }

        if (priceMonthly != null) {
            validatePrice(priceMonthly);
            plan.setPriceMonthly(priceMonthly);
        }

        if (priceYearly != null) {
            validatePrice(priceYearly);
            plan.setPriceYearly(priceYearly);
        }

        if (currency != null && !currency.isBlank()) {
            validateCurrency(currency);
            plan.setCurrency(currency.trim().toUpperCase());
        }

        if (isActive != null) {
            plan.setIsActive(isActive);
        }

        Plan updated = planRepository.save(plan);
        log.info("Plan updated: {}", id);
        return updated;
    }

    /**
     * Activate plan
     */
    public Plan activatePlan(UUID id) {
        Plan plan = getPlanById(id);
        plan.setIsActive(true);
        Plan updated = planRepository.save(plan);
        log.info("Plan activated: {}", id);
        return updated;
    }

    /**
     * Deactivate plan
     */
    public Plan deactivatePlan(UUID id) {
        Plan plan = getPlanById(id);
        plan.setIsActive(false);
        Plan updated = planRepository.save(plan);
        log.info("Plan deactivated: {}", id);
        return updated;
    }

    /**
     * Delete plan by ID
     */
    public void deletePlan(UUID id) {
        if (!planRepository.existsById(id)) {
            throw new IllegalArgumentException("Plan not found: " + id);
        }
        planRepository.deleteById(id);
        log.info("Plan deleted: {}", id);
    }

    /**
     * Count plans for a product
     */
    @Transactional(readOnly = true)
    public long countPlansByProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        return planRepository.countByProductId(productId);
    }

    /**
     * Count active plans for a product
     */
    @Transactional(readOnly = true)
    public long countActivePlansByProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        return planRepository.countByProductIdAndIsActiveTrue(productId);
    }

    /* ================ Validation Helpers ================ */

    private void validatePlanInput(String code, UUID productId, String name, BigDecimal priceMonthly, 
                                   BigDecimal priceYearly, String currency) {
        validateCode(code);
        validateProductId(productId);
        validateName(name);
        validatePrice(priceMonthly);
        validatePrice(priceYearly);
        validateCurrency(currency);
    }

    private void validateCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Plan code cannot be empty");
        }
        if (code.length() < 2) {
            throw new IllegalArgumentException("Plan code must be at least 2 characters");
        }
        if (code.length() > 100) {
            throw new IllegalArgumentException("Plan code is too long (max 100 characters)");
        }
    }

    private void validateProductId(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plan name cannot be empty");
        }
        if (name.length() < 2) {
            throw new IllegalArgumentException("Plan name must be at least 2 characters");
        }
        if (name.length() > 255) {
            throw new IllegalArgumentException("Plan name is too long (max 255 characters)");
        }
    }

    private void validatePrice(BigDecimal price) {
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    private void validateCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be empty");
        }
        if (currency.length() != 3) {
            throw new IllegalArgumentException("Currency must be a 3-letter ISO code (e.g., USD, EUR, GBP)");
        }
    }
}
