package com.coderobo.delivery.feedback.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "feedback_attachments")
public class FeedbackAttachment {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "feedback_id", nullable = false)
	private UUID feedbackId;

	@Column(name = "file_name", nullable = false, length = 255)
	private String fileName;

	@Column(name = "content_type", nullable = false, length = 255)
	private String contentType;

	@Column(name = "storage_key", nullable = false, length = 1024)
	private String storageKey;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected FeedbackAttachment() {
	}

	public static FeedbackAttachment create(UUID feedbackId, String fileName, String contentType, String storageKey) {
		FeedbackAttachment attachment = new FeedbackAttachment();
		attachment.feedbackId = feedbackId;
		attachment.fileName = fileName;
		attachment.contentType = contentType;
		attachment.storageKey = storageKey;
		return attachment;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public String getFileName() {
		return fileName;
	}

	public String getContentType() {
		return contentType;
	}

	public String getStorageKey() {
		return storageKey;
	}

}
