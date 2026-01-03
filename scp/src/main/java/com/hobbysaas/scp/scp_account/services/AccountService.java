package com.hobbysaas.scp.scp_account.services;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.scp_account.entities.Account;
import com.hobbysaas.scp.scp_account.repositories.AccountRepository;
import com.hobbysaas.scp.scp_tenant.exceptions.AccountAlreadyExistsException;
import com.hobbysaas.scp.scp_tenant.exceptions.AccountNotFoundException;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository repository;
    private final Clock clock;

    @Transactional
    public Account createAccount(String email, String encodedPassword, Account.AuthProvider provider) {
        String normalizedEmail = normalizeEmail(email);
        validateEncodedPassword(encodedPassword);

        try {
            Account account = Account.builder()
                    .email(normalizedEmail)
                    .passwordHash(encodedPassword)
                    .authProvider(provider)
                    .emailVerified(false)
                    .build();

            Account saved = repository.save(account);
            log.info("Account created: {}", saved.getId());
            return saved;

        } catch (DataIntegrityViolationException ex) {
            throw new AccountAlreadyExistsException("Email already registered");
        }
    }

    @Transactional(readOnly = true)
    public Account getAccountById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Account getAccountByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        return repository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AccountNotFoundException("Account not found for email: " + email));
    }

    @Transactional
    public void updatePassword(UUID id, String encodedPassword) {
        validateEncodedPassword(encodedPassword);
        Account account = getAccountById(id);
        account.setPasswordHash(encodedPassword);
    }

    @Transactional
    public void markEmailVerified(UUID id) {
        Account account = getAccountById(id);
        if (!account.getEmailVerified()) {
            account.setEmailVerified(true);
        }
    }

    @Transactional
    public void updateLastLogin(UUID id) {
        Account account = getAccountById(id);
        account.setLastLoginAt(LocalDateTime.now(clock));
    }

    /* ---------------- helpers ---------------- */
    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email required");
        }
        if (email.length() > 255) {
            throw new ValidationException("Email too long");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateEncodedPassword(String hash) {
        if (hash == null || hash.isBlank()) {
            throw new ValidationException("Password hash required");
        }
        if (!hash.startsWith("$2")) {
            throw new ValidationException("Password must be bcrypt encoded");
        }
    }
}
