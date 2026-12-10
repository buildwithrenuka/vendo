package com.coderobo.delivery.feedback.repository;

import java.util.UUID;

import com.coderobo.delivery.feedback.entity.FeedbackAttachment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackAttachmentRepository extends JpaRepository<FeedbackAttachment, UUID> {
}
