package com.hobbysaas.scp.scp_product.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hobbysaas.scp.scp_product.entities.Plan;

@Repository
public interface PlanRepository extends JpaRepository<Plan, UUID> {

    /**
     * Find plan by code
     */
    Optional<Plan> findByCode(String code);

    /**
     * Check if code exists
     */
    boolean existsByCode(String code);

    /**
     * Find plans by product
     */
    Page<Plan> findByProductId(UUID productId, Pageable pageable);

    /**
     * Find active plans by product
     */
    Page<Plan> findByProductIdAndIsActiveTrue(UUID productId, Pageable pageable);

    /**
     * Get all active plans for a product (as list)
     */
    List<Plan> findByProductIdAndIsActiveTrueOrderByPriceMonthlyAsc(UUID productId);

    /**
     * Find inactive plans by product
     */
    Page<Plan> findByProductIdAndIsActiveFalse(UUID productId, Pageable pageable);

    /**
     * Search plans by name
     */
    @Query("SELECT p FROM Plan p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Plan> searchByName(@Param("name") String name, Pageable pageable);

    /**
     * Search plans by code
     */
    @Query("SELECT p FROM Plan p WHERE LOWER(p.code) LIKE LOWER(CONCAT('%', :code, '%'))")
    Page<Plan> searchByCode(@Param("code") String code, Pageable pageable);

    /**
     * Get all active plans
     */
    Page<Plan> findByIsActiveTrueOrderByPriceMonthlyAsc(Pageable pageable);

    /**
     * Count plans by product
     */
    long countByProductId(UUID productId);

    /**
     * Count active plans by product
     */
    long countByProductIdAndIsActiveTrue(UUID productId);

    /**
     * Check if product has any plans
     */
    boolean existsByProductId(UUID productId);
}
