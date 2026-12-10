package com.coderobo.account.membership.dto;

import java.time.Instant;
import java.util.UUID;

public record MemberResponse(
		UUID id,
		UUID userId,
		String displayName,
		String email,
		String role,
		String status,
		Instant createdAt) {
}
