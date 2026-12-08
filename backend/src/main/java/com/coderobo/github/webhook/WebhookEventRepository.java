package com.coderobo.github.webhook;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {

	boolean existsByProviderAndDeliveryId(String provider, String deliveryId);

}
