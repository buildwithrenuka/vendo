package com.coderobo.account.membership.entity;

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
@Table(name = "workspace_members")
public class WorkspaceMember {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "workspace_id", nullable = false)
	private UUID workspaceId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private WorkspaceRole role;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private MembershipStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected WorkspaceMember() {
	}

	public static WorkspaceMember owner(UUID workspaceId, UUID userId) {
		return create(workspaceId, userId, WorkspaceRole.WORKSPACE_OWNER);
	}

	public static WorkspaceMember create(UUID workspaceId, UUID userId, WorkspaceRole role) {
		WorkspaceMember member = new WorkspaceMember();
		member.workspaceId = workspaceId;
		member.userId = userId;
		member.role = role;
		member.status = MembershipStatus.ACTIVE;
		return member;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void revoke() {
		status = MembershipStatus.REVOKED;
	}

	public UUID getWorkspaceId() {
		return workspaceId;
	}

	public UUID getUserId() {
		return userId;
	}

	public WorkspaceRole getRole() {
		return role;
	}

	public MembershipStatus getStatus() {
		return status;
	}

	public UUID getId() {
		return id;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
