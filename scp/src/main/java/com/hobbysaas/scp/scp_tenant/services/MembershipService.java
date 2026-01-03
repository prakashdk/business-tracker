package com.hobbysaas.scp.scp_tenant.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.scp_tenant.entities.Membership;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;
import com.hobbysaas.scp.scp_tenant.repositories.MembershipRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;

    /**
     * Create a new membership invitation
     */
    public Membership createMembership(UUID accountId, UUID tenantId, Membership.Role role) {
        validateUUIDs(accountId, tenantId);
        validateRole(role);

        if (membershipRepository.existsByAccountIdAndTenantId(accountId, tenantId)) {
            throw new ValidationException("Account already has membership in this tenant");
        }

        Membership membership = Membership.builder()
                .accountId(accountId)
                .tenantId(tenantId)
                .role(role)
                .status(Membership.Status.INVITED)
                .invitedAt(LocalDateTime.now())
                .build();

        Membership saved = membershipRepository.save(membership);
        log.info("Membership created: {} for account {} in tenant {}", saved.getId(), accountId, tenantId);
        return saved;
    }

    /**
     * Get membership by ID
     */
    @Transactional(readOnly = true)
    public Membership getMembershipById(UUID id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Membership not found: " + id));
    }

    /**
     * Get membership for account in a tenant
     */
    @Transactional(readOnly = true)
    public Membership getMembership(UUID accountId, UUID tenantId) {
        validateUUIDs(accountId, tenantId);
        return membershipRepository.findByAccountIdAndTenantId(accountId, tenantId)
                .orElseThrow(() -> new ValidationException("Membership not found for account in tenant"));
    }

    /**
     * Check if account has membership in tenant
     */
    @Transactional(readOnly = true)
    public boolean hasMembership(UUID accountId, UUID tenantId) {
        validateUUIDs(accountId, tenantId);
        return membershipRepository.existsByAccountIdAndTenantId(accountId, tenantId);
    }

    /**
     * Accept invitation and activate membership
     */
    public Membership acceptInvitation(UUID id) {
        Membership membership = getMembershipById(id);

        if (!membership.getStatus().equals(Membership.Status.INVITED)) {
            throw new ValidationException("Membership is not in invited status");
        }

        membership.setStatus(Membership.Status.ACTIVE);
        membership.setJoinedAt(LocalDateTime.now());

        Membership updated = membershipRepository.save(membership);
        log.info("Membership invitation accepted: {} for account {} in tenant {}",
                id, membership.getAccountId(), membership.getTenantId());
        return updated;
    }

    /**
     * Update membership role
     */
    public Membership updateRole(UUID id, Membership.Role newRole) {
        validateRole(newRole);
        Membership membership = getMembershipById(id);

        if (membership.getRole().equals(newRole)) {
            return membership; // No change needed
        }

        membership.setRole(newRole);
        Membership updated = membershipRepository.save(membership);
        log.info("Membership role updated: {} from {} to {}", id, membership.getRole(), newRole);
        return updated;
    }

    /**
     * Update membership status
     */
    public Membership updateStatus(UUID id, Membership.Status newStatus) {
        validateStatus(newStatus);
        Membership membership = getMembershipById(id);

        if (membership.getStatus().equals(newStatus)) {
            return membership; // No change needed
        }

        membership.setStatus(newStatus);
        Membership updated = membershipRepository.save(membership);
        log.info("Membership status updated: {} from {} to {}", id, membership.getStatus(), newStatus);
        return updated;
    }

    /**
     * Suspend membership
     */
    public Membership suspendMembership(UUID id) {
        return updateStatus(id, Membership.Status.SUSPENDED);
    }

    /**
     * Reactivate suspended membership
     */
    public Membership reactivateMembership(UUID id) {
        Membership membership = getMembershipById(id);

        if (!membership.getStatus().equals(Membership.Status.SUSPENDED)) {
            throw new ValidationException("Only suspended memberships can be reactivated");
        }

        return updateStatus(id, Membership.Status.ACTIVE);
    }

    /**
     * Delete membership
     */
    public void deleteMembership(UUID id) {
        if (!membershipRepository.existsById(id)) {
            throw new ValidationException("Membership not found: " + id);
        }
        membershipRepository.deleteById(id);
        log.info("Membership deleted: {}", id);
    }

    /**
     * Remove account from tenant
     */
    public void removeAccountFromTenant(UUID accountId, UUID tenantId) {
        validateUUIDs(accountId, tenantId);
        Membership membership = getMembership(accountId, tenantId);
        deleteMembership(membership.getId());
        log.info("Account {} removed from tenant {}", accountId, tenantId);
    }

    /**
     * Get all tenants for an account
     */
    @Transactional(readOnly = true)
    public Page<Membership> getAccountMemberships(UUID accountId, Pageable pageable) {
        if (accountId == null) {
            throw new ValidationException("Account ID cannot be null");
        }
        return membershipRepository.findByAccountId(accountId, pageable);
    }

    /**
     * Get all active tenants for an account
     */
    @Transactional(readOnly = true)
    public Page<Membership> getAccountActiveMemberships(UUID accountId, Pageable pageable) {
        if (accountId == null) {
            throw new ValidationException("Account ID cannot be null");
        }
        return membershipRepository.findByAccountIdAndStatusOrderByJoinedAtDesc(
                accountId, Membership.Status.ACTIVE, pageable);
    }

    /**
     * Get all members in a tenant
     */
    @Transactional(readOnly = true)
    public Page<Membership> getTenantMembers(UUID tenantId, Pageable pageable) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return membershipRepository.findByTenantId(tenantId, pageable);
    }

    /**
     * Get all active members in a tenant
     */
    @Transactional(readOnly = true)
    public Page<Membership> getTenantActiveMembers(UUID tenantId, Pageable pageable) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return membershipRepository.findByTenantIdAndStatusOrderByJoinedAtDesc(
                tenantId, Membership.Status.ACTIVE, pageable);
    }

    /**
     * Get pending invitations for a tenant
     */
    @Transactional(readOnly = true)
    public Page<Membership> getTenantPendingInvitations(UUID tenantId, Pageable pageable) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return membershipRepository.findByTenantIdAndStatusOrderByInvitedAtDesc(
                tenantId, Membership.Status.INVITED, pageable);
    }

    /**
     * Get all suspended members in a tenant
     */
    @Transactional(readOnly = true)
    public Page<Membership> getTenantSuspendedMembers(UUID tenantId, Pageable pageable) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return membershipRepository.findByTenantIdAndStatusEquals(tenantId, Membership.Status.SUSPENDED, pageable);
    }

    /**
     * Get members by role in a tenant
     */
    @Transactional(readOnly = true)
    public Page<Membership> getTenantMembersByRole(UUID tenantId, Membership.Role role, Pageable pageable) {
        validateUUIDs(tenantId, null);
        validateRole(role);
        return membershipRepository.findActiveMembersByTenantAndRole(tenantId, role, pageable);
    }

    /**
     * Get all tenant owners
     */
    @Transactional(readOnly = true)
    public List<Membership> getTenantOwners(UUID tenantId) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return membershipRepository.findByTenantIdAndRoleAndStatus(
                tenantId, Membership.Role.OWNER, Membership.Status.ACTIVE);
    }

    /**
     * Get account role in a tenant
     */
    @Transactional(readOnly = true)
    public Membership.Role getAccountRoleInTenant(UUID accountId, UUID tenantId) {
        validateUUIDs(accountId, tenantId);
        return membershipRepository.getAccountRoleInTenant(accountId, tenantId)
                .orElseThrow(() -> new ValidationException("Account has no role in this tenant"));
    }

    /**
     * Check if account is tenant owner
     */
    @Transactional(readOnly = true)
    public boolean isAccountTenantOwner(UUID accountId, UUID tenantId) {
        validateUUIDs(accountId, tenantId);
        return membershipRepository.isAccountTenantOwner(accountId, tenantId);
    }

    /**
     * Check if account is tenant admin (owner or admin role)
     */
    @Transactional(readOnly = true)
    public boolean isAccountTenantAdmin(UUID accountId, UUID tenantId) {
        validateUUIDs(accountId, tenantId);
        return membershipRepository.isAccountTenantAdmin(accountId, tenantId);
    }

    /**
     * Get memberships by status
     */
    @Transactional(readOnly = true)
    public Page<Membership> getMembershipsByStatus(UUID tenantId, Membership.Status status, Pageable pageable) {
        validateUUIDs(tenantId, null);
        validateStatus(status);
        return membershipRepository.findByTenantIdAndStatus(tenantId, status, pageable);
    }

    /**
     * Find memberships joined after a date
     */
    @Transactional(readOnly = true)
    public Page<Membership> getMembershipsJoinedAfter(LocalDateTime dateTime, Pageable pageable) {
        if (dateTime == null) {
            throw new ValidationException("DateTime cannot be null");
        }
        return membershipRepository.findByJoinedAtAfter(dateTime, pageable);
    }

    /**
     * Find memberships invited after a date
     */
    @Transactional(readOnly = true)
    public Page<Membership> getMembershipsInvitedAfter(LocalDateTime dateTime, Pageable pageable) {
        if (dateTime == null) {
            throw new ValidationException("DateTime cannot be null");
        }
        return membershipRepository.findByInvitedAtAfter(dateTime, pageable);
    }

    /**
     * Count active members in a tenant
     */
    @Transactional(readOnly = true)
    public long countActiveMembersInTenant(UUID tenantId) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        return membershipRepository.countByTenantIdAndStatus(tenantId, Membership.Status.ACTIVE);
    }

    /**
     * Count members with specific role in a tenant
     */
    @Transactional(readOnly = true)
    public long countMembersByRoleInTenant(UUID tenantId, Membership.Role role) {
        validateUUIDs(tenantId, null);
        validateRole(role);
        return membershipRepository.countByTenantIdAndRole(tenantId, role);
    }

    /**
     * Count tenants for an account
     */
    @Transactional(readOnly = true)
    public long countAccountTenants(UUID accountId) {
        if (accountId == null) {
            throw new ValidationException("Account ID cannot be null");
        }
        return membershipRepository.countByAccountId(accountId);
    }

    /**
     * Delete all memberships for a tenant (when deleting tenant)
     */
    public void deleteAllTenantMemberships(UUID tenantId) {
        if (tenantId == null) {
            throw new ValidationException("Tenant ID cannot be null");
        }
        membershipRepository.deleteByTenantId(tenantId);
        log.info("All memberships deleted for tenant: {}", tenantId);
    }

    /**
     * Delete all memberships for an account (when deleting account)
     */
    public void deleteAllAccountMemberships(UUID accountId) {
        if (accountId == null) {
            throw new ValidationException("Account ID cannot be null");
        }
        membershipRepository.deleteByAccountId(accountId);
        log.info("All memberships deleted for account: {}", accountId);
    }

    /* ================ Validation Helpers ================ */

    private void validateUUIDs(UUID... uuids) {
        for (UUID uuid : uuids) {
            if (uuid != null && !isValidUUID(uuid)) {
                throw new ValidationException("Invalid UUID: " + uuid);
            }
        }
    }

    private boolean isValidUUID(UUID uuid) {
        return uuid != null;
    }

    private void validateRole(Membership.Role role) {
        if (role == null) {
            throw new ValidationException("Role cannot be null");
        }
    }

    private void validateStatus(Membership.Status status) {
        if (status == null) {
            throw new ValidationException("Status cannot be null");
        }
    }
}
