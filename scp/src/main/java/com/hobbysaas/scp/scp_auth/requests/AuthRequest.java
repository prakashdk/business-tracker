package com.hobbysaas.scp.scp_auth.requests;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import lombok.Getter;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "provider"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = EmailAuthRequest.class, name = "email"),
    @JsonSubTypes.Type(value = GoogleAuthRequest.class, name = "google")
})
@Getter
public class AuthRequest {

    private final String provider;

    protected AuthRequest(String provider) {
        this.provider = provider;
    }
}
