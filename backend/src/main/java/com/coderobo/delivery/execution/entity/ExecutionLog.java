package com.coderobo.delivery.execution.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "execution_logs")
public class ExecutionLog {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "execution_id", nullable = false)
	private UUID executionId;

	@Column(nullable = false, length = 16)
	private String level;

	@Column(nullable = false, length = 2000)
	private String message;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected ExecutionLog() {
	}

	public static ExecutionLog create(UUID executionId, String level, String message) {
		ExecutionLog log = new ExecutionLog();
		log.executionId = executionId;
		log.level = level;
		log.message = message;
		return log;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getLevel() {
		return level;
	}

	public String getMessage() {
		return message;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
