package com.hobbysaas.scp.scp_account.repositories;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hobbysaas.scp.scp_account.entities.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    /**
     * Find account by email
     */
    Optional<Account> findByEmail(String email);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find accounts by auth provider
     */
    Page<Account> findByAuthProvider(Account.AuthProvider authProvider, Pageable pageable);

    /**
     * Find verified accounts
     */
    Page<Account> findByEmailVerifiedTrue(Pageable pageable);

    /**
     * Find unverified accounts
     */
    Page<Account> findByEmailVerifiedFalse(Pageable pageable);

    /**
     * Search accounts by email with pagination and sorting
     */
    @Query("SELECT a FROM Account a WHERE LOWER(a.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    Page<Account> searchByEmail(@Param("email") String email, Pageable pageable);

    /**
     * Find accounts created after a specific date
     */
    Page<Account> findByCreatedAtAfter(LocalDateTime createdAt, Pageable pageable);

    /**
     * Find accounts updated after a specific date
     */
    Page<Account> findByUpdatedAtAfter(LocalDateTime updatedAt, Pageable pageable);

    /**
     * Find accounts by login activity
     */
    Page<Account> findByLastLoginAtAfter(LocalDateTime lastLoginAt, Pageable pageable);

    /**
     * Complex search: find accounts by email and auth provider
     */
    @Query("SELECT a FROM Account a WHERE LOWER(a.email) LIKE LOWER(CONCAT('%', :email, '%')) " +
           "AND a.authProvider = :authProvider")
    Page<Account> searchByEmailAndAuthProvider(@Param("email") String email,
                                               @Param("authProvider") Account.AuthProvider authProvider,
                                               Pageable pageable);

    /**
     * Find verified accounts by auth provider
     */
    Page<Account> findByEmailVerifiedTrueAndAuthProvider(Boolean emailVerified,
                                                          Account.AuthProvider authProvider,
                                                          Pageable pageable);

    /**
     * Count accounts by auth provider
     */
    long countByAuthProvider(Account.AuthProvider authProvider);

    /**
     * Count verified accounts
     */
    long countByEmailVerifiedTrue();
}

