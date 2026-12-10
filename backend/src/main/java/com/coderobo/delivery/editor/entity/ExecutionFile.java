package com.coderobo.delivery.editor.entity;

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
@Table(name = "execution_files")
public class ExecutionFile {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "execution_id", nullable = false)
	private UUID executionId;

	@Column(nullable = false, length = 512)
	private String path;

	@Column(name = "base_content", nullable = false, length = 100000)
	private String baseContent;

	@Column(nullable = false, length = 100000)
	private String content;

	@Column(name = "developer_edited", nullable = false)
	private boolean developerEdited;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	@Column(nullable = false)
	private long version;

	protected ExecutionFile() {
	}

	public static ExecutionFile developer(UUID executionId, String path, String content) {
		ExecutionFile file = new ExecutionFile();
		file.executionId = executionId;
		file.path = path;
		file.baseContent = "";
		file.content = content;
		file.developerEdited = true;
		return file;
	}

	public static ExecutionFile generated(UUID executionId, String path, String content) {
		ExecutionFile file = new ExecutionFile();
		file.executionId = executionId;
		file.path = path;
		file.baseContent = content;
		file.content = content;
		file.developerEdited = false;
		return file;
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

	public void saveDeveloperContent(String content) {
		this.content = content;
		this.developerEdited = true;
	}

	public void overwriteApproved(String content) {
		this.baseContent = content;
		this.content = content;
		this.developerEdited = false;
	}

	public UUID getExecutionId() {
		return executionId;
	}

	public String getPath() {
		return path;
	}

	public String getBaseContent() {
		return baseContent;
	}

	public String getContent() {
		return content;
	}

	public boolean isDeveloperEdited() {
		return developerEdited;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
