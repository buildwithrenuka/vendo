package com.coderobo.integration.mcp.server;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.coderobo.common.exception.ApiException;
import com.coderobo.integration.mcp.security.McpAgent;
import com.coderobo.integration.mcp.security.McpToolGuard;
import com.coderobo.integration.mcp.tools.Arguments;
import com.coderobo.integration.mcp.tools.McpCallException;
import com.coderobo.integration.mcp.tools.McpToolCatalog;
import com.coderobo.integration.mcp.tools.McpToolDefinition;
import com.coderobo.integration.mcp.tools.ToolOutcome;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class McpServer {

	private final ObjectMapper mapper;
	private final McpToolCatalog catalog;
	private final McpToolGuard guard;

	public McpServer(ObjectMapper mapper, McpToolCatalog catalog, McpToolGuard guard) {
		this.mapper = mapper;
		this.catalog = catalog;
		this.guard = guard;
	}

	public ResponseEntity<JsonNode> handle(JsonNode body, String agentHeader) {
		guard.requireStaffCaller();
		if (body == null || !body.isObject()) {
			return json(error(null, -32600, "Invalid Request."));
		}
		String method = text(body.get("method"));
		JsonNode id = body.get("id");
		if (method != null && method.startsWith("notifications/")) {
			return ResponseEntity.accepted().build();
		}
		if (method == null || id == null || id.isNull() || !"2.0".equals(text(body.get("jsonrpc")))) {
			return json(error(id, -32600, "Invalid Request."));
		}
		return switch (method) {
			case "initialize" -> json(result(id, initialize()));
			case "tools/list" -> json(result(id, list(McpAgent.parse(agentHeader))));
			case "tools/call" -> json(call(id, McpAgent.parse(agentHeader), body.path("params")));
			default -> json(error(id, -32601, "Method not found."));
		};
	}

	private Map<String, Object> initialize() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("protocolVersion", "2025-06-18");
		body.put("capabilities", Map.of("tools", Map.of("listChanged", false)));
		body.put("serverInfo", Map.of("name", "coderobo", "version", "1.0.0"));
		body.put("instructions",
				"Use only the tools listed for this agent. Do not approve plans, merge pull requests, or mark a deployment successful.");
		return body;
	}

	private Map<String, Object> list(McpAgent agent) {
		var tools = catalog.all().stream()
				.filter(tool -> agent.permits(tool.name()))
				.map(tool -> Map.of("name", tool.name(), "description", tool.description(), "inputSchema", tool.inputSchema()))
				.toList();
		return Map.of("tools", tools);
	}

	private ObjectNode call(JsonNode id, McpAgent agent, JsonNode params) {
		String name = text(params.get("name"));
		if (name == null) {
			return error(id, -32602, "Tool name is required.");
		}
		JsonNode arguments = params.path("arguments");
		if (arguments.isMissingNode() || arguments.isNull()) {
			arguments = mapper.createObjectNode();
		}
		if (!arguments.isObject()) {
			return error(id, -32602, "Tool arguments must be an object.");
		}
		McpToolDefinition tool = catalog.find(name);
		try {
			if (tool == null) {
				throw new ApiException(HttpStatus.NOT_FOUND, "TOOL_NOT_FOUND", "That tool is not available.");
			}
			guard.requirePermitted(agent, name);
			ToolOutcome outcome = tool.call().invoke(arguments);
			guard.audit(agent, name, outcome.projectId(), outcome.resourceId(), "SUCCESS");
			return result(id, toolResult(outcome.body(), false));
		}
		catch (ApiException exception) {
			UUID projectId = exception instanceof McpCallException call && call.projectId() != null ? call.projectId()
					: projectArgument(arguments);
			UUID resourceId = exception instanceof McpCallException call ? call.resourceId() : null;
			guard.audit(agent, name, projectId, resourceId, auditResult(exception));
			return result(id, toolResult(Map.of("code", exception.code(), "message", exception.getMessage()), true));
		}
	}

	private Map<String, Object> toolResult(Object body, boolean error) {
		JsonNode structured = mapper.valueToTree(body);
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("content", java.util.List.of(Map.of("type", "text", "text", structured.toString())));
		result.put("structuredContent", structured);
		result.put("isError", error);
		return result;
	}

	private UUID projectArgument(JsonNode arguments) {
		try {
			return Arguments.optionalUuid(arguments, "projectId");
		}
		catch (ApiException exception) {
			return null;
		}
	}

	private static String auditResult(ApiException exception) {
		int status = exception.status().value();
		if (status == 401 || status == 403) {
			return "DENIED";
		}
		return "FAILURE";
	}

	private ObjectNode result(JsonNode id, Object value) {
		ObjectNode response = mapper.createObjectNode();
		response.put("jsonrpc", "2.0");
		response.set("id", id == null ? mapper.nullNode() : id);
		response.set("result", mapper.valueToTree(value));
		return response;
	}

	private ObjectNode error(JsonNode id, int code, String message) {
		ObjectNode response = mapper.createObjectNode();
		response.put("jsonrpc", "2.0");
		response.set("id", id == null ? mapper.nullNode() : id);
		ObjectNode error = mapper.createObjectNode();
		error.put("code", code);
		error.put("message", message);
		response.set("error", error);
		return response;
	}

	private static ResponseEntity<JsonNode> json(JsonNode body) {
		return ResponseEntity.ok(body);
	}

	private static String text(JsonNode node) {
		if (node == null || node.isNull()) {
			return null;
		}
		String value = node.asText().trim();
		return value.isEmpty() ? null : value;
	}

}
