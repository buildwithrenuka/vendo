package com.coderobo.security.token;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.coderobo.common.exception.ApiException;
import com.coderobo.security.config.InternalTokenProperties;

import org.springframework.boot.json.JsonParserFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class InternalTokenService {

	private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
	private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
	private static final long CLOCK_SKEW_SECONDS = 60;

	private final InternalTokenProperties properties;

	public InternalTokenService(InternalTokenProperties properties) {
		if (properties.secret() == null || properties.secret().length() < 32) {
			throw new IllegalStateException("Internal token secret must be at least 32 characters.");
		}
		this.properties = properties;
	}

	public String issue(String subject, String email, String displayName) {
		long issuedAt = Instant.now().getEpochSecond();
		long expiresAt = issuedAt + properties.maxLifetimeSeconds();
		String payload = "{"
				+ "\"iss\":\"" + escape(properties.issuer()) + "\","
				+ "\"aud\":\"" + escape(properties.audience()) + "\","
				+ "\"sub\":\"" + escape(subject) + "\","
				+ "\"email\":\"" + escape(email) + "\","
				+ "\"name\":\"" + escape(displayName) + "\","
				+ "\"iat\":" + issuedAt + ","
				+ "\"exp\":" + expiresAt
				+ "}";
		return sign(payload);
	}

	public AuthenticatedIdentity verify(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			throw unauthenticated();
		}
		String signingInput = parts[0] + "." + parts[1];
		byte[] expected = hmac(signingInput);
		byte[] actual;
		try {
			actual = DECODER.decode(parts[2]);
		}
		catch (IllegalArgumentException exception) {
			throw unauthenticated();
		}
		if (!MessageDigest.isEqual(expected, actual)) {
			throw unauthenticated();
		}
		Map<String, Object> claims;
		try {
			claims = JsonParserFactory.getJsonParser().parseMap(new String(DECODER.decode(parts[1]), StandardCharsets.UTF_8));
		}
		catch (RuntimeException exception) {
			throw unauthenticated();
		}
		if (!properties.issuer().equals(claims.get("iss")) || !properties.audience().equals(claims.get("aud"))) {
			throw unauthenticated();
		}
		long issuedAt = number(claims.get("iat"));
		long expiresAt = number(claims.get("exp"));
		long now = Instant.now().getEpochSecond();
		if (issuedAt > now + CLOCK_SKEW_SECONDS || expiresAt + CLOCK_SKEW_SECONDS < now) {
			throw unauthenticated();
		}
		if (expiresAt - issuedAt > properties.maxLifetimeSeconds()) {
			throw unauthenticated();
		}
		String subject = text(claims.get("sub"));
		String email = text(claims.get("email"));
		if (subject.isBlank() || email.isBlank()) {
			throw unauthenticated();
		}
		String name = text(claims.get("name"));
		if (name.isBlank()) {
			name = email;
		}
		return new AuthenticatedIdentity(subject, email, name);
	}

	private String sign(String payloadJson) {
		String header = ENCODER.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
		String payload = ENCODER.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
		String signingInput = header + "." + payload;
		return signingInput + "." + ENCODER.encodeToString(hmac(signingInput));
	}

	private byte[] hmac(String signingInput) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
		}
		catch (Exception exception) {
			throw new IllegalStateException("Could not sign internal token.", exception);
		}
	}

	private static long number(Object value) {
		if (value instanceof Number number) {
			return number.longValue();
		}
		throw unauthenticated();
	}

	private static String text(Object value) {
		return value == null ? "" : value.toString().trim();
	}

	private static String escape(String value) {
		return value.replace("\\", "\\\\").replace("\"", "\\\"");
	}

	private static ApiException unauthenticated() {
		return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Authentication is required.");
	}

}
