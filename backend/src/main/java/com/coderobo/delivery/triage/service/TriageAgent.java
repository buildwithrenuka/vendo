package com.coderobo.delivery.triage.service;

import java.util.UUID;
import java.util.stream.Collectors;

import com.coderobo.ai.job.BackgroundJob;
import com.coderobo.ai.job.JobService;
import com.coderobo.ai.job.JobStatus;
import com.coderobo.ai.model.OpenAiClient;
import com.coderobo.audit.service.AuditService;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.delivery.feedback.service.FeedbackService.TriageContext;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.delivery.triage.TriageOutput;
import com.coderobo.delivery.triage.TriageOutputParser;

import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;

@Service
public class TriageAgent {

	private static final String SYSTEM = """
			You are the CodeRobo Feedback Triage agent.
			Classify the feedback, summarize it, suggest a priority, point out possible duplicates, and ask for missing detail.
			Your output is a suggestion. Do not approve work, change status, write code, or claim anything is deployed.
			Reply with one JSON object and no markdown.
			Fields: category (short string), summary (string), suggestedPriority (LOW, MEDIUM, HIGH, or CRITICAL), duplicateCandidates (array of feedback ids from the list you were given), missingInformation (array of strings), clarificationQuestions (array of strings), confidence (number from 0 to 1).
			""";

	private final JobService jobs;
	private final FeedbackService feedback;
	private final OpenAiClient openAi;
	private final TriageOutputParser parser;
	private final TriageResultWriter results;
	private final ProjectService projects;
	private final AuditService audit;

	public TriageAgent(JobService jobs, FeedbackService feedback, OpenAiClient openAi, ObjectMapper mapper,
			TriageResultWriter results, ProjectService projects, AuditService audit) {
		this.jobs = jobs;
		this.feedback = feedback;
		this.openAi = openAi;
		this.parser = new TriageOutputParser(mapper);
		this.results = results;
		this.projects = projects;
		this.audit = audit;
	}

	public void run(UUID jobId) {
		BackgroundJob job = jobs.require(jobId);
		if (!"TRIAGE".equals(job.getResourceType()) || job.getStatus() != JobStatus.PENDING) {
			return;
		}
		jobs.mark(jobId, JobStatus.RUNNING);
		try {
			TriageContext context = feedback.loadForAgent(job.getResourceId());
			String json = openAi.completeJson(SYSTEM, prompt(context));
			TriageOutput output = parser.parse(json, context.siblingIds());
			results.store(jobId, context.feedbackId(), job.getInitiatedBy(), output);
		}
		catch (Exception exception) {
			jobs.fail(jobId, exception.getMessage());
			recordFailure(job);
		}
	}

	private void recordFailure(BackgroundJob job) {
		try {
			var project = projects.requireExisting(job.getProjectId());
			audit.record(job.getInitiatedBy(), project.getWorkspaceId(), project.getId(), "TRIAGE_FAILED", "FEEDBACK",
					job.getResourceId(), "FAILURE", null);
		}
		catch (Exception ignored) {
			// The job row already records the failure.
		}
	}

	private static String prompt(TriageContext context) {
		String siblings = context.siblings().isEmpty()
				? "None."
				: context.siblings().stream()
						.map(item -> item.id() + " | " + item.referenceCode() + " | " + item.type() + " | " + item.title())
						.collect(Collectors.joining("\n"));
		return """
				Feedback id: %s
				Reference: %s
				Type: %s
				Current priority: %s
				Title: %s
				Description:
				%s

				Other feedback in this project. Use these ids only when a duplicate is plausible:
				%s
				""".formatted(context.feedbackId(), context.referenceCode(), context.type(), context.priority(), context.title(),
				context.description(), siblings);
	}

}
