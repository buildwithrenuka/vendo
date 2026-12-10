package com.coderobo.delivery.triage.service;

import java.util.UUID;

import com.coderobo.ai.job.JobResponse;
import com.coderobo.ai.job.JobService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.delivery.feedback.entity.Feedback;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.delivery.triage.dto.AnalysisResponse;
import com.coderobo.delivery.triage.repository.FeedbackAnalysisRepository;

import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TriageQueryService {

	private final FeedbackService feedback;
	private final MembershipService memberships;
	private final FeedbackAnalysisRepository analyses;
	private final JobService jobs;
	private final ObjectMapper mapper;

	public TriageQueryService(FeedbackService feedback, MembershipService memberships, FeedbackAnalysisRepository analyses,
			JobService jobs, ObjectMapper mapper) {
		this.feedback = feedback;
		this.memberships = memberships;
		this.analyses = analyses;
		this.jobs = jobs;
		this.mapper = mapper;
	}

	@Transactional(readOnly = true)
	public JobResponse latestJob(UUID feedbackId) {
		requireStaff(feedbackId);
		return jobs.latest("TRIAGE", feedbackId)
				.map(JobResponse::from)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "JOB_NOT_FOUND", "Triage has not been run."));
	}

	@Transactional(readOnly = true)
	public AnalysisResponse latestAnalysis(UUID feedbackId) {
		requireStaff(feedbackId);
		return analyses.findFirstByFeedbackIdOrderByCreatedAtDesc(feedbackId)
				.map(analysis -> AnalysisResponse.from(analysis, mapper))
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ANALYSIS_NOT_FOUND", "Triage analysis is not ready."));
	}

	private void requireStaff(UUID feedbackId) {
		Feedback item = feedback.require(feedbackId);
		memberships.requireProjectStaff(item.getProjectId());
	}

}
