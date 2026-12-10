package com.coderobo.integration.mcp.tools;

import java.util.Map;

import tools.jackson.databind.JsonNode;

public record McpToolDefinition(String name, McpToolGroup group, String description, Map<String, Object> inputSchema,
		ToolCall call) {

	@FunctionalInterface
	public interface ToolCall {
		ToolOutcome invoke(JsonNode arguments);
	}

}
