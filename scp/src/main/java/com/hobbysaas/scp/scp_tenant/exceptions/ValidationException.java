package com.hobbysaas.scp.scp_tenant.exceptions;

/**
 * Thrown when validation fails for input parameters
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
