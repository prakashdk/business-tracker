package com.hobbysaas.scp.common.lookups;

import com.hobbysaas.scp.scp_account.entities.Account;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;

public class AuthProviderLookup {

    private AuthProviderLookup() {
        // Private constructor to prevent instantiation
    }

    /**
     * Get AuthProvider enum by lowercase string
     *
     * @param provider lowercase provider string (e.g., "email", "google")
     * @return corresponding AuthProvider enum value
     * @throws ValidationException if provider string is invalid
     */
    public static Account.AuthProvider getByString(String provider) {
        if (provider == null || provider.isBlank()) {
            throw new ValidationException("Provider cannot be null or empty");
        }

        return switch (provider.toLowerCase().trim()) {
            case "email" ->
                Account.AuthProvider.EMAIL;
            case "google" ->
                Account.AuthProvider.GOOGLE;
            default ->
                throw new ValidationException("Invalid authentication provider: " + provider);
        };
    }
}
