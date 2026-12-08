package com.coderobo.feedback.repository;

import java.util.UUID;

import com.coderobo.feedback.entity.FeedbackAttachment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackAttachmentRepository extends JpaRepository<FeedbackAttachment, UUID> {
}
