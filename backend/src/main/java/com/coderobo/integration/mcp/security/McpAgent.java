package com.coderobo.integration.mcp.security;

import java.util.Set;

import com.coderobo.common.exception.ApiException;

import org.springframework.http.HttpStatus;

public enum McpAgent {

	FEEDBACK_TRIAGE("create_feedback", "get_feedback", "update_feedback_status"),
	IMPLEMENTATION_PLANNING("list_connected_repositories", "read_repository_file", "inspect_repository",
			"create_implementation_plan", "get_implementation_plan", "update_plan_status"),
	CODE_IMPLEMENTATION("create_working_branch", "read_file", "modify_file", "run_tests", "get_execution_results",
			"create_pull_request"),
	CODE_REVIEW("get_pull_request", "get_review", "get_deployment_status", "get_deployment_history", "get_deployment_details");

	private final Set<String> tools;

	McpAgent(String... tools) {
		this.tools = Set.of(tools);
	}

	public boolean permits(String tool) {
		return tools.contains(tool);
	}

	public static McpAgent parse(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "X-CodeRobo-Agent is required.");
		}
		try {
			return McpAgent.valueOf(raw.trim());
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "X-CodeRobo-Agent is not a CodeRobo agent.");
		}
	}

}
