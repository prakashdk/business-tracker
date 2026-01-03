package com.hobbysaas.scp.scp_auth.responses;

import java.util.Optional;

import com.hobbysaas.scp.scp_account.entities.Account;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Authentication response containing account details and accessible tenants
 */
@Getter
@NoArgsConstructor
public class AuthResponse {
    private String accessToken;
    private Optional<String> refreshToken;
    private long expiresIn;
    private Account account;

    /**
     * Custom constructor to allow setting accessToken, refreshToken, and expiresIn
     * Account can only be set via setAccount() method
     */
    public AuthResponse(String accessToken, Optional<String> refreshToken, long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.account = null;
    }

    /**
     * Set account details (password hash will be nullified for security)
     *
     * @param account The account to set (password hash will be nullified)
     */
    public void setAccount(Account account) {
        if (account != null) {
            account.setPasswordHash(null);
        }
        this.account = account;
    }
}
