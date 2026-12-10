package com.coderobo.integration.mcp.tools;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.exception.ApiException;
import com.coderobo.delivery.editor.dto.EditorDtos.Content;
import com.coderobo.delivery.editor.service.EditorService;
import com.coderobo.delivery.execution.dto.ExecutionDtos.Response;
import com.coderobo.delivery.execution.dto.ExecutionDtos.StartRequest;
import com.coderobo.delivery.execution.service.ExecutionService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class DevelopmentMcpTools implements McpToolSource {

	private final ExecutionService executions;
	private final EditorService editor;

	public DevelopmentMcpTools(ExecutionService executions, EditorService editor) {
		this.executions = executions;
		this.editor = editor;
	}

	@Override
	public List<McpToolDefinition> definitions() {
		return List.of(createBranch(), readFile(), modifyFile(), runTests(), results());
	}

	private McpToolDefinition createBranch() {
		return new McpToolDefinition("create_working_branch", McpToolGroup.DEVELOPMENT,
				"Opens an isolated execution and working branch for an approved plan. It does not touch production or main.",
				Schema.object(List.of("planId", "repositoryId"), Schema.properties(
						Schema.uuid("planId", "Approved plan id."),
						Schema.uuid("repositoryId", "Connected repository id."))),
				arguments -> {
					Response execution = executions.start(Arguments.requiredUuid(arguments, "planId"),
							new StartRequest(Arguments.requiredUuid(arguments, "repositoryId")));
					return new ToolOutcome(executions.projectId(execution.id()), execution.id(), execution);
				});
	}

	private McpToolDefinition readFile() {
		return new McpToolDefinition("read_file", McpToolGroup.DEVELOPMENT,
				"Reads a file inside an approved execution workspace.",
				Schema.object(List.of("executionId", "path"), Schema.properties(
						Schema.uuid("executionId", "Execution id."),
						Schema.prop("path", "string", "Workspace-relative path."))),
				arguments -> {
					UUID executionId = Arguments.requiredUuid(arguments, "executionId");
					executions.requireApprovedExecution(executionId);
					Content content = editor.content(executionId, Arguments.requiredText(arguments, "path", 512));
					return new ToolOutcome(executions.projectId(executionId), executionId, content);
				});
	}

	private McpToolDefinition modifyFile() {
		return new McpToolDefinition("modify_file", McpToolGroup.DEVELOPMENT,
				"Writes a file inside an approved execution workspace. Developer edits are kept and cannot be overwritten from this tool.",
				Schema.object(List.of("executionId", "path", "content"), Schema.properties(
						Schema.uuid("executionId", "Execution id."),
						Schema.prop("path", "string", "Workspace-relative path."),
						Schema.prop("content", "string", "Replacement file contents."))),
				arguments -> {
					if (arguments != null && arguments.path("overwriteDeveloperEdits").asBoolean(false)) {
						throw new ApiException(HttpStatus.CONFLICT, "DEVELOPER_EDIT_PROTECTED",
								"A developer edit cannot be overwritten without explicit approval.");
					}
					UUID executionId = Arguments.requiredUuid(arguments, "executionId");
					executions.requireApprovedExecution(executionId);
					String path = Arguments.requiredText(arguments, "path", 512);
					String content = Arguments.requiredText(arguments, "content", 100000);
					Content saved = editor.writeFromAgent(executionId, path, content, false);
					return new ToolOutcome(executions.projectId(executionId), executionId,
							new FileWrite(saved.path(), saved.developerEdited(), saved.content().length()));
				});
	}

	private McpToolDefinition runTests() {
		return new McpToolDefinition("run_tests", McpToolGroup.DEVELOPMENT,
				"Records that tests were requested. It does not run host commands and does not report a pass until the sandbox returns a result.",
				Schema.object(List.of("executionId"), Schema.properties(Schema.uuid("executionId", "Execution id."))),
				arguments -> {
					UUID executionId = Arguments.requiredUuid(arguments, "executionId");
					executions.recordAgentNote(executionId, "Test run requested. No sandbox result is available.");
					return new ToolOutcome(executions.projectId(executionId), executionId,
							new TestRun(executionId, false, "NOT_RUN",
									"Tests were not run. The isolated workspace has not reported a result."));
				});
	}

	private McpToolDefinition results() {
		return new McpToolDefinition("get_execution_results", McpToolGroup.DEVELOPMENT,
				"Returns the execution status and stored logs for an approved plan.",
				Schema.object(List.of("executionId"), Schema.properties(Schema.uuid("executionId", "Execution id."))),
				arguments -> {
					UUID executionId = Arguments.requiredUuid(arguments, "executionId");
					executions.requireApprovedExecution(executionId);
					return new ToolOutcome(executions.projectId(executionId), executionId, new ExecutionResults(
							executions.get(executionId), executions.logs(executionId, 0, 50).getContent()));
				});
	}

	public record FileWrite(String path, boolean developerEdited, int characters) {
	}

	public record TestRun(UUID executionId, boolean executed, String status, String message) {
	}

	public record ExecutionResults(Response execution, List<?> logs) {
	}

}
