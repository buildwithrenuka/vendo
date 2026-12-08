package com.coderobo.feedback.repository;

import java.util.UUID;

import com.coderobo.feedback.entity.FeedbackComment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackCommentRepository extends JpaRepository<FeedbackComment, UUID> {
}

