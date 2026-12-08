package com.coderobo.audit.repository;

import java.util.UUID;

import com.coderobo.audit.entity.AuditLog;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

	long countByAction(String action);

}
