package com.coderobo.integration.mcp.tools;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.exception.ApiException;
import com.coderobo.delivery.editor.dto.EditorDtos.Content;
import com.coderobo.delivery.editor.service.EditorService;
import com.coderobo.delivery.execution.entity.AiExecution;
import com.coderobo.delivery.execution.service.ExecutionService;
import com.coderobo.delivery.execution.service.ExecutionService.BranchView;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.integration.repository.dto.RepositoryDtos.Response;
import com.coderobo.integration.repository.entity.RepositoryConnection;
import com.coderobo.integration.repository.service.RepositoryConnectionService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RepositoryMcpTools implements McpToolSource {

	private final RepositoryConnectionService repositories;
	private final MembershipService memberships;
	private final ExecutionService executions;
	private final EditorService editor;

	public RepositoryMcpTools(RepositoryConnectionService repositories, MembershipService memberships,
			ExecutionService executions, EditorService editor) {
		this.repositories = repositories;
		this.memberships = memberships;
		this.executions = executions;
		this.editor = editor;
	}

	@Override
	public List<McpToolDefinition> definitions() {
		return List.of(list(), readFile(), inspect());
	}

	private McpToolDefinition list() {
		return new McpToolDefinition("list_connected_repositories", McpToolGroup.REPOSITORY,
				"Lists repositories connected to a project. Installation credentials are not included.",
				Schema.object(List.of("projectId"), Schema.properties(
						Schema.uuid("projectId", "Project id."),
						Schema.prop("page", "integer", "Zero-based page."),
						Schema.prop("size", "integer", "Page size, up to 50."))),
				arguments -> {
					UUID projectId = Arguments.requiredUuid(arguments, "projectId");
					var page = repositories.list(projectId, Arguments.page(arguments, "page"), Arguments.size(arguments));
					return new ToolOutcome(projectId, projectId, page.map(RepositoryView::from).getContent());
				});
	}

	private McpToolDefinition readFile() {
		return new McpToolDefinition("read_repository_file", McpToolGroup.REPOSITORY,
				"Reads a file from an approved execution workspace. It does not read production repository contents.",
				Schema.object(List.of("repositoryId", "path"), Schema.properties(
						Schema.uuid("repositoryId", "Connected repository id."),
						Schema.uuid("executionId", "Approved execution workspace. Required to read file contents."),
						Schema.prop("path", "string", "Workspace-relative path."))),
				arguments -> {
					UUID repositoryId = Arguments.requiredUuid(arguments, "repositoryId");
					RepositoryConnection connection = connected(repositoryId);
					UUID executionId = Arguments.optionalUuid(arguments, "executionId");
					if (executionId == null) {
						throw new ApiException(HttpStatus.CONFLICT, "REPOSITORY_CONTENT_UNAVAILABLE",
								"Repository file contents are available only inside an approved execution workspace.");
					}
					AiExecution execution = executions.requireApprovedExecution(executionId);
					if (!execution.getRepositoryId().equals(repositoryId)) {
						throw new ApiException(HttpStatus.CONFLICT, "REPOSITORY_NOT_IN_PROJECT",
								"That file is not in this repository workspace.");
					}
					Content content = editor.content(executionId, Arguments.requiredText(arguments, "path", 512));
					return new ToolOutcome(connection.getProjectId(), executionId, content);
				});
	}

	private McpToolDefinition inspect() {
		return new McpToolDefinition("inspect_repository", McpToolGroup.REPOSITORY,
				"Returns the default branch and working branches for a connected repository, plus changed paths in those workspaces.",
				Schema.object(List.of("repositoryId"), Schema.properties(Schema.uuid("repositoryId", "Connected repository id."))),
				arguments -> {
					UUID repositoryId = Arguments.requiredUuid(arguments, "repositoryId");
					Response repository = repositories.get(repositoryId);
					List<BranchChange> changes = executions.branches(repositoryId).stream().limit(10)
							.map(branch -> change(branch))
							.toList();
					return new ToolOutcome(repository.projectId(), repositoryId,
							new Inspection(RepositoryView.from(repository), changes));
				});
	}

	private BranchChange change(BranchView branch) {
		List<String> paths = editor.list(branch.executionId(), 0, 50).getContent().stream().map(entry -> entry.path()).toList();
		return new BranchChange(branch.executionId(), branch.branchName(), branch.status(), paths);
	}

	private RepositoryConnection connected(UUID repositoryId) {
		RepositoryConnection connection = repositories.requireConnected(repositoryId);
		memberships.requireProjectStaff(connection.getProjectId());
		return connection;
	}

	public record RepositoryView(UUID id, UUID projectId, String owner, String repositoryName, String defaultBranch,
			String connectionStatus) {

		static RepositoryView from(Response response) {
			return new RepositoryView(response.id(), response.projectId(), response.owner(), response.repositoryName(),
					response.defaultBranch(), response.connectionStatus());
		}
	}

	public record BranchChange(UUID executionId, String branchName, String status, List<String> paths) {
	}

	public record Inspection(RepositoryView repository, List<BranchChange> branches) {
	}

}
