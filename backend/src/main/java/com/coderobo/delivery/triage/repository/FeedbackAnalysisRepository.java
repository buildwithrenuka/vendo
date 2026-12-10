package com.coderobo.delivery.triage.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.delivery.triage.entity.FeedbackAnalysis;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackAnalysisRepository extends JpaRepository<FeedbackAnalysis, UUID> {

	Optional<FeedbackAnalysis> findFirstByFeedbackIdOrderByCreatedAtDesc(UUID feedbackId);

}
