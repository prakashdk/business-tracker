package com.hobbysaas.scp.scp_tenant.exceptions;

/**
 * Thrown when attempting to create an account with an email that already exists
 */
public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException(String message) {
        super(message);
    }

    public AccountAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
