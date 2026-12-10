package com.coderobo.integration.mcp.tools;

import java.util.UUID;

import com.coderobo.common.exception.ApiException;

import org.springframework.http.HttpStatus;

public class McpCallException extends ApiException {

	private final UUID projectId;
	private final UUID resourceId;

	public McpCallException(HttpStatus status, String code, String message, UUID projectId, UUID resourceId) {
		super(status, code, message);
		this.projectId = projectId;
		this.resourceId = resourceId;
	}

	public UUID projectId() {
		return projectId;
	}

	public UUID resourceId() {
		return resourceId;
	}

}
