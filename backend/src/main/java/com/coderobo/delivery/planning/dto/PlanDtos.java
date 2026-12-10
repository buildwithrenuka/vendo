package com.coderobo.delivery.planning.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.delivery.planning.entity.ImplementationPlan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class PlanDtos {

	private PlanDtos() {
	}

	public record CreateRequest(
			@NotBlank @Size(max = 8000) String summary,
			@Size(max = 20000) String technicalSteps,
			@Size(max = 20000) String affectedFiles,
			@Size(max = 8000) String apiImpact,
			@Size(max = 8000) String databaseImpact,
			@Size(max = 8000) String risks,
			@Size(max = 8000) String testingStrategy) {
	}

	public record RejectRequest(@Size(max = 2000) String reason) {
	}

	public record Response(
			UUID id,
			UUID jobId,
			UUID feedbackId,
			int version,
			String summary,
			String technicalSteps,
			String affectedFiles,
			String apiImpact,
			String databaseImpact,
			String risks,
			String testingStrategy,
			String status,
			boolean createdByAi,
			UUID approvedBy,
			Instant approvedAt,
			Instant createdAt) {

		public static Response from(ImplementationPlan plan, UUID jobId) {
			return new Response(plan.getId(), jobId, plan.getFeedbackId(), plan.getPlanVersion(), plan.getSummary(),
					plan.getTechnicalSteps(), plan.getAffectedFiles(), plan.getApiImpact(), plan.getDatabaseImpact(),
					plan.getRisks(), plan.getTestingStrategy(), plan.getStatus().name(), plan.isCreatedByAi(),
					plan.getApprovedBy(), plan.getApprovedAt(), plan.getCreatedAt());
		}
	}

}
