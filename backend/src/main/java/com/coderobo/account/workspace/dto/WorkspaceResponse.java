package com.coderobo.account.workspace.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.account.workspace.entity.Workspace;

public record WorkspaceResponse(
		UUID id,
		String name,
		String slug,
		UUID ownerUserId,
		Instant createdAt,
		Instant updatedAt) {

	public static WorkspaceResponse from(Workspace workspace) {
		return new WorkspaceResponse(
				workspace.getId(),
				workspace.getName(),
				workspace.getSlug(),
				workspace.getOwnerUserId(),
				workspace.getCreatedAt(),
				workspace.getUpdatedAt());
	}

}
