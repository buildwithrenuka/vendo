package com.coderobo.delivery.triage.service;

import java.util.UUID;

import com.coderobo.ai.job.JobService;
import com.coderobo.ai.job.JobStatus;
import com.coderobo.audit.service.AuditService;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.delivery.triage.TriageOutput;
import com.coderobo.delivery.triage.entity.FeedbackAnalysis;
import com.coderobo.delivery.triage.repository.FeedbackAnalysisRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TriageResultWriter {

	private final FeedbackAnalysisRepository analyses;
	private final JobService jobs;
	private final ProjectService projects;
	private final AuditService audit;

	public TriageResultWriter(FeedbackAnalysisRepository analyses, JobService jobs, ProjectService projects, AuditService audit) {
		this.analyses = analyses;
		this.jobs = jobs;
		this.projects = projects;
		this.audit = audit;
	}

	@Transactional
	public void store(UUID jobId, UUID feedbackId, UUID actorId, TriageOutput output) {
		analyses.save(FeedbackAnalysis.create(feedbackId, output.category(), output.summary(), output.suggestedPriority(),
				output.duplicateCandidates(), output.missingInformation(), output.clarificationQuestions(), output.confidence()));
		jobs.mark(jobId, JobStatus.COMPLETED);
		var project = projects.requireExisting(jobs.require(jobId).getProjectId());
		audit.record(actorId, project.getWorkspaceId(), project.getId(), "TRIAGE_COMPLETED", "FEEDBACK", feedbackId, "SUCCESS",
				"suggestions only");
	}

}
