package com.coderobo.mail;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Queues an email that is delivered only after the surrounding transaction commits, so a rolled-back
 * request never sends mail and a slow mail provider never delays the API response.
 */
@Service
public class MailService {

	private final ApplicationEventPublisher events;
	private final MailProperties properties;

	public MailService(ApplicationEventPublisher events, MailProperties properties) {
		this.events = events;
		this.properties = properties;
	}

	public void send(String to, String subject, String text) {
		events.publishEvent(new MailRequested(to, subject, text));
	}

	public String appUrl(String path) {
		return properties.getAppBaseUrl() + path;
	}

}
