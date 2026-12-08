package com.coderobo.notification.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "notifications")
public class Notification {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "project_id")
	private UUID projectId;

	@Column(nullable = false, length = 64)
	private String category;

	@Column(nullable = false, length = 255)
	private String title;

	@Column(nullable = false, length = 4000)
	private String body;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected Notification() {
	}

	public static Notification create(UUID userId, UUID projectId, String category, String title, String body) {
		Notification notification = new Notification();
		notification.userId = userId;
		notification.projectId = projectId;
		notification.category = category;
		notification.title = title;
		notification.body = body;
		return notification;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

}
