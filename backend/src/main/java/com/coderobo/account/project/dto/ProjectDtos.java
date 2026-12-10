package com.coderobo.account.project.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.account.project.entity.Project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ProjectDtos {

	private ProjectDtos() {
	}

	public record CreateRequest(
			@NotBlank @Size(max = 120) String name,
			@Size(max = 4000) String description) {
	}

	public record UpdateRequest(
			@Size(max = 120) String name,
			@Size(max = 4000) String description) {
	}

	public record Response(
			UUID id,
			UUID workspaceId,
			String name,
			String description,
			String status,
			UUID createdBy,
			Instant createdAt,
			Instant updatedAt) {

		public static Response from(Project project) {
			return new Response(project.getId(), project.getWorkspaceId(), project.getName(), project.getDescription(),
					project.getStatus(), project.getCreatedBy(), project.getCreatedAt(), project.getUpdatedAt());
		}
	}

}
