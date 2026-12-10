package com.coderobo.notification.service;

import java.util.UUID;

import com.coderobo.mail.MailService;
import com.coderobo.notification.entity.Notification;
import com.coderobo.notification.repository.NotificationRepository;
import com.coderobo.account.user.repository.UserProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

	private final NotificationRepository notifications;

	private final UserProfileRepository profiles;
	private final MailService mail;

	public NotificationService(NotificationRepository notifications, UserProfileRepository profiles, MailService mail) {
		this.notifications = notifications;
		this.profiles = profiles;
		this.mail = mail;
	}

	@Transactional
	public void notify(UUID userId, UUID projectId, String category, String title, String body) {
		notifications.save(Notification.create(userId, projectId, category, title, body));
		profiles.findById(userId).ifPresent(profile -> {
			if (profile.getEmail() != null && !profile.getEmail().isBlank()) {
				mail.send(profile.getEmail(), title, body + "\n\nOpen CodeRobo: " + mail.appUrl("/"));
			}
		});
	}

}
