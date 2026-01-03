package com.hobbysaas.scp.scp_tenant.services;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.scp_tenant.entities.Tenant;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;
import com.hobbysaas.scp.scp_tenant.repositories.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class TenantService {

    private final TenantRepository tenantRepository;
    private final MembershipService membershipService;

    /**
     * Create a new tenant
     */
    public Tenant createTenant(String name, String slug, UUID createdByAccount, UUID productId) {
        validateTenantInput(name, slug);
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        if (productId == null) {
            throw new ValidationException("Product ID cannot be null");
        }

        if (tenantRepository.existsBySlug(slug)) {
            throw new ValidationException("Slug already in use: " + slug);
        }

        Tenant tenant = Tenant.builder()
                .name(name.trim())
                .slug(normalizeSlug(slug))
                .status(Tenant.Status.TRIAL)
                .createdByAccount(createdByAccount)
                .productId(productId)
                .build();

        Tenant saved = tenantRepository.save(tenant);
        log.info("Tenant created: {} with slug {} for product {}", saved.getId(), saved.getSlug(), productId);
        return saved;
    }

    /**
     * Get tenant by ID
     */
    @Transactional(readOnly = true)
    public Tenant getTenantById(UUID id) {
        if (id == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Tenant not found: " + id));
    }

    /**
     * Get tenant by slug
     */
    @Transactional(readOnly = true)
    public Tenant getTenantBySlug(String slug) {
        validateSlug(slug);
        return tenantRepository.findBySlug(slug)
                .orElseThrow(() -> new ValidationException("Tenant not found for slug: " + slug));
    }

    /**
     * Get tenant by slug (case-insensitive)
     */
    @Transactional(readOnly = true)
    public Tenant getTenantBySlugIgnoreCase(String slug) {
        validateSlug(slug);
        return tenantRepository.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new ValidationException("Tenant not found for slug: " + slug));
    }

    /**
     * Check if slug exists
     */
    @Transactional(readOnly = true)
    public boolean slugExists(String slug) {
        validateSlug(slug);
        return tenantRepository.existsBySlug(slug);
    }

    /**
     * Check if slug exists (case-insensitive)
     */
    @Transactional(readOnly = true)
    public boolean slugExistsIgnoreCase(String slug) {
        validateSlug(slug);
        return tenantRepository.existsBySlugIgnoreCase(slug);
    }

    /**
     * Update tenant details
     */
    public Tenant updateTenant(UUID id, String name, String slug, Tenant.Status status) {
        Tenant tenant = getTenantById(id);

        if (name != null && !name.isBlank()) {
            tenant.setName(name.trim());
        }

        if (slug != null && !slug.isBlank()) {
            String normalizedSlug = normalizeSlug(slug);
            if (!normalizedSlug.equals(tenant.getSlug()) && tenantRepository.existsBySlug(normalizedSlug)) {
                throw new ValidationException("Slug already in use: " + slug);
            }
            tenant.setSlug(normalizedSlug);
        }

        if (status != null) {
            tenant.setStatus(status);
        }

        Tenant updated = tenantRepository.save(tenant);
        log.info("Tenant updated: {}", id);
        return updated;
    }

    /**
     * Update tenant name only
     */
    public Tenant updateTenantName(UUID id, String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Tenant name cannot be empty");
        }
        Tenant tenant = getTenantById(id);
        tenant.setName(name.trim());
        Tenant updated = tenantRepository.save(tenant);
        log.info("Tenant name updated: {}", id);
        return updated;
    }

    /**
     * Update tenant status
     */
    public Tenant updateTenantStatus(UUID id, Tenant.Status status) {
        validateStatus(status);
        Tenant tenant = getTenantById(id);

        if (tenant.getStatus().equals(status)) {
            return tenant; // No change needed
        }

        tenant.setStatus(status);
        Tenant updated = tenantRepository.save(tenant);
        log.info("Tenant status updated: {} to {}", id, status);
        return updated;
    }

    /**
     * Activate trial tenant
     */
    public Tenant activateTenant(UUID id) {
        Tenant tenant = getTenantById(id);
        if (!tenant.getStatus().equals(Tenant.Status.TRIAL)) {
            throw new ValidationException("Only trial tenants can be activated");
        }
        return updateTenantStatus(id, Tenant.Status.ACTIVE);
    }

    /**
     * Mark tenant as past due
     */
    public Tenant markAsPastDue(UUID id) {
        return updateTenantStatus(id, Tenant.Status.PAST_DUE);
    }

    /**
     * Suspend tenant
     */
    public Tenant suspendTenant(UUID id) {
        return updateTenantStatus(id, Tenant.Status.SUSPENDED);
    }

    /**
     * Cancel tenant
     */
    public Tenant cancelTenant(UUID id) {
        return updateTenantStatus(id, Tenant.Status.CANCELLED);
    }

    /**
     * Reactivate suspended tenant
     */
    public Tenant reactivateTenant(UUID id) {
        Tenant tenant = getTenantById(id);
        if (!tenant.getStatus().equals(Tenant.Status.SUSPENDED)) {
            throw new ValidationException("Only suspended tenants can be reactivated");
        }
        return updateTenantStatus(id, Tenant.Status.ACTIVE);
    }

    /**
     * Delete tenant and all associated memberships
     */
    public void deleteTenant(UUID id) {
        if (!tenantRepository.existsById(id)) {
            throw new ValidationException("Tenant not found: " + id);
        }
        
        // Delete all memberships first
        membershipService.deleteAllTenantMemberships(id);
        
        tenantRepository.deleteById(id);
        log.info("Tenant deleted: {}", id);
    }

    /**
     * Get all tenants with pagination
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getAllTenants(Pageable pageable) {
        return tenantRepository.findAllByOrderByUpdatedAtDesc(pageable);
    }

    /**
     * Get tenants by status
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsByStatus(Tenant.Status status, Pageable pageable) {
        validateStatus(status);
        return tenantRepository.findByStatusOrderByUpdatedAtDesc(status, pageable);
    }

    /**
     * Get active tenants
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getActiveTenants(Pageable pageable) {
        return tenantRepository.findByStatusOrderByUpdatedAtDesc(Tenant.Status.ACTIVE, pageable);
    }

    /**
     * Get trial tenants
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTrialTenants(Pageable pageable) {
        return tenantRepository.findByStatusOrderByCreatedAtDesc(Tenant.Status.TRIAL, pageable);
    }

    /**
     * Get operational tenants (active + trial)
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getOperationalTenants(Pageable pageable) {
        return tenantRepository.findOperationalTenants(pageable);
    }

    /**
     * Get problematic tenants (past_due + suspended)
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getProblematicTenants(Pageable pageable) {
        return tenantRepository.findProblematicTenants(pageable);
    }

    /**
     * Get inactive tenants (suspended + cancelled)
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getInactiveTenants(Pageable pageable) {
        return tenantRepository.findInactiveStatusTenants(pageable);
    }

    /**
     * Search tenants by name
     */
    @Transactional(readOnly = true)
    public Page<Tenant> searchTenantsByName(String name, Pageable pageable) {
        validateSearchTerm(name);
        return tenantRepository.searchByName(name, pageable);
    }

    /**
     * Search tenants by name and status
     */
    @Transactional(readOnly = true)
    public Page<Tenant> searchTenantsByNameAndStatus(String name, Tenant.Status status, Pageable pageable) {
        validateSearchTerm(name);
        validateStatus(status);
        return tenantRepository.searchByNameAndStatus(name, status, pageable);
    }

    /**
     * Search tenants by slug
     */
    @Transactional(readOnly = true)
    public Page<Tenant> searchTenantsBySlug(String slug, Pageable pageable) {
        validateSlug(slug);
        return tenantRepository.searchBySlug(slug, pageable);
    }

    /**
     * Get tenants created by an account
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsByCreator(UUID createdByAccount, Pageable pageable) {
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        return tenantRepository.findByCreatedByAccount(createdByAccount, pageable);
    }

    /**
     * Get active tenants created by an account
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getActiveTenantsByCreator(UUID createdByAccount, Pageable pageable) {
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        return tenantRepository.findActiveTenantsByCreator(createdByAccount, pageable);
    }

    /**
     * Get tenants by creator and status
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsByCreatorAndStatus(UUID createdByAccount, Tenant.Status status, Pageable pageable) {
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        validateStatus(status);
        return tenantRepository.findByCreatorAndStatus(createdByAccount, status, pageable);
    }

    /**
     * Get tenants created after a specific date
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsCreatedAfter(LocalDateTime dateTime, Pageable pageable) {
        if (dateTime == null) {
            throw new ValidationException("DateTime cannot be null");
        }
        return tenantRepository.findByCreatedAtAfter(dateTime, pageable);
    }

    /**
     * Get tenants updated after a specific date
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsUpdatedAfter(LocalDateTime dateTime, Pageable pageable) {
        if (dateTime == null) {
            throw new ValidationException("DateTime cannot be null");
        }
        return tenantRepository.findByUpdatedAtAfter(dateTime, pageable);
    }

    /**
     * Get tenants created within a date range
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsCreatedBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start and end dates cannot be null");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date must be before end date");
        }
        return tenantRepository.findByCreatedAtBetween(startDate, endDate, pageable);
    }

    /**
     * Get past due tenants
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getPastDueTenants(LocalDateTime before, Pageable pageable) {
        if (before == null) {
            throw new ValidationException("Date cannot be null");
        }
        return tenantRepository.findByStatusAndUpdatedAtBefore(Tenant.Status.PAST_DUE, before, pageable);
    }

    /**
     * Check if account is tenant creator
     */
    @Transactional(readOnly = true)
    public boolean isAccountTenantCreator(UUID tenantId, UUID accountId) {
        if (tenantId == null || accountId == null) {
            throw new ValidationException("Tenant ID and Account ID cannot be null");
        }
        return tenantRepository.isAccountTenantCreator(tenantId, accountId);
    }

    /**
     * Count tenants by status
     */
    @Transactional(readOnly = true)
    public long countTenantsByStatus(Tenant.Status status) {
        validateStatus(status);
        return tenantRepository.countByStatus(status);
    }

    /**
     * Count active tenants
     */
    @Transactional(readOnly = true)
    public long countActiveTenants() {
        return tenantRepository.countActiveTenants();
    }

    /**
     * Count trial tenants
     */
    @Transactional(readOnly = true)
    public long countTrialTenants() {
        return tenantRepository.countTrialTenants();
    }

    /**
     * Count tenants created by an account
     */
    @Transactional(readOnly = true)
    public long countTenantsByCreator(UUID createdByAccount) {
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        return tenantRepository.countByCreatedByAccount(createdByAccount);
    }

    /**
     * Count tenants by creator and status
     */
    @Transactional(readOnly = true)
    public long countTenantsByCreatorAndStatus(UUID createdByAccount, Tenant.Status status) {
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        validateStatus(status);
        return tenantRepository.countByCreatedByAccountAndStatus(createdByAccount, status);
    }

    /**
     * Delete all tenants created by an account (cascades memberships)
     */
    public void deleteAllAccountTenants(UUID createdByAccount) {
        if (createdByAccount == null) {
            throw new ValidationException("Creator account ID cannot be null");
        }
        
        // Delete all memberships first
        membershipService.deleteAllAccountMemberships(createdByAccount);
        
        tenantRepository.deleteByCreatedByAccount(createdByAccount);
        log.info("All tenants deleted for account: {}", createdByAccount);
    }

    /**
     * Get tenants by product
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsByProduct(UUID productId, Pageable pageable) {
        if (productId == null) {
            throw new ValidationException("Product ID cannot be null");
        }
        return tenantRepository.findByProductId(productId, pageable);
    }

    /**
     * Get active tenants by product
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getActiveTenantsByProduct(UUID productId, Pageable pageable) {
        if (productId == null) {
            throw new ValidationException("Product ID cannot be null");
        }
        return tenantRepository.findByProductIdAndStatusOrderByUpdatedAtDesc(
                productId, Tenant.Status.ACTIVE, pageable);
    }

    /**
     * Get tenants by product and creator
     */
    @Transactional(readOnly = true)
    public Page<Tenant> getTenantsByProductAndCreator(UUID productId, UUID createdByAccount, Pageable pageable) {
        if (productId == null || createdByAccount == null) {
            throw new ValidationException("Product ID and Account ID cannot be null");
        }
        return tenantRepository.findByProductIdAndCreatedByAccount(productId, createdByAccount, pageable);
    }

    /**
     * Count tenants by product
     */
    @Transactional(readOnly = true)
    public long countTenantsByProduct(UUID productId) {
        if (productId == null) {
            throw new ValidationException("Product ID cannot be null");
        }
        return tenantRepository.countByProductId(productId);
    }

    /**
     * Count active tenants by product
     */
    @Transactional(readOnly = true)
    public long countActiveTenantsForProduct(UUID productId) {
        if (productId == null) {
            throw new ValidationException("Product ID cannot be null");
        }
        return tenantRepository.countActiveTenantsForProduct(productId);
    }

    /**
     * Check if product has any tenants
     */
    @Transactional(readOnly = true)
    public boolean productHasTenants(UUID productId) {
        if (productId == null) {
            throw new ValidationException("Product ID cannot be null");
        }
        return tenantRepository.existsByProductId(productId);
    }

    /* ================ Validation Helpers ================ */

    private void validateTenantInput(String name, String slug) {
        validateTenantName(name);
        validateSlug(slug);
    }

    private void validateTenantName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Tenant name cannot be empty");
        }
        if (name.length() < 2) {
            throw new ValidationException("Tenant name must be at least 2 characters");
        }
        if (name.length() > 255) {
            throw new ValidationException("Tenant name is too long (max 255 characters)");
        }
    }

    private void validateSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new ValidationException("Slug cannot be empty");
        }
        if (slug.length() < 2) {
            throw new ValidationException("Slug must be at least 2 characters");
        }
        if (slug.length() > 255) {
            throw new ValidationException("Slug is too long (max 255 characters)");
        }
        if (!slug.matches("^[a-z0-9-]+$")) {
            throw new ValidationException("Slug can only contain lowercase letters, numbers, and hyphens");
        }
    }

    private String normalizeSlug(String slug) {
        return slug.trim().toLowerCase(Locale.ROOT);
    }

    private void validateStatus(Tenant.Status status) {
        if (status == null) {
            throw new ValidationException("Status cannot be null");
        }
    }

    private void validateSearchTerm(String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            throw new ValidationException("Search term cannot be empty");
        }
        if (searchTerm.length() > 255) {
            throw new ValidationException("Search term is too long (max 255 characters)");
        }
    }
}
