package com.coderobo.integration.repository.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.integration.repository.entity.RepositoryConnection;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class RepositoryDtos {

	private RepositoryDtos() {
	}

	public record ConnectRequest(
			@Size(max = 32) String provider,
			@Size(max = 255) String externalRepositoryId,
			@NotBlank @Size(max = 255) String owner,
			@NotBlank @Size(max = 255) String repositoryName,
			@Size(max = 255) String defaultBranch,
			@Size(max = 255) String installationReference) {
	}

	public record Response(
			UUID id,
			UUID projectId,
			String provider,
			String externalRepositoryId,
			String owner,
			String repositoryName,
			String defaultBranch,
			String installationReference,
			String connectionStatus,
			Instant createdAt,
			Instant updatedAt) {

		public static Response from(RepositoryConnection connection) {
			return new Response(connection.getId(), connection.getProjectId(), connection.getProvider(),
					connection.getExternalRepositoryId(), connection.getOwner(), connection.getRepositoryName(),
					connection.getDefaultBranch(), connection.getInstallationReference(),
					connection.getConnectionStatus().name(), connection.getCreatedAt(), connection.getUpdatedAt());
		}
	}

}
