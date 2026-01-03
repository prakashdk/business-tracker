package com.hobbysaas.scp.scp_auth.oauth;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.hobbysaas.scp.scp_account.entities.Account;
import com.hobbysaas.scp.scp_auth.requests.AuthRequest;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Component
public class OAuthServiceFactory<T extends AuthRequest> {

    private final Map<Account.AuthProvider, IOAuthService<T>> oauthServices;
    /**
     * Get OAuth service for the specified provider
     *
     * @param provider Authentication provider type
     * @return Appropriate OAuth service implementation
     * @throws ValidationException if provider is unsupported
     */
    public IOAuthService<T> getService(Account.AuthProvider provider) {
        IOAuthService<T> service = this.oauthServices.get(provider);
        if (service == null) {
            log.error("OAuth service not found for provider: {}", provider);
            throw new ValidationException("Unsupported authentication provider: " + provider);
        }
        log.debug("Returning OAuth service for provider: {}", provider);
        return service;
    }

    /**
     * Check if provider is supported
     *
     * @param provider Authentication provider type
     * @return true if provider is supported
     */
    public boolean isSupported(Account.AuthProvider provider) {
        return oauthServices.containsKey(provider);
    }
}
