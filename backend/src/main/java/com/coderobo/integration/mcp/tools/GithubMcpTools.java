package com.coderobo.integration.mcp.tools;

import java.util.List;
import java.util.UUID;

import com.coderobo.delivery.execution.service.ExecutionService;
import com.coderobo.delivery.pullrequest.service.PullRequestService;
import com.coderobo.integration.repository.service.RepositoryConnectionService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class GithubMcpTools implements McpToolSource {

	private final ExecutionService executions;
	private final RepositoryConnectionService repositories;
	private final PullRequestService pullRequests;

	public GithubMcpTools(ExecutionService executions, RepositoryConnectionService repositories, PullRequestService pullRequests) {
		this.executions = executions;
		this.repositories = repositories;
		this.pullRequests = pullRequests;
	}

	@Override
	public List<McpToolDefinition> definitions() {
		return List.of(createPullRequest(), getPullRequest(), getReview());
	}

	private McpToolDefinition createPullRequest() {
		return new McpToolDefinition("create_pull_request", McpToolGroup.GITHUB,
				"Checks that an approved execution can be proposed. It does not open a pull request until GitHub confirms it, and it never merges.",
				Schema.object(List.of("executionId", "title"), Schema.properties(
						Schema.uuid("executionId", "Approved execution id."),
						Schema.prop("title", "string", "Proposed pull request title."),
						Schema.prop("summary", "string", "Change summary for the developer."))),
				arguments -> {
					UUID executionId = Arguments.requiredUuid(arguments, "executionId");
					Arguments.requiredText(arguments, "title", 255);
					var execution = executions.requireApprovedExecution(executionId);
					var connection = repositories.requireConnected(execution.getRepositoryId());
					throw new McpCallException(HttpStatus.CONFLICT, "GITHUB_APP_NOT_CONFIGURED",
							"CodeRobo does not open a pull request until GitHub confirms it, and it never merges.",
							connection.getProjectId(), executionId);
				});
	}

	private McpToolDefinition getPullRequest() {
		return new McpToolDefinition("get_pull_request", McpToolGroup.GITHUB,
				"Returns a pull request that was synced from GitHub.",
				Schema.object(List.of("pullRequestId"), Schema.properties(Schema.uuid("pullRequestId", "Pull request id."))),
				arguments -> {
					var pullRequest = pullRequests.get(Arguments.requiredUuid(arguments, "pullRequestId"));
					return new ToolOutcome(pullRequest.projectId(), pullRequest.id(), pullRequest);
				});
	}

	private McpToolDefinition getReview() {
		return new McpToolDefinition("get_review", McpToolGroup.GITHUB,
				"Returns stored review findings for a pull request. Findings do not replace human review.",
				Schema.object(List.of("pullRequestId"), Schema.properties(Schema.uuid("pullRequestId", "Pull request id."))),
				arguments -> {
					UUID pullRequestId = Arguments.requiredUuid(arguments, "pullRequestId");
					var pullRequest = pullRequests.get(pullRequestId);
					var findings = pullRequests.reviews(pullRequestId, Arguments.page(arguments, "page"), Arguments.size(arguments));
					return new ToolOutcome(pullRequest.projectId(), pullRequestId, findings.getContent());
				});
	}

}
