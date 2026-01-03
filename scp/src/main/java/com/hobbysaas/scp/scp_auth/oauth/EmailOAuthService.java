package com.hobbysaas.scp.scp_auth.oauth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hobbysaas.scp.scp_auth.dtos.AuthIdentity;
import com.hobbysaas.scp.scp_auth.requests.EmailAuthRequest;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service("email")
public class EmailOAuthService implements IOAuthService<EmailAuthRequest> {

    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthIdentity verify(EmailAuthRequest request) {
        log.debug("Verifying email-based authentication");

        // Validate email format
        String email = request.getEmail();
        if (email == null || email.isBlank()) {
            log.warn("Email authentication failed - email is empty");
            throw new ValidationException("Email is required");
        }

        if (!isValidEmail(email)) {
            log.warn("Email authentication failed - invalid email format: {}", email);
            throw new ValidationException("Invalid email format");
        }

        log.info("Email verified successfully: {}", email);
        return new AuthIdentity(
                email.toLowerCase().trim(),
                encodePassword(request.getPassword())
        );
    }

    private String encodePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            // Generate a default password hash for OAuth-only accounts
            log.debug("No password provided, using OAuth-only account");
            return passwordEncoder.encode("oauth-" + System.nanoTime());
        }
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Validates email format using basic regex pattern
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
}
