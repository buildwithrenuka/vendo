package com.coderobo.integration.mcp.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class McpToolCatalog {

	private final Map<String, McpToolDefinition> tools;

	public McpToolCatalog(List<McpToolSource> sources) {
		Map<String, McpToolDefinition> registered = new LinkedHashMap<>();
		for (McpToolSource source : sources) {
			for (McpToolDefinition tool : source.definitions()) {
				if (tool.name().toLowerCase().contains("merge") || registered.putIfAbsent(tool.name(), tool) != null) {
					throw new IllegalStateException("MCP tool cannot be registered: " + tool.name());
				}
			}
		}
		this.tools = Map.copyOf(registered);
	}

	public List<McpToolDefinition> all() {
		return List.copyOf(tools.values());
	}

	public McpToolDefinition find(String name) {
		return tools.get(name);
	}

}
