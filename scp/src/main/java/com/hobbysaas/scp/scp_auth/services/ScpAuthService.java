package com.hobbysaas.scp.scp_auth.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.common.lookups.AuthProviderLookup;
import com.hobbysaas.scp.scp_account.entities.Account;
import com.hobbysaas.scp.scp_account.services.AccountService;
import com.hobbysaas.scp.scp_auth.dtos.AuthIdentity;
import com.hobbysaas.scp.scp_auth.helpers.JwtService;
import com.hobbysaas.scp.scp_auth.oauth.IOAuthService;
import com.hobbysaas.scp.scp_auth.oauth.OAuthServiceFactory;
import com.hobbysaas.scp.scp_auth.requests.AuthRequest;
import com.hobbysaas.scp.scp_auth.responses.AuthResponse;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ScpAuthService {

    private final AccountService accountService;
    private final OAuthServiceFactory<AuthRequest> oauthServiceFactory;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;


    /**
     * Signup: Create new account using OAuth provider verification
     *
     * @param authRequest Authentication request with provider details
     * @return Created account details
     * @throws ValidationException if signup fails or account already exists
     */
    public AuthResponse signup(AuthRequest authRequest) {
        log.info("Signup request received for provider: {}", authRequest.getProvider());
        
        validateAuthRequest(authRequest);
        
        // Verify credentials and extract email
        AuthIdentity identity = verifyEmailViaOAuth(authRequest);
        log.debug("Email verified during signup: {}", identity.getEmail());
        
        // Check if account already exists
        try {
            accountService.getAccountByEmail(identity.getEmail());
            log.warn("Signup failed - account already exists for email: {}", identity.getEmail());
            throw new ValidationException("Account already exists for this email");
        } catch (Exception ex) {
            if (ex instanceof ValidationException && ex.getMessage().contains("already exists")) {
                throw ex;
            }
            // Account not found (expected) - continue with signup
            log.debug("Account not found, proceeding with signup");
        }
        
        Account.AuthProvider authProvider = AuthProviderLookup.getByString(authRequest.getProvider());

        // Create account using verified email
        Account account = accountService.createAccount(
            identity.getEmail(),
            identity.getEncodedPassword(),
            authProvider
        );
        
        log.info("Account created successfully during signup: {}", account.getId());
        
        return generateAuthResponse(account);
    }

    /**
     * Login: Authenticate user using OAuth provider verification
     *
     * @param authRequest Authentication request with provider details
     * @return Authenticated account details
     * @throws ValidationException if login fails or account doesn't exist
     */
    public AuthResponse login(AuthRequest authRequest) {
        log.info("Login request received for provider: {}", authRequest.getProvider());
        
        validateAuthRequest(authRequest);
        
        // Verify credentials and extract email
        AuthIdentity verifiedIdentity = verifyEmailViaOAuth(authRequest);
        log.debug("Email verified during login: {}", verifiedIdentity.getEmail());
        
        // Load account by email - if not found, throw error
        Account account;
        try {
            account = accountService.getAccountByEmail(verifiedIdentity.getEmail());
        } catch (Exception ex) {
            log.warn("Login failed - account not found for email: {}", verifiedIdentity.getEmail());
            throw new ValidationException("Invalid email or password");
        }
        
        // For email provider, verify password equality
        Account.AuthProvider authProvider = AuthProviderLookup.getByString(authRequest.getProvider());
        if (authProvider == Account.AuthProvider.EMAIL) {
            if (!passwordEncoder.matches(verifiedIdentity.getEncodedPassword(), account.getPasswordHash())) {
                log.warn("Login failed - invalid password for email: {}", verifiedIdentity.getEmail());
                throw new ValidationException("Invalid email or password");
            }
            log.debug("Email password verified successfully");
        } else {
            log.debug("OAuth provider login (no password verification needed): {}", authProvider);
        }
        
        // Update last login
        accountService.updateLastLogin(account.getId());
        
        log.info("Account authenticated successfully during login: {}", account.getId());
        
        return generateAuthResponse(account);
    }

    /**
     * Verify email using appropriate OAuth service
     */
    private AuthIdentity verifyEmailViaOAuth(AuthRequest authRequest) {
        Account.AuthProvider authProvider = AuthProviderLookup.getByString(authRequest.getProvider());
        IOAuthService oauthService = oauthServiceFactory.getService(authProvider);
        
        return oauthService.verify(authRequest);
    }

    private AuthResponse generateAuthResponse(Account account) {

        String token=jwtService.generateAccessToken(
            account.getId().toString(),
            account.getEmail()
        );

        AuthResponse response = new AuthResponse(
            token,
            null,
            jwtService.getAccessTokenExpirySeconds()
        );

        response.setAccount(account);

        return response;
    }

    /**
     * Validate authentication request
     */
    private void validateAuthRequest(AuthRequest authRequest) {
        if (authRequest == null) {
            throw new ValidationException("Authentication request cannot be null");
        }

        if (authRequest.getProvider() == null) {
            throw new ValidationException("Authentication provider is required");
        }

        // Provider-specific validation
        // switch (authRequest.getProvider()) {
        //     case "email":
        //         if (authRequest.getEmail() == null || authRequest.getEmail().isBlank()) {
        //             throw new ValidationException("Email is required for email authentication");
        //         }
        //         break;
        //     case "google":
        //         if (authRequest.getIdToken() == null || authRequest.getIdToken().isBlank()) {
        //             throw new ValidationException("Google ID token is required for Google authentication");
        //         }
        //         break;
        // }
    }
}
