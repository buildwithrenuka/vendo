package com.coderobo.ai.job;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "background_jobs")
public class BackgroundJob {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "resource_type", nullable = false, length = 64)
	private String resourceType;

	@Column(name = "resource_id", nullable = false)
	private UUID resourceId;

	@Column(name = "initiated_by", nullable = false)
	private UUID initiatedBy;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private JobStatus status;

	@Column(name = "error_message", length = 2000)
	private String errorMessage;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "started_at")
	private Instant startedAt;

	@Column(name = "completed_at")
	private Instant completedAt;

	protected BackgroundJob() {
	}

	public static BackgroundJob create(UUID projectId, String resourceType, UUID resourceId, UUID initiatedBy) {
		BackgroundJob job = new BackgroundJob();
		job.projectId = projectId;
		job.resourceType = resourceType;
		job.resourceId = resourceId;
		job.initiatedBy = initiatedBy;
		job.status = JobStatus.PENDING;
		return job;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void mark(JobStatus status) {
		this.status = status;
		Instant now = Instant.now();
		if (startedAt == null && status != JobStatus.PENDING) {
			startedAt = now;
		}
		if (status == JobStatus.COMPLETED || status == JobStatus.FAILED || status == JobStatus.CANCELLED) {
			completedAt = now;
		}
	}

	public void fail(String message) {
		mark(JobStatus.FAILED);
		if (message == null || message.isBlank()) {
			errorMessage = "Triage failed.";
			return;
		}
		String trimmed = message.length() > 2000 ? message.substring(0, 2000) : message;
		errorMessage = trimmed.replaceAll("sk-[A-Za-z0-9_\\-]+", "sk-redacted");
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public String getResourceType() {
		return resourceType;
	}

	public UUID getResourceId() {
		return resourceId;
	}

	public UUID getInitiatedBy() {
		return initiatedBy;
	}

	public JobStatus getStatus() {
		return status;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}

}
