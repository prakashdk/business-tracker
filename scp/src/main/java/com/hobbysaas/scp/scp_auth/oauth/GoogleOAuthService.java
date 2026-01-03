package com.hobbysaas.scp.scp_auth.oauth;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hobbysaas.scp.scp_auth.dtos.AuthIdentity;
import com.hobbysaas.scp.scp_auth.requests.GoogleAuthRequest;
import com.hobbysaas.scp.scp_tenant.exceptions.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service("google")
public class GoogleOAuthService implements IOAuthService<GoogleAuthRequest> {

    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthIdentity verify(GoogleAuthRequest request) {
        log.debug("Verifying Google OAuth token");

        // Extract and validate ID token
        String idToken = request.getOauthToken();
        if (idToken == null || idToken.isBlank()) {
            log.warn("Google OAuth verification failed - idToken is empty");
            throw new ValidationException("Google ID token is required");
        }

        // TODO: Call Google's tokeninfo endpoint or use JWT library to verify token
        // Example: GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(...)
        // GoogleIdToken idTokenObj = verifier.verify(idToken);
        // For now, return the email from request (should be verified by Google OAuth flow)
        String email = "";
        if (email == null || email.isBlank()) {
            log.warn("Google OAuth verification failed - email not provided in verified token");
            throw new ValidationException("Email not available in Google token");
        }

        log.info("Google OAuth verified successfully: {}", email);

        String randomPassword = UUID.randomUUID().toString();
        
        return new AuthIdentity(
                email.toLowerCase().trim(),
                passwordEncoder.encode(randomPassword)
        );
    }

    /**
     * Verifies Google ID token (placeholder for actual implementation) This
     * should use Google's official libraries: -
     * com.google.auth:auth-library-oauth2-http -
     * com.google.oauth-client:google-oauth-client
     *
     * @param idToken the JWT token from Google
     * @return true if valid, false otherwise
     */
    private boolean verifyGoogleToken(String idToken) {
        // TODO: Implement actual Google token verification
        // This is a placeholder that should be replaced with proper verification
        log.warn("Google token verification not fully implemented");
        return !idToken.isBlank();
    }
}
