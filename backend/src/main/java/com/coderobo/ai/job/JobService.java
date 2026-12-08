package com.coderobo.ai.job;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

	private final BackgroundJobRepository jobs;

	public JobService(BackgroundJobRepository jobs) {
		this.jobs = jobs;
	}

	@Transactional
	public BackgroundJob create(UUID projectId, String resourceType, UUID resourceId, UUID initiatedBy, JobStatus status) {
		BackgroundJob job = jobs.save(BackgroundJob.create(projectId, resourceType, resourceId, initiatedBy));
		if (status != JobStatus.PENDING) {
			job.mark(status);
		}
		return job;
	}

	@Transactional
	public void markLatest(String resourceType, UUID resourceId, JobStatus status) {
		jobs.findFirstByResourceTypeAndResourceIdOrderByCreatedAtDesc(resourceType, resourceId)
				.ifPresent(job -> job.mark(status));
	}

	@Transactional(readOnly = true)
	public java.util.Optional<BackgroundJob> latest(String resourceType, UUID resourceId) {
		return jobs.findFirstByResourceTypeAndResourceIdOrderByCreatedAtDesc(resourceType, resourceId);
	}

	@Transactional
	public BackgroundJob require(UUID id) {
		return jobs.findById(id).orElseThrow(() -> new com.coderobo.common.exception.ApiException(
				org.springframework.http.HttpStatus.NOT_FOUND, "JOB_NOT_FOUND", "Job not found."));
	}

	@Transactional
	public void mark(UUID id, JobStatus status) {
		require(id).mark(status);
	}

	@Transactional
	public void fail(UUID id, String message) {
		require(id).fail(message);
	}

}
