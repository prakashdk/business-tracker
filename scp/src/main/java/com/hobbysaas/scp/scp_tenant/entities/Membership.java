package com.hobbysaas.scp.scp_tenant.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tenant_memberships", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenant_id", "account_id"}, name = "uk_tenant_memberships_tenant_account")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private UUID id;

    @Column(nullable = false, name = "account_id", columnDefinition = "CHAR(36)")
    private UUID accountId;

    @Column(nullable = false, name = "tenant_id", columnDefinition = "CHAR(36)")
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "invited_at")
    private LocalDateTime invitedAt;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    public enum Status {
        ACTIVE,
        INVITED,
        SUSPENDED
    }

    public enum Role {
        OWNER,
        MEMBER
    }

}
