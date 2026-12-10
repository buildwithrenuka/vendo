package com.coderobo.delivery.feedback.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "feedback")
public class Feedback {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "submitted_by", nullable = false)
	private UUID submittedBy;

	@Column(name = "reference_code", nullable = false, length = 32)
	private String referenceCode;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, length = 20000)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "feedback_type", nullable = false, length = 32)
	private FeedbackType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private FeedbackPriority priority;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private FeedbackStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	@Column(nullable = false)
	private long version;

	protected Feedback() {
	}

	public static Feedback create(UUID projectId, UUID submittedBy, String referenceCode, String title, String description,
			FeedbackType type, FeedbackPriority priority) {
		Feedback feedback = new Feedback();
		feedback.projectId = projectId;
		feedback.submittedBy = submittedBy;
		feedback.referenceCode = referenceCode;
		feedback.title = title;
		feedback.description = description;
		feedback.type = type;
		feedback.priority = priority;
		feedback.status = FeedbackStatus.SUBMITTED;
		return feedback;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	public void change(String title, String description, FeedbackPriority priority, FeedbackStatus status) {
		if (title != null) {
			this.title = title;
		}
		if (description != null) {
			this.description = description;
		}
		if (priority != null) {
			this.priority = priority;
		}
		if (status != null) {
			if (!this.status.staffCanMoveTo(status)) {
				throw new com.coderobo.common.exception.ApiException(org.springframework.http.HttpStatus.CONFLICT,
						"INVALID_STATUS_TRANSITION", "That status change is not allowed.");
			}
			this.status = status;
		}
	}

	public void applyVerified(FeedbackStatus status) {
		if (!this.status.verifiedCanMoveTo(status)) {
			return;
		}
		this.status = status;
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public UUID getSubmittedBy() {
		return submittedBy;
	}

	public String getReferenceCode() {
		return referenceCode;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public FeedbackType getType() {
		return type;
	}

	public FeedbackPriority getPriority() {
		return priority;
	}

	public FeedbackStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
