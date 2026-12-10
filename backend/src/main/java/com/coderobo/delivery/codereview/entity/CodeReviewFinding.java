package com.coderobo.delivery.codereview.entity;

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
@Table(name = "code_review_findings")
public class CodeReviewFinding {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "pull_request_id", nullable = false)
	private UUID pullRequestId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private ReviewSeverity severity;

	@Column(name = "file_path", nullable = false, length = 512)
	private String filePath;

	@Column(name = "line_number")
	private Integer lineNumber;

	@Column(nullable = false, length = 64)
	private String category;

	@Column(nullable = false, length = 4000)
	private String description;

	@Column(nullable = false, length = 4000)
	private String suggestion;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected CodeReviewFinding() {
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public ReviewSeverity getSeverity() {
		return severity;
	}

	public String getFilePath() {
		return filePath;
	}

	public Integer getLineNumber() {
		return lineNumber;
	}

	public String getCategory() {
		return category;
	}

	public String getDescription() {
		return description;
	}

	public String getSuggestion() {
		return suggestion;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
