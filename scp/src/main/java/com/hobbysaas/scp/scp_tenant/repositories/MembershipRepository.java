package com.hobbysaas.scp.scp_tenant.repositories;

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

import com.hobbysaas.scp.scp_tenant.entities.Membership;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    /**
     * Find membership by account and tenant
     */
    Optional<Membership> findByAccountIdAndTenantId(UUID accountId, UUID tenantId);

    /**
     * Check if account has membership in tenant
     */
    boolean existsByAccountIdAndTenantId(UUID accountId, UUID tenantId);

    /**
     * Find all memberships for an account
     */
    Page<Membership> findByAccountId(UUID accountId, Pageable pageable);

    /**
     * Find all memberships for a tenant
     */
    Page<Membership> findByTenantId(UUID tenantId, Pageable pageable);

    /**
     * Find all memberships for an account in a specific status
     */
    Page<Membership> findByAccountIdAndStatus(UUID accountId, Membership.Status status, Pageable pageable);

    /**
     * Find all memberships for a tenant in a specific status
     */
    Page<Membership> findByTenantIdAndStatus(UUID tenantId, Membership.Status status, Pageable pageable);

    /**
     * Find memberships by role
     */
    Page<Membership> findByRole(Membership.Role role, Pageable pageable);

    /**
     * Find memberships in a tenant with specific role
     */
    Page<Membership> findByTenantIdAndRole(UUID tenantId, Membership.Role role, Pageable pageable);

    /**
     * Find active memberships for an account
     */
    Page<Membership> findByAccountIdAndStatusOrderByJoinedAtDesc(UUID accountId, Membership.Status status, Pageable pageable);

    /**
     * Find active members in a tenant
     */
    Page<Membership> findByTenantIdAndStatusOrderByJoinedAtDesc(UUID tenantId, Membership.Status status, Pageable pageable);

    /**
     * Find invited memberships (not yet joined)
     */
    Page<Membership> findByTenantIdAndStatusOrderByInvitedAtDesc(UUID tenantId, Membership.Status status, Pageable pageable);

    /**
     * Find owners of a tenant
     */
    List<Membership> findByTenantIdAndRoleAndStatus(UUID tenantId, Membership.Role role, Membership.Status status);

    /**
     * Find memberships by account and role in a tenant
     */
    Optional<Membership> findByAccountIdAndTenantIdAndRole(UUID accountId, UUID tenantId, Membership.Role role);

    /**
     * Find memberships suspended in a tenant
     */
    Page<Membership> findByTenantIdAndStatusEquals(UUID tenantId, Membership.Status status, Pageable pageable);

    /**
     * Find memberships joined after a specific date
     */
    Page<Membership> findByJoinedAtAfter(LocalDateTime joinedAt, Pageable pageable);

    /**
     * Find memberships invited after a specific date
     */
    Page<Membership> findByInvitedAtAfter(LocalDateTime invitedAt, Pageable pageable);

    /**
     * Complex search: find active members in a tenant with specific role
     */
    @Query("SELECT m FROM Membership m WHERE m.tenantId = :tenantId " +
           "AND m.status = 'ACTIVE' AND m.role = :role " +
           "ORDER BY m.joinedAt DESC")
    Page<Membership> findActiveMembersByTenantAndRole(@Param("tenantId") UUID tenantId,
                                                       @Param("role") Membership.Role role,
                                                       Pageable pageable);

    /**
     * Count active members in a tenant
     */
    long countByTenantIdAndStatus(UUID tenantId, Membership.Status status);

    /**
     * Count members in a tenant with specific role
     */
    long countByTenantIdAndRole(UUID tenantId, Membership.Role role);

    /**
     * Count tenant memberships for an account
     */
    long countByAccountId(UUID accountId);

    /**
     * Check if account is tenant owner
     */
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
           "FROM Membership m WHERE m.accountId = :accountId " +
           "AND m.tenantId = :tenantId AND m.role = 'OWNER'")
    boolean isAccountTenantOwner(@Param("accountId") UUID accountId, @Param("tenantId") UUID tenantId);

    /**
     * Check if account is tenant admin
     */
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
           "FROM Membership m WHERE m.accountId = :accountId " +
           "AND m.tenantId = :tenantId AND (m.role = 'OWNER' OR m.role = 'ADMIN')")
    boolean isAccountTenantAdmin(@Param("accountId") UUID accountId, @Param("tenantId") UUID tenantId);

    /**
     * Get account role in a tenant
     */
    @Query("SELECT m.role FROM Membership m WHERE m.accountId = :accountId AND m.tenantId = :tenantId")
    Optional<Membership.Role> getAccountRoleInTenant(@Param("accountId") UUID accountId, @Param("tenantId") UUID tenantId);

    /**
     * Delete all memberships for a tenant
     */
    void deleteByTenantId(UUID tenantId);

    /**
     * Delete all memberships for an account
     */
    void deleteByAccountId(UUID accountId);
}
