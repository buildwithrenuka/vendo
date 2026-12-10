package com.coderobo.account.workspace.dto;

import jakarta.validation.constraints.Size;

public record UpdateWorkspaceRequest(
		@Size(max = 80) String name,
		@Size(max = 80) String slug) {
}
