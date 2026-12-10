package com.coderobo.delivery.deployment.entity;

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

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "deployments")
public class Deployment {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "repository_id", nullable = false)
	private UUID repositoryId;

	@Column(name = "commit_sha", nullable = false, length = 64)
	private String commitSha;

	@Column(nullable = false, length = 64)
	private String environment;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private DeploymentStatus status;

	@Column(nullable = false, length = 64)
	private String provider;

	@Column(name = "external_deployment_id", nullable = false, length = 255)
	private String externalDeploymentId;

	@Column(name = "deployed_at")
	private Instant deployedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Deployment() {
	}

	public static Deployment create(UUID projectId, UUID repositoryId, String commitSha, String environment, DeploymentStatus status,
			String provider, String externalDeploymentId) {
		Deployment deployment = new Deployment();
		deployment.projectId = projectId;
		deployment.repositoryId = repositoryId;
		deployment.commitSha = commitSha;
		deployment.environment = environment;
		deployment.status = status;
		deployment.provider = provider;
		deployment.externalDeploymentId = externalDeploymentId;
		if (status == DeploymentStatus.DEPLOYED) {
			deployment.deployedAt = Instant.now();
		}
		return deployment;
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

	public void apply(String commitSha, String environment, DeploymentStatus status) {
		this.commitSha = commitSha;
		this.environment = environment;
		this.status = status;
		if (status == DeploymentStatus.DEPLOYED && deployedAt == null) {
			deployedAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public UUID getRepositoryId() {
		return repositoryId;
	}

	public String getCommitSha() {
		return commitSha;
	}

	public String getEnvironment() {
		return environment;
	}

	public DeploymentStatus getStatus() {
		return status;
	}

	public String getProvider() {
		return provider;
	}

	public String getExternalDeploymentId() {
		return externalDeploymentId;
	}

	public Instant getDeployedAt() {
		return deployedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
