package com.coderobo.ai.job;

import java.time.Instant;
import java.util.UUID;

public record JobResponse(
		UUID id,
		UUID projectId,
		String resourceType,
		UUID resourceId,
		String status,
		Instant createdAt,
		Instant startedAt,
		Instant completedAt,
		String errorMessage) {

	public static JobResponse from(BackgroundJob job) {
		return new JobResponse(job.getId(), job.getProjectId(), job.getResourceType(), job.getResourceId(),
				job.getStatus().name(), job.getCreatedAt(), job.getStartedAt(), job.getCompletedAt(), job.getErrorMessage());
	}

}
