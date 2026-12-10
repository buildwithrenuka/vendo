package com.coderobo.integration.repository.entity;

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
@Table(name = "repository_connections")
public class RepositoryConnection {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(nullable = false, length = 32)
	private String provider;

	@Column(name = "external_repository_id", length = 255)
	private String externalRepositoryId;

	@Column(nullable = false, length = 255)
	private String owner;

	@Column(name = "repository_name", nullable = false, length = 255)
	private String repositoryName;

	@Column(name = "default_branch", nullable = false, length = 255)
	private String defaultBranch;

	@Column(name = "installation_reference", length = 255)
	private String installationReference;

	@Enumerated(EnumType.STRING)
	@Column(name = "connection_status", nullable = false, length = 32)
	private ConnectionStatus connectionStatus;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	@Column(nullable = false)
	private long version;

	protected RepositoryConnection() {
	}

	public static RepositoryConnection connect(UUID projectId, String provider, String externalRepositoryId, String owner,
			String repositoryName, String defaultBranch, String installationReference) {
		RepositoryConnection connection = new RepositoryConnection();
		connection.projectId = projectId;
		connection.provider = provider;
		connection.externalRepositoryId = externalRepositoryId;
		connection.owner = owner;
		connection.repositoryName = repositoryName;
		connection.defaultBranch = defaultBranch;
		connection.installationReference = installationReference;
		connection.connectionStatus = ConnectionStatus.CONNECTED;
		return connection;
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

	public void reconnect(String externalRepositoryId, String defaultBranch, String installationReference) {
		this.externalRepositoryId = externalRepositoryId;
		this.defaultBranch = defaultBranch;
		this.installationReference = installationReference;
		this.connectionStatus = ConnectionStatus.CONNECTED;
	}

	public void disconnect() {
		this.connectionStatus = ConnectionStatus.DISCONNECTED;
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public String getProvider() {
		return provider;
	}

	public String getExternalRepositoryId() {
		return externalRepositoryId;
	}

	public String getOwner() {
		return owner;
	}

	public String getRepositoryName() {
		return repositoryName;
	}

	public String getDefaultBranch() {
		return defaultBranch;
	}

	public String getInstallationReference() {
		return installationReference;
	}

	public ConnectionStatus getConnectionStatus() {
		return connectionStatus;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
