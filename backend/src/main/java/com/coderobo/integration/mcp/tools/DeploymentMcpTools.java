package com.coderobo.integration.mcp.tools;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.coderobo.delivery.deployment.dto.DeploymentResponse;
import com.coderobo.delivery.deployment.service.DeploymentService;
import com.coderobo.account.membership.service.MembershipService;

import org.springframework.stereotype.Component;

@Component
public class DeploymentMcpTools implements McpToolSource {

	private final DeploymentService deployments;
	private final MembershipService memberships;

	public DeploymentMcpTools(DeploymentService deployments, MembershipService memberships) {
		this.deployments = deployments;
		this.memberships = memberships;
	}

	@Override
	public List<McpToolDefinition> definitions() {
		return List.of(status(), history(), details());
	}

	private McpToolDefinition status() {
		return new McpToolDefinition("get_deployment_status", McpToolGroup.DEPLOYMENT,
				"Returns the latest deployment status stored from a verified CI/CD event. An empty history is NONE, not deployed.",
				Schema.object(List.of("projectId"), Schema.properties(Schema.uuid("projectId", "Project id."))),
				arguments -> {
					UUID projectId = Arguments.requiredUuid(arguments, "projectId");
					memberships.requireProjectStaff(projectId);
					List<DeploymentResponse> latest = deployments.list(projectId, 0, 1).getContent();
					if (latest.isEmpty()) {
						return new ToolOutcome(projectId, projectId, new DeploymentStatus("NONE", null, null));
					}
					DeploymentResponse deployment = latest.get(0);
					return new ToolOutcome(projectId, deployment.id(),
							new DeploymentStatus(deployment.status(), deployment.id(), deployment.deployedAt()));
				});
	}

	private McpToolDefinition history() {
		return new McpToolDefinition("get_deployment_history", McpToolGroup.DEPLOYMENT,
				"Lists deployment records created from verified CI/CD events.",
				Schema.object(List.of("projectId"), Schema.properties(
						Schema.uuid("projectId", "Project id."),
						Schema.prop("page", "integer", "Zero-based page."),
						Schema.prop("size", "integer", "Page size, up to 50."))),
				arguments -> {
					UUID projectId = Arguments.requiredUuid(arguments, "projectId");
					memberships.requireProjectStaff(projectId);
					var page = deployments.list(projectId, Arguments.page(arguments, "page"), Arguments.size(arguments));
					return new ToolOutcome(projectId, projectId, page.getContent());
				});
	}

	private McpToolDefinition details() {
		return new McpToolDefinition("get_deployment_details", McpToolGroup.DEPLOYMENT,
				"Returns one deployment record created from a verified CI/CD event.",
				Schema.object(List.of("deploymentId"), Schema.properties(Schema.uuid("deploymentId", "Deployment id."))),
				arguments -> {
					DeploymentResponse deployment = deployments.get(Arguments.requiredUuid(arguments, "deploymentId"));
					memberships.requireProjectStaff(deployment.projectId());
					return new ToolOutcome(deployment.projectId(), deployment.id(), deployment);
				});
	}

	public record DeploymentStatus(String status, UUID deploymentId, Instant deployedAt) {
	}

}
