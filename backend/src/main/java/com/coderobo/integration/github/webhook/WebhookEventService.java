package com.coderobo.integration.github.webhook;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WebhookEventService {

	private final WebhookEventRepository events;

	public WebhookEventService(WebhookEventRepository events) {
		this.events = events;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public boolean claim(String provider, String deliveryId, String eventType) {
		if (events.existsByProviderAndDeliveryId(provider, deliveryId)) {
			return false;
		}
		try {
			events.saveAndFlush(WebhookEvent.create(provider, deliveryId, eventType));
			return true;
		}
		catch (DataIntegrityViolationException exception) {
			return false;
		}
	}

}
