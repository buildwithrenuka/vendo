package com.coderobo.delivery.feedback.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.coderobo.delivery.feedback.entity.Feedback;
import com.coderobo.delivery.feedback.entity.FeedbackComment;
import com.coderobo.delivery.feedback.entity.FeedbackPriority;
import com.coderobo.delivery.feedback.entity.FeedbackStatus;
import com.coderobo.delivery.feedback.entity.FeedbackType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class FeedbackDtos {

	private FeedbackDtos() {
	}

	public record AttachmentRequest(
			@NotBlank @Size(max = 255) String fileName,
			@NotBlank @Size(max = 255) String contentType,
			@NotBlank @Size(max = 1024) String storageKey) {
	}

	public record CreateRequest(
			@NotBlank @Size(max = 200) String title,
			@NotBlank @Size(max = 20000) String description,
			@NotNull FeedbackType type,
			@NotNull FeedbackPriority priority,
			@Valid List<AttachmentRequest> attachments) {
	}

	public record UpdateRequest(
			@Size(max = 200) String title,
			@Size(max = 20000) String description,
			FeedbackPriority priority,
			FeedbackStatus status) {
	}

	public record CommentRequest(@NotBlank @Size(max = 8000) String body) {
	}

	public record ClarificationRequest(@NotEmpty @Size(max = 20) List<@NotBlank @Size(max = 500) String> questions) {
	}

	public record Response(
			UUID id,
			UUID projectId,
			UUID submittedBy,
			String referenceCode,
			String title,
			String description,
			String type,
			String priority,
			String status,
			Instant createdAt,
			Instant updatedAt) {

		public static Response from(Feedback feedback) {
			return new Response(feedback.getId(), feedback.getProjectId(), feedback.getSubmittedBy(), feedback.getReferenceCode(),
					feedback.getTitle(), feedback.getDescription(), feedback.getType().name(), feedback.getPriority().name(),
					feedback.getStatus().name(), feedback.getCreatedAt(), feedback.getUpdatedAt());
		}
	}

	public record CommentResponse(UUID id, UUID feedbackId, UUID authorId, String body, Instant createdAt) {

		public static CommentResponse from(FeedbackComment comment) {
			return new CommentResponse(comment.getId(), comment.getFeedbackId(), comment.getAuthorId(), comment.getBody(),
					comment.getCreatedAt());
		}
	}

}
