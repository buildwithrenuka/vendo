package com.coderobo.delivery.pullrequest.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "pull_requests")
public class PullRequest {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "project_id", nullable = false)
	private UUID projectId;

	@Column(name = "repository_id", nullable = false)
	private UUID repositoryId;

	@Column(name = "execution_id")
	private UUID executionId;

	@Column(name = "feedback_id")
	private UUID feedbackId;

	@Column(name = "external_number", nullable = false)
	private int externalNumber;

	@Column(nullable = false, length = 255)
	private String title;

	@Column(length = 2048)
	private String url;

	@Column(name = "head_branch", nullable = false, length = 255)
	private String headBranch;

	@Column(name = "base_branch", nullable = false, length = 255)
	private String baseBranch;

	@Column(nullable = false, length = 32)
	private String state;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	@Column(nullable = false)
	private long version;

	protected PullRequest() {
	}

	public static PullRequest open(UUID projectId, UUID repositoryId, int externalNumber, String title, String url,
			String headBranch, String baseBranch, String state) {
		PullRequest pullRequest = new PullRequest();
		pullRequest.projectId = projectId;
		pullRequest.repositoryId = repositoryId;
		pullRequest.externalNumber = externalNumber;
		pullRequest.title = title;
		pullRequest.url = url;
		pullRequest.headBranch = headBranch;
		pullRequest.baseBranch = baseBranch;
		pullRequest.state = state;
		return pullRequest;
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

	public void sync(String title, String url, String headBranch, String baseBranch, String state) {
		this.title = title;
		this.url = url;
		this.headBranch = headBranch;
		this.baseBranch = baseBranch;
		this.state = state;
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

	public int getExternalNumber() {
		return externalNumber;
	}

	public String getTitle() {
		return title;
	}

	public String getUrl() {
		return url;
	}

	public String getHeadBranch() {
		return headBranch;
	}

	public String getBaseBranch() {
		return baseBranch;
	}

	public String getState() {
		return state;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
