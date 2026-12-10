package com.coderobo.account.invitation.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.account.invitation.entity.Invitation;
import com.coderobo.account.membership.entity.ProjectRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class InvitationDtos {

	private InvitationDtos() {
	}

	public record CreateRequest(@NotBlank @Email String email, @NotNull ProjectRole role) {
	}

	public record Created(
			UUID id,
			UUID projectId,
			String email,
			String role,
			String status,
			Instant expiresAt,
			String token) {
	}

	public record Preview(UUID id, UUID projectId, String email, String role, String status, Instant expiresAt) {

		public static Preview from(Invitation invitation) {
			return new Preview(invitation.getId(), invitation.getProjectId(), invitation.getEmail(), invitation.getRole().name(),
					invitation.getStatus().name(), invitation.getExpiresAt());
		}
	}

	public record Accepted(UUID invitationId, UUID projectId, UUID userId, String role, String status) {
	}

}
