package com.coderobo.integration.github.webhook;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "webhook_events")
public class WebhookEvent {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(nullable = false, length = 64)
	private String provider;

	@Column(name = "delivery_id", nullable = false, length = 255)
	private String deliveryId;

	@Column(name = "event_type", nullable = false, length = 64)
	private String eventType;

	@Column(name = "processed_at", nullable = false)
	private Instant processedAt;

	protected WebhookEvent() {
	}

	public static WebhookEvent create(String provider, String deliveryId, String eventType) {
		WebhookEvent event = new WebhookEvent();
		event.provider = provider;
		event.deliveryId = deliveryId;
		event.eventType = eventType;
		return event;
	}

	@PrePersist
	void onCreate() {
		processedAt = Instant.now();
	}

}
