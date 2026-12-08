package com.coderobo.notification.repository;

import java.util.UUID;

import com.coderobo.notification.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
}
