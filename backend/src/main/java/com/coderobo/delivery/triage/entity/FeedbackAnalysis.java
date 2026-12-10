package com.coderobo.delivery.triage.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "feedback_ai_analysis")
public class FeedbackAnalysis {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "feedback_id", nullable = false)
	private UUID feedbackId;

	@Column(nullable = false, length = 64)
	private String category;

	@Column(nullable = false, length = 8000)
	private String summary;

	@Column(name = "suggested_priority", nullable = false, length = 32)
	private String suggestedPriority;

	@Column(name = "duplicate_candidates", nullable = false, length = 4000)
	private String duplicateCandidates;

	@Column(name = "missing_information", nullable = false, length = 4000)
	private String missingInformation;

	@Column(name = "clarification_questions", nullable = false, length = 4000)
	private String clarificationQuestions;

	@Column(nullable = false)
	private double confidence;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected FeedbackAnalysis() {
	}

	public static FeedbackAnalysis create(UUID feedbackId, String category, String summary, String suggestedPriority,
			String duplicateCandidates, String missingInformation, String clarificationQuestions, double confidence) {
		FeedbackAnalysis analysis = new FeedbackAnalysis();
		analysis.feedbackId = feedbackId;
		analysis.category = category;
		analysis.summary = summary;
		analysis.suggestedPriority = suggestedPriority;
		analysis.duplicateCandidates = duplicateCandidates;
		analysis.missingInformation = missingInformation;
		analysis.clarificationQuestions = clarificationQuestions;
		analysis.confidence = confidence;
		return analysis;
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

	public String getCategory() {
		return category;
	}

	public String getSummary() {
		return summary;
	}

	public String getSuggestedPriority() {
		return suggestedPriority;
	}

	public String getDuplicateCandidates() {
		return duplicateCandidates;
	}

	public String getMissingInformation() {
		return missingInformation;
	}

	public String getClarificationQuestions() {
		return clarificationQuestions;
	}

	public double getConfidence() {
		return confidence;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
