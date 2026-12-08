package com.coderobo.notification.service;

import java.util.UUID;

import com.coderobo.notification.entity.Notification;
import com.coderobo.notification.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

	private final NotificationRepository notifications;

	public NotificationService(NotificationRepository notifications) {
		this.notifications = notifications;
	}

	@Transactional
	public void notify(UUID userId, UUID projectId, String category, String title, String body) {
		notifications.save(Notification.create(userId, projectId, category, title, body));
	}

}
