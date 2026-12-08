package com.coderobo.audit.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "actor_user_id")
	private UUID actorUserId;

	@Column(name = "workspace_id")
	private UUID workspaceId;

	@Column(name = "project_id")
	private UUID projectId;

	@Column(nullable = false, length = 64)
	private String action;

	@Column(name = "resource_type", nullable = false, length = 64)
	private String resourceType;

	@Column(name = "resource_id", nullable = false, length = 64)
	private String resourceId;

	@Column(nullable = false, length = 32)
	private String result;

	@Column(length = 2000)
	private String metadata;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected AuditLog() {
	}

	public static AuditLog record(UUID actorUserId, UUID workspaceId, UUID projectId, String action, String resourceType,
			String resourceId, String result, String metadata) {
		AuditLog log = new AuditLog();
		log.actorUserId = actorUserId;
		log.workspaceId = workspaceId;
		log.projectId = projectId;
		log.action = action;
		log.resourceType = resourceType;
		log.resourceId = resourceId;
		log.result = result;
		log.metadata = metadata;
		return log;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

}
