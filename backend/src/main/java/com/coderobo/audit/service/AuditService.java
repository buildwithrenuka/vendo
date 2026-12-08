package com.coderobo.audit.service;

import java.util.UUID;

import com.coderobo.audit.entity.AuditLog;
import com.coderobo.audit.repository.AuditLogRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

	private final AuditLogRepository logs;

	public AuditService(AuditLogRepository logs) {
		this.logs = logs;
	}

	@Transactional
	public void record(UUID actorUserId, UUID workspaceId, UUID projectId, String action, String resourceType,
			UUID resourceId, String result, String metadata) {
		logs.save(AuditLog.record(actorUserId, workspaceId, projectId, action, resourceType,
				resourceId == null ? "" : resourceId.toString(), result, metadata));
	}

}
