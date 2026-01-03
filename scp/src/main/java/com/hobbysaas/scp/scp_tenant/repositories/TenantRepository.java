package com.hobbysaas.scp.scp_tenant.repositories;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hobbysaas.scp.scp_tenant.entities.Tenant;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    /**
     * Find tenant by slug (URL-friendly identifier)
     */
    Optional<Tenant> findBySlug(String slug);

    /**
     * Check if slug exists
     */
    boolean existsBySlug(String slug);

    /**
     * Find tenants by status
     */
    Page<Tenant> findByStatus(Tenant.Status status, Pageable pageable);

    /**
     * Find tenants created by a specific account
     */
    Page<Tenant> findByCreatedByAccount(UUID createdByAccount, Pageable pageable);

    /**
     * Find active tenants
     */
    Page<Tenant> findByStatusOrderByUpdatedAtDesc(Tenant.Status status, Pageable pageable);

    /**
     * Find trial tenants
     */
    Page<Tenant> findByStatusOrderByCreatedAtDesc(Tenant.Status status, Pageable pageable);

    /**
     * Search tenants by name with pagination and sorting
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Tenant> searchByName(@Param("name") String name, Pageable pageable);

    /**
     * Search tenants by name and status
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "AND t.status = :status")
    Page<Tenant> searchByNameAndStatus(@Param("name") String name,
                                        @Param("status") Tenant.Status status,
                                        Pageable pageable);

    /**
     * Search tenants by slug with pagination
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.slug) LIKE LOWER(CONCAT('%', :slug, '%'))")
    Page<Tenant> searchBySlug(@Param("slug") String slug, Pageable pageable);

    /**
     * Find tenants created after a specific date
     */
    Page<Tenant> findByCreatedAtAfter(LocalDateTime createdAt, Pageable pageable);

    /**
     * Find tenants updated after a specific date
     */
    Page<Tenant> findByUpdatedAtAfter(LocalDateTime updatedAt, Pageable pageable);

    /**
     * Find tenants created within a date range
     */
    @Query("SELECT t FROM Tenant t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    Page<Tenant> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate,
                                        Pageable pageable);

    /**
     * Find all active tenants created by an account
     */
    @Query("SELECT t FROM Tenant t WHERE t.createdByAccount = :createdByAccount AND t.status = 'ACTIVE'")
    Page<Tenant> findActiveTenantsByCreator(@Param("createdByAccount") UUID createdByAccount, Pageable pageable);

    /**
     * Find all trial tenants (for cleanup/migration)
     */
    Page<Tenant> findByStatusOrderByCreatedAtAsc(Tenant.Status status, Pageable pageable);

    /**
     * Find suspended or cancelled tenants
     */
    @Query("SELECT t FROM Tenant t WHERE t.status IN ('SUSPENDED', 'CANCELLED') ORDER BY t.updatedAt DESC")
    Page<Tenant> findInactiveStatusTenants(Pageable pageable);

    /**
     * Find tenants with past_due status
     */
    Page<Tenant> findByStatusAndUpdatedAtBefore(Tenant.Status status, LocalDateTime before, Pageable pageable);

    /**
     * Get tenants by creator with specific status
     */
    @Query("SELECT t FROM Tenant t WHERE t.createdByAccount = :createdByAccount AND t.status = :status")
    Page<Tenant> findByCreatorAndStatus(@Param("createdByAccount") UUID createdByAccount,
                                         @Param("status") Tenant.Status status,
                                         Pageable pageable);

    /**
     * Count tenants by status
     */
    long countByStatus(Tenant.Status status);

    /**
     * Count active tenants
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.status = 'ACTIVE'")
    long countActiveTenants();

    /**
     * Count trial tenants
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.status = 'TRIAL'")
    long countTrialTenants();

    /**
     * Count tenants by creator
     */
    long countByCreatedByAccount(UUID createdByAccount);

    /**
     * Count all tenants by creator with specific status
     */
    long countByCreatedByAccountAndStatus(UUID createdByAccount, Tenant.Status status);

    /**
     * Check if slug is case-insensitive unique
     */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM Tenant t WHERE LOWER(t.slug) = LOWER(:slug)")
    boolean existsBySlugIgnoreCase(@Param("slug") String slug);

    /**
     * Get tenant by slug case-insensitively
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.slug) = LOWER(:slug)")
    Optional<Tenant> findBySlugIgnoreCase(@Param("slug") String slug);

    /**
     * Check if account created a tenant
     */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END " +
           "FROM Tenant t WHERE t.id = :tenantId AND t.createdByAccount = :accountId")
    boolean isAccountTenantCreator(@Param("tenantId") UUID tenantId, @Param("accountId") UUID accountId);

    /**
     * Get all active and trial tenants (operational tenants)
     */
    @Query("SELECT t FROM Tenant t WHERE t.status IN ('ACTIVE', 'TRIAL') ORDER BY t.updatedAt DESC")
    Page<Tenant> findOperationalTenants(Pageable pageable);

    /**
     * Find tenants that need attention (past_due, suspended)
     */
    @Query("SELECT t FROM Tenant t WHERE t.status IN ('PAST_DUE', 'SUSPENDED') ORDER BY t.updatedAt DESC")
    Page<Tenant> findProblematicTenants(Pageable pageable);

    /**
     * Get all tenants with pagination and ordering
     */
    Page<Tenant> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    /**
     * Delete all tenants created by an account
     */
    void deleteByCreatedByAccount(UUID createdByAccount);

    /**
     * Find tenants by product
     */
    Page<Tenant> findByProductId(UUID productId, Pageable pageable);

    /**
     * Find active tenants by product
     */
    Page<Tenant> findByProductIdAndStatusOrderByUpdatedAtDesc(UUID productId, Tenant.Status status, Pageable pageable);

    /**
     * Count tenants by product
     */
    long countByProductId(UUID productId);

    /**
     * Count active tenants by product
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.productId = :productId AND t.status = 'ACTIVE'")
    long countActiveTenantsForProduct(@Param("productId") UUID productId);

    /**
     * Find tenants by product and creator
     */
    Page<Tenant> findByProductIdAndCreatedByAccount(UUID productId, UUID createdByAccount, Pageable pageable);

    /**
     * Check if product has any tenants
     */
    boolean existsByProductId(UUID productId);
}
