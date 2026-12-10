package com.coderobo.integration.github.app;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "github_installations")
public class GithubInstallation {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "installation_id", nullable = false)
	private long installationId;

	@Column(name = "account_login", nullable = false, length = 255)
	private String accountLogin;

	@Column(name = "account_type", nullable = false, length = 32)
	private String accountType;

	@Column(name = "installed_by", nullable = false)
	private UUID installedBy;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected GithubInstallation() {
	}

	public static GithubInstallation create(UUID projectId, long installationId, String accountLogin, String accountType,
			UUID installedBy) {
		GithubInstallation installation = new GithubInstallation();
		installation.projectId = projectId;
		installation.installationId = installationId;
		installation.accountLogin = accountLogin;
		installation.accountType = accountType;
		installation.installedBy = installedBy;
		return installation;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public void refresh(String accountLogin, String accountType) {
		this.accountLogin = accountLogin;
		this.accountType = accountType;
	}

	public UUID getId() {
		return id;
	}

	public UUID getProjectId() {
		return projectId;
	}

	public long getInstallationId() {
		return installationId;
	}

	public String getAccountLogin() {
		return accountLogin;
	}

	public String getAccountType() {
		return accountType;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
