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
@Table(name = "project_members")
public class ProjectMember {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private ProjectRole role;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private MembershipStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected ProjectMember() {
	}

	public static ProjectMember create(UUID projectId, UUID userId, ProjectRole role) {
		ProjectMember member = new ProjectMember();
		member.projectId = projectId;
		member.userId = userId;
		member.role = role;
		member.status = MembershipStatus.ACTIVE;
		return member;
	}

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public void grant(ProjectRole role) {
		this.role = role;
		this.status = MembershipStatus.ACTIVE;
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public UUID getUserId() {
		return userId;
	}

	public ProjectRole getRole() {
		return role;
	}

	public MembershipStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
