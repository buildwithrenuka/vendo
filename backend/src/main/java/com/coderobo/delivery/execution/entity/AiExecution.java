package com.coderobo.delivery.execution.entity;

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
@Table(name = "ai_executions")
public class AiExecution {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "plan_id", nullable = false)
	private UUID planId;

	@Column(name = "repository_id", nullable = false)
	private UUID repositoryId;

	@Column(name = "branch_name", nullable = false, length = 255)
	private String branchName;

	@Column(name = "workspace_reference", nullable = false, length = 255)
	private String workspaceReference;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private ExecutionStatus status;

	@Column(name = "started_at")
	private Instant startedAt;

	@Column(name = "completed_at")
	private Instant completedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Version
	@Column(nullable = false)
	private long version;

	protected AiExecution() {
	}

	public static AiExecution create(UUID planId, UUID repositoryId) {
		AiExecution execution = new AiExecution();
		execution.planId = planId;
		execution.repositoryId = repositoryId;
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		execution.branchName = "coderobo/plan-" + suffix;
		execution.workspaceReference = "sandbox-" + suffix;
		execution.status = ExecutionStatus.PENDING;
		return execution;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void cancel() {
		status = ExecutionStatus.CANCELLED;
		completedAt = Instant.now();
	}

	public void retry() {
		status = ExecutionStatus.PENDING;
		startedAt = null;
		completedAt = null;
	}

	public UUID getId() {
		return id;
	}

	public UUID getPlanId() {
		return planId;
	}

	public UUID getRepositoryId() {
		return repositoryId;
	}

	public String getBranchName() {
		return branchName;
	}

	public String getWorkspaceReference() {
		return workspaceReference;
	}

	public ExecutionStatus getStatus() {
		return status;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
