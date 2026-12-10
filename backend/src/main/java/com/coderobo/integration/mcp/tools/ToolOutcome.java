package com.coderobo.integration.mcp.tools;

import java.util.UUID;

public record ToolOutcome(UUID projectId, UUID resourceId, Object body) {
}
