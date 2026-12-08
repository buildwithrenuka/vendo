package com.coderobo.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "coderobo.webhooks")
public record WebhookProperties(String githubSecret, String deploymentSecret) {

	public WebhookProperties {
		requireSecret("GitHub", githubSecret);
		requireSecret("Deployment", deploymentSecret);
	}

	private static void requireSecret(String name, String secret) {
		if (secret == null || secret.length() < 32) {
			throw new IllegalStateException(name + " webhook secret must be at least 32 characters.");
		}
	}

}
