package com.coderobo.delivery.feedback.repository;

import java.util.List;
import java.util.UUID;

import com.coderobo.delivery.feedback.entity.Feedback;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

	Page<Feedback> findByProjectId(UUID projectId, Pageable pageable);

	Page<Feedback> findByProjectIdAndSubmittedBy(UUID projectId, UUID submittedBy, Pageable pageable);

	List<Feedback> findTop20ByProjectIdAndIdNotOrderByCreatedAtDesc(UUID projectId, UUID id);

	@Query(value = "select nextval('feedback_reference_seq')", nativeQuery = true)
	Long nextReference();

}
