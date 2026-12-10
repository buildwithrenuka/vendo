package com.coderobo.integration.github.app;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class GithubAppDtos {

	private GithubAppDtos() {
	}

	public record InstallUrl(String url) {
	}

	public record CompleteRequest(@NotNull Long installationId, @NotBlank String state) {
	}

	public record InstallationResponse(
			UUID id,
			UUID projectId,
			long installationId,
			String accountLogin,
			String accountType,
			Instant createdAt,
			Map<String, String> permissions,
			List<String> missingPermissions) {
	}

	public record AvailableRepository(long id, String owner, String name, String defaultBranch, boolean isPrivate,
			long installationId) {
	}

	public record RepositoryStatus(boolean accessible, String defaultBranch, Long installationId,
			Map<String, String> permissions, List<String> missingPermissions) {
	}

}
