package com.coderobo.integration.mcp.tools;

import java.util.List;

import com.coderobo.common.exception.ApiException;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CreateRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.Response;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.UpdateRequest;
import com.coderobo.delivery.feedback.entity.FeedbackPriority;
import com.coderobo.delivery.feedback.entity.FeedbackStatus;
import com.coderobo.delivery.feedback.entity.FeedbackType;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.account.membership.service.MembershipService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class FeedbackMcpTools implements McpToolSource {

	private final FeedbackService feedback;
	private final MembershipService memberships;

	public FeedbackMcpTools(FeedbackService feedback, MembershipService memberships) {
		this.feedback = feedback;
		this.memberships = memberships;
	}

	@Override
	public List<McpToolDefinition> definitions() {
		return List.of(create(), get(), updateStatus());
	}

	private McpToolDefinition create() {
		return new McpToolDefinition("create_feedback", McpToolGroup.FEEDBACK,
				"Creates feedback in a project the caller belongs to. New feedback starts as SUBMITTED.",
				Schema.object(List.of("projectId", "title", "description", "type", "priority"), Schema.properties(
						Schema.uuid("projectId", "Project that will own the feedback."),
						Schema.prop("title", "string", "Short title."),
						Schema.prop("description", "string", "What the customer needs."),
						Schema.prop("type", "string", "BUG or FEATURE_REQUEST."),
						Schema.prop("priority", "string", "LOW, MEDIUM, HIGH, or CRITICAL."))),
				arguments -> {
					var projectId = Arguments.requiredUuid(arguments, "projectId");
					memberships.requireProjectStaff(projectId);
					Response created = feedback.create(projectId, new CreateRequest(
							Arguments.requiredText(arguments, "title", 200),
							Arguments.requiredText(arguments, "description", 20000),
							Arguments.requiredEnum(FeedbackType.class, arguments, "type"),
							Arguments.requiredEnum(FeedbackPriority.class, arguments, "priority"),
							null));
					return new ToolOutcome(created.projectId(), created.id(), created);
				});
	}

	private McpToolDefinition get() {
		return new McpToolDefinition("get_feedback", McpToolGroup.FEEDBACK,
				"Returns one feedback item for a project developer. Customers use the feedback API, not this tool.",
				Schema.object(List.of("feedbackId"), Schema.properties(Schema.uuid("feedbackId", "Feedback id."))),
				arguments -> {
					Response item = readable(Arguments.requiredUuid(arguments, "feedbackId"));
					return new ToolOutcome(item.projectId(), item.id(), item);
				});
	}

	private McpToolDefinition updateStatus() {
		return new McpToolDefinition("update_feedback_status", McpToolGroup.FEEDBACK,
				"Moves feedback along the allowed staff transitions. Deployment statuses come only from verified CI/CD events.",
				Schema.object(List.of("feedbackId", "status"), Schema.properties(
						Schema.uuid("feedbackId", "Feedback id."),
						Schema.prop("status", "string", "Next staff status."))),
				arguments -> {
					var feedbackId = Arguments.requiredUuid(arguments, "feedbackId");
					readable(feedbackId);
					FeedbackStatus status = Arguments.requiredEnum(FeedbackStatus.class, arguments, "status");
					if (status == FeedbackStatus.DEPLOYED || status == FeedbackStatus.DEPLOYMENT_IN_PROGRESS) {
						throw new ApiException(HttpStatus.CONFLICT, "DEPLOYMENT_STATUS_UNVERIFIED",
								"Deployment status comes only from verified CI/CD events.");
					}
					Response updated = feedback.update(feedbackId, new UpdateRequest(null, null, null, status));
					return new ToolOutcome(updated.projectId(), updated.id(), updated);
				});
	}

	private Response readable(java.util.UUID feedbackId) {
		Response item = feedback.get(feedbackId);
		memberships.requireProjectStaff(item.projectId());
		return item;
	}

}
