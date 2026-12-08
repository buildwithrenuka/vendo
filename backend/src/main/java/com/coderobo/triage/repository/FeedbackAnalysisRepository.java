package com.coderobo.triage.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.triage.entity.FeedbackAnalysis;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackAnalysisRepository extends JpaRepository<FeedbackAnalysis, UUID> {

	Optional<FeedbackAnalysis> findFirstByFeedbackIdOrderByCreatedAtDesc(UUID feedbackId);

}
