package com.coderobo.delivery.planning.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "implementation_plans")
public class ImplementationPlan {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "feedback_id", nullable = false)
	private UUID feedbackId;

	@Column(name = "plan_version", nullable = false)
	private int planVersion;

	@Column(nullable = false, length = 8000)
	private String summary;

	@Column(name = "technical_steps", nullable = false, length = 20000)
	private String technicalSteps;

	@Column(name = "affected_files", nullable = false, length = 20000)
	private String affectedFiles;

	@Column(name = "api_impact", nullable = false, length = 8000)
	private String apiImpact;

	@Column(name = "database_impact", nullable = false, length = 8000)
	private String databaseImpact;

	@Column(nullable = false, length = 8000)
	private String risks;

	@Column(name = "testing_strategy", nullable = false, length = 8000)
	private String testingStrategy;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private PlanStatus status;

	@Column(name = "created_by_ai", nullable = false)
	private boolean createdByAi;

	@Column(name = "approved_by")
	private UUID approvedBy;

	@Column(name = "approved_at")
	private Instant approvedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Version
	@Column(nullable = false)
	private long version;

	protected ImplementationPlan() {
	}

	public static ImplementationPlan create(UUID feedbackId, int planVersion, String summary, String technicalSteps,
			String affectedFiles, String apiImpact, String databaseImpact, String risks, String testingStrategy) {
		ImplementationPlan plan = new ImplementationPlan();
		plan.feedbackId = feedbackId;
		plan.planVersion = planVersion;
		plan.summary = summary;
		plan.technicalSteps = technicalSteps;
		plan.affectedFiles = affectedFiles;
		plan.apiImpact = apiImpact;
		plan.databaseImpact = databaseImpact;
		plan.risks = risks;
		plan.testingStrategy = testingStrategy;
		plan.status = PlanStatus.PENDING_APPROVAL;
		plan.createdByAi = true;
		return plan;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void approve(UUID userId) {
		status = PlanStatus.APPROVED;
		approvedBy = userId;
		approvedAt = Instant.now();
	}

	public void reject() {
		status = PlanStatus.REJECTED;
	}

	public void supersede() {
		status = PlanStatus.SUPERSEDED;
	}

	public UUID getId() {
		return id;
	}

	public UUID getFeedbackId() {
		return feedbackId;
	}

	public int getPlanVersion() {
		return planVersion;
	}

	public String getSummary() {
		return summary;
	}

	public String getTechnicalSteps() {
		return technicalSteps;
	}

	public String getAffectedFiles() {
		return affectedFiles;
	}

	public String getApiImpact() {
		return apiImpact;
	}

	public String getDatabaseImpact() {
		return databaseImpact;
	}

	public String getRisks() {
		return risks;
	}

	public String getTestingStrategy() {
		return testingStrategy;
	}

	public PlanStatus getStatus() {
		return status;
	}

	public boolean isCreatedByAi() {
		return createdByAi;
	}

	public UUID getApprovedBy() {
		return approvedBy;
	}

	public Instant getApprovedAt() {
		return approvedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
