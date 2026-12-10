package com.coderobo.integration.mcp.security;

import java.util.Locale;
import java.util.UUID;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class McpToolGuard {

	private final MembershipService memberships;
	private final ProjectService projects;
	private final AuditService audit;

	public McpToolGuard(MembershipService memberships, ProjectService projects, AuditService audit) {
		this.memberships = memberships;
		this.projects = projects;
		this.audit = audit;
	}

	public void requireStaffCaller() {
		memberships.requireAnyProjectStaff();
	}

	public void requirePermitted(McpAgent agent, String tool) {
		if (!agent.permits(tool)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "TOOL_NOT_PERMITTED", "This agent cannot call that tool.");
		}
	}

	public void audit(McpAgent agent, String tool, UUID projectId, UUID resourceId, String result) {
		UUID workspaceId = projectId == null ? null : projects.requireExisting(projectId).getWorkspaceId();
		String action = action(tool);
		audit.record(memberships.currentProfile().getId(), workspaceId, projectId, action, "MCP_TOOL", resourceId, result,
				agent.name());
	}

	private static String action(String tool) {
		if (tool == null || !tool.matches("[a-z0-9_]{1,40}")) {
			return "MCP_UNKNOWN";
		}
		return "MCP_" + tool.toUpperCase(Locale.ROOT);
	}

}
