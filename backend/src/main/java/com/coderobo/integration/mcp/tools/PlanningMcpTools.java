package com.coderobo.integration.mcp.tools;

import java.util.List;
import java.util.UUID;

import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.delivery.planning.dto.PlanDtos.CreateRequest;
import com.coderobo.delivery.planning.dto.PlanDtos.Response;
import com.coderobo.delivery.planning.entity.PlanStatus;
import com.coderobo.delivery.planning.service.PlanningService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class PlanningMcpTools implements McpToolSource {

	private final PlanningService plans;
	private final FeedbackService feedback;

	public PlanningMcpTools(PlanningService plans, FeedbackService feedback) {
		this.plans = plans;
		this.feedback = feedback;
	}

	@Override
	public List<McpToolDefinition> definitions() {
		return List.of(create(), get(), updateStatus());
	}

	private McpToolDefinition create() {
		return new McpToolDefinition("create_implementation_plan", McpToolGroup.PLANNING,
				"Stores an implementation plan as pending approval. It does not start coding.",
				Schema.object(List.of("feedbackId", "summary"), Schema.properties(
						Schema.uuid("feedbackId", "Feedback the plan addresses."),
						Schema.prop("summary", "string", "Plan summary."),
						Schema.prop("technicalSteps", "string", "Implementation steps."),
						Schema.prop("affectedFiles", "string", "Files the plan expects to change."),
						Schema.prop("apiImpact", "string", "API impact."),
						Schema.prop("databaseImpact", "string", "Database impact."),
						Schema.prop("risks", "string", "Risks."),
						Schema.prop("testingStrategy", "string", "Tests to run."))),
				arguments -> {
					UUID feedbackId = Arguments.requiredUuid(arguments, "feedbackId");
					Response plan = plans.create(feedbackId, new CreateRequest(
							Arguments.requiredText(arguments, "summary", 8000),
							Arguments.optionalText(arguments, "technicalSteps", 20000),
							Arguments.optionalText(arguments, "affectedFiles", 20000),
							Arguments.optionalText(arguments, "apiImpact", 8000),
							Arguments.optionalText(arguments, "databaseImpact", 8000),
							Arguments.optionalText(arguments, "risks", 8000),
							Arguments.optionalText(arguments, "testingStrategy", 8000)));
					return new ToolOutcome(projectId(plan), plan.id(), plan);
				});
	}

	private McpToolDefinition get() {
		return new McpToolDefinition("get_implementation_plan", McpToolGroup.PLANNING,
				"Returns a stored implementation plan for a project developer.",
				Schema.object(List.of("planId"), Schema.properties(Schema.uuid("planId", "Plan id."))),
				arguments -> {
					Response plan = plans.get(Arguments.requiredUuid(arguments, "planId"));
					return new ToolOutcome(projectId(plan), plan.id(), plan);
				});
	}

	private McpToolDefinition updateStatus() {
		return new McpToolDefinition("update_plan_status", McpToolGroup.PLANNING,
				"Refuses agent approval and rejection. A developer approves the plan through the planning API before coding starts.",
				Schema.object(List.of("planId", "status"), Schema.properties(
						Schema.uuid("planId", "Plan id."),
						Schema.prop("status", "string", "Requested status."))),
				arguments -> {
					UUID planId = Arguments.requiredUuid(arguments, "planId");
					Response plan = plans.get(planId);
					PlanStatus status = Arguments.requiredEnum(PlanStatus.class, arguments, "status");
					String code = status == PlanStatus.APPROVED || status == PlanStatus.REJECTED
							? "PLAN_APPROVAL_REQUIRED"
							: "INVALID_STATUS_TRANSITION";
					String message = status == PlanStatus.APPROVED || status == PlanStatus.REJECTED
							? "A developer must approve or reject the plan. The agent cannot."
							: "The agent cannot set that plan status.";
					throw new McpCallException(HttpStatus.CONFLICT, code, message, projectId(plan), planId);
				});
	}

	private UUID projectId(Response plan) {
		return feedback.require(plan.feedbackId()).getProjectId();
	}

}
