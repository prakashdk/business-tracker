package com.hobbysaas.scp.scp_auth.requests;

import lombok.Getter;

@Getter
public class EmailAuthRequest extends AuthRequest {

    private final String email;
    private final String password;

    public EmailAuthRequest(String email, String password) {
        super("email");
        this.email = email;
        this.password = password;
    }
}
