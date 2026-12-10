package com.coderobo.account.accessrequest.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.account.accessrequest.entity.AccessRequest;

import jakarta.validation.constraints.Size;

public final class AccessRequestDtos {

	private AccessRequestDtos() {
	}

	public record CreateRequest(@Size(max = 2000) String message) {
	}

	public record Response(
			UUID id,
			UUID projectId,
			UUID requesterUserId,
			String message,
			String status,
			UUID resolvedBy,
			Instant resolvedAt,
			Instant createdAt) {

		public static Response from(AccessRequest request) {
			return new Response(request.getId(), request.getProjectId(), request.getRequesterUserId(), request.getMessage(),
					request.getStatus().name(), request.getResolvedBy(), request.getResolvedAt(), request.getCreatedAt());
		}
	}

}
