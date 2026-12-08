package com.coderobo.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "coderobo.security.internal-token")
public record InternalTokenProperties(
		String issuer,
		String audience,
		String secret,
		long maxLifetimeSeconds) {
}
