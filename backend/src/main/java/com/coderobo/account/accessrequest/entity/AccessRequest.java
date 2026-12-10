package com.coderobo.account.accessrequest.entity;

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
@Table(name = "access_requests")
public class AccessRequest {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "requester_user_id", nullable = false)
	private UUID requesterUserId;

	@Column(length = 2000)
	private String message;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private AccessRequestStatus status;

	@Column(name = "resolved_by")
	private UUID resolvedBy;

	@Column(name = "resolved_at")
	private Instant resolvedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected AccessRequest() {
	}

	public static AccessRequest create(UUID projectId, UUID requesterUserId, String message) {
		AccessRequest request = new AccessRequest();
		request.projectId = projectId;
		request.requesterUserId = requesterUserId;
		request.message = message;
		request.status = AccessRequestStatus.PENDING;
		return request;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void resolve(AccessRequestStatus status, UUID resolvedBy) {
		this.status = status;
		this.resolvedBy = resolvedBy;
		this.resolvedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public UUID getRequesterUserId() {
		return requesterUserId;
	}

	public String getMessage() {
		return message;
	}

	public AccessRequestStatus getStatus() {
		return status;
	}

	public UUID getResolvedBy() {
		return resolvedBy;
	}

	public Instant getResolvedAt() {
		return resolvedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
