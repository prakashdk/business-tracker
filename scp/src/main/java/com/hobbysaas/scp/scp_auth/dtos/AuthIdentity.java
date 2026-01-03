package com.hobbysaas.scp.scp_auth.dtos;

import lombok.Value;

@Value
public class AuthIdentity {

    String email;
    String encodedPassword; // may be null
}
