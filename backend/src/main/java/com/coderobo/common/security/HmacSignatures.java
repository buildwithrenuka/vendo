package com.coderobo.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.coderobo.common.exception.ApiException;

import org.springframework.http.HttpStatus;

public final class HmacSignatures {

	private HmacSignatures() {
	}

	public static void requireSha256(String secret, byte[] body, String header) {
		if (header == null || !header.startsWith("sha256=") || header.length() != "sha256=".length() + 64) {
			throw invalid();
		}
		byte[] actual;
		try {
			actual = HexFormat.of().parseHex(header.substring("sha256=".length()));
		}
		catch (IllegalArgumentException exception) {
			throw invalid();
		}
		if (!MessageDigest.isEqual(hmac(secret, body), actual)) {
			throw invalid();
		}
	}

	private static byte[] hmac(String secret, byte[] body) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			return mac.doFinal(body);
		}
		catch (Exception exception) {
			throw new IllegalStateException("Could not verify webhook signature.", exception);
		}
	}

	private static ApiException invalid() {
		return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_WEBHOOK_SIGNATURE", "Webhook signature is invalid.");
	}

}
