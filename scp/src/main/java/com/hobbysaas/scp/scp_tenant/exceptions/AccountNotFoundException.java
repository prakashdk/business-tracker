package com.hobbysaas.scp.scp_tenant.exceptions;

import java.util.UUID;

/**
 * Thrown when an account with the specified ID is not found
 */
public class AccountNotFoundException extends RuntimeException {

    private final UUID accountId;

    public AccountNotFoundException(UUID accountId) {
        super("Account not found: " + accountId);
        this.accountId = accountId;
    }

    public AccountNotFoundException(String message) {
        super(message);
        this.accountId = null;
    }

    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.accountId = null;
    }

    public UUID getAccountId() {
        return accountId;
    }
}
