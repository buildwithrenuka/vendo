package com.coderobo.account.invitation.entity;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.account.membership.entity.ProjectRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "invitations")
public class Invitation {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(nullable = false, length = 320)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private ProjectRole role;

	@Column(name = "token_hash", nullable = false, length = 64)
	private String tokenHash;

	@Column(name = "invited_by", nullable = false)
	private UUID invitedBy;

	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	@Column(name = "accepted_at")
	private Instant acceptedAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private InvitationStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected Invitation() {
	}

	public static Invitation create(UUID projectId, String email, ProjectRole role, String tokenHash, UUID invitedBy,
			Instant expiresAt) {
		Invitation invitation = new Invitation();
		invitation.projectId = projectId;
		invitation.email = email;
		invitation.role = role;
		invitation.tokenHash = tokenHash;
		invitation.invitedBy = invitedBy;
		invitation.expiresAt = expiresAt;
		invitation.status = InvitationStatus.PENDING;
		return invitation;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void expire() {
		status = InvitationStatus.EXPIRED;
	}

	public void accept() {
		status = InvitationStatus.ACCEPTED;
		acceptedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public String getEmail() {
		return email;
	}

	public ProjectRole getRole() {
		return role;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public Instant getAcceptedAt() {
		return acceptedAt;
	}

	public InvitationStatus getStatus() {
		return status;
	}

}
