package com.hobbysaas.scp.scp_auth.oauth;

import com.hobbysaas.scp.scp_auth.dtos.AuthIdentity;
import com.hobbysaas.scp.scp_auth.requests.AuthRequest;

public interface IOAuthService<T extends AuthRequest> {

    /**
     * Verifies credentials and returns a trusted email identity.
     *
     * @param request authentication-specific request
     * @return verified email
     * @throws AuthenticationException if verification fails
     */
    AuthIdentity verify(T request);
}
