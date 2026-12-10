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
@Table(name = "feedback_comments")
public class FeedbackComment {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "feedback_id", nullable = false)
	private UUID feedbackId;

	@Column(name = "author_id", nullable = false)
	private UUID authorId;

	@Column(nullable = false, length = 8000)
	private String body;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected FeedbackComment() {
	}

	public static FeedbackComment create(UUID feedbackId, UUID authorId, String body) {
		FeedbackComment comment = new FeedbackComment();
		comment.feedbackId = feedbackId;
		comment.authorId = authorId;
		comment.body = body;
		return comment;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public UUID getFeedbackId() {
		return feedbackId;
	}

	public UUID getAuthorId() {
		return authorId;
	}

	public String getBody() {
		return body;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
