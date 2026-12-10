package com.coderobo.integration.github.app;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.coderobo.security.config.InternalTokenProperties;

import org.springframework.stereotype.Component;

/**
 * Signs the "state" value that travels through GitHub's install page and back, so the callback can be tied to the
 * project and the person who started the install.
 */
@Component
public class GithubInstallState {

	private static final Duration LIFETIME = Duration.ofMinutes(30);

	private final InternalTokenProperties properties;

	public GithubInstallState(InternalTokenProperties properties) {
		this.properties = properties;
	}

	public record Payload(UUID projectId, UUID userId) {
	}

	public String issue(UUID projectId, UUID userId) {
		String body = projectId + ":" + userId + ":" + Instant.now().plus(LIFETIME).getEpochSecond();
		return encode(body) + "." + encode(sign(body));
	}

	public Optional<Payload> verify(String state) {
		try {
			String[] parts = state.split("\\.");
			if (parts.length != 2) {
				return Optional.empty();
			}
			String body = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
			byte[] expected = sign(body).getBytes(StandardCharsets.UTF_8);
			byte[] actual = Base64.getUrlDecoder().decode(parts[1]);
			if (!MessageDigest.isEqual(expected, actual)) {
				return Optional.empty();
			}
			String[] fields = body.split(":");
			if (fields.length != 3 || Instant.ofEpochSecond(Long.parseLong(fields[2])).isBefore(Instant.now())) {
				return Optional.empty();
			}
			return Optional.of(new Payload(UUID.fromString(fields[0]), UUID.fromString(fields[1])));
		}
		catch (RuntimeException exception) {
			return Optional.empty();
		}
	}

	private String sign(String body) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(("github-install-state:" + properties.secret()).getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
		}
		catch (Exception exception) {
			throw new IllegalStateException("Could not sign the install state.");
		}
	}

	private static String encode(String value) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

}
