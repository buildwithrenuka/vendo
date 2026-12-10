package com.coderobo.integration.mcp.server;

import com.coderobo.integration.mcp.security.McpToolGuard;
import tools.jackson.databind.JsonNode;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mcp")
public class McpController {

	private final McpServer server;

	public McpController(McpServer server) {
		this.server = server;
	}

	@PostMapping
	public ResponseEntity<JsonNode> post(@RequestBody JsonNode body,
			@RequestHeader(value = "X-CodeRobo-Agent", required = false) String agent) {
		return server.handle(body, agent);
	}

}
