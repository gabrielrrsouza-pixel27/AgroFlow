package com.agroflow.seguranca;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class Titular {
    private Titular() {}
    public static long daConta(Authentication auth) {
        return Long.parseLong(((JwtAuthenticationToken) auth).getToken().getClaimAsString("titular"));
    }
}
