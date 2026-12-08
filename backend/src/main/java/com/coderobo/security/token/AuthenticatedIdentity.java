package com.coderobo.security.token;

public record AuthenticatedIdentity(String subject, String email, String displayName) {
}
