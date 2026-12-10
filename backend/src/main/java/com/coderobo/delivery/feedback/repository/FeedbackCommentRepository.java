package com.coderobo.delivery.feedback.repository;

import java.util.UUID;

import com.coderobo.delivery.feedback.entity.FeedbackComment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackCommentRepository extends JpaRepository<FeedbackComment, UUID> {
}

