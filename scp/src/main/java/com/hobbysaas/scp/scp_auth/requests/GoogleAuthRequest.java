package com.hobbysaas.scp.scp_auth.requests;

import lombok.Getter;

@Getter
public class GoogleAuthRequest extends AuthRequest {

    private final String oauthToken;

    public GoogleAuthRequest(String oauthToken) {
        super("google");
        this.oauthToken = oauthToken;
    }
}
