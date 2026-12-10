package com.coderobo.delivery.planning.service;

import java.util.List;
import java.util.UUID;

import com.coderobo.ai.job.JobService;
import com.coderobo.ai.job.JobStatus;
import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.delivery.feedback.entity.Feedback;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.delivery.planning.dto.PlanDtos.CreateRequest;
import com.coderobo.delivery.planning.dto.PlanDtos.Response;
import com.coderobo.delivery.planning.entity.ImplementationPlan;
import com.coderobo.delivery.planning.entity.PlanStatus;
import com.coderobo.delivery.planning.repository.ImplementationPlanRepository;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanningService {

	private final ImplementationPlanRepository plans;
	private final FeedbackService feedbackItems;
	private final MembershipService memberships;
	private final ProjectService projects;
	private final JobService jobs;
	private final AuditService audit;

	public PlanningService(ImplementationPlanRepository plans, FeedbackService feedbackItems, MembershipService memberships,
			ProjectService projects, JobService jobs, AuditService audit) {
		this.plans = plans;
		this.feedbackItems = feedbackItems;
		this.memberships = memberships;
		this.projects = projects;
		this.jobs = jobs;
		this.audit = audit;
	}

	@Transactional
	public Response create(UUID feedbackId, CreateRequest request) {
		Feedback feedback = feedbackItems.require(feedbackId);
		Project project = projects.requireExisting(feedback.getProjectId());
		ProjectMember member = memberships.requireProjectStaff(feedback.getProjectId());
		plans.findByFeedbackIdAndStatus(feedbackId, PlanStatus.PENDING_APPROVAL).forEach(ImplementationPlan::supersede);
		int version = plans.findFirstByFeedbackIdOrderByPlanVersionDesc(feedbackId).map(plan -> plan.getPlanVersion() + 1).orElse(1);
		ImplementationPlan plan = plans.save(ImplementationPlan.create(feedbackId, version, request.summary().trim(),
				text(request.technicalSteps()), text(request.affectedFiles()), text(request.apiImpact()),
				text(request.databaseImpact()), text(request.risks()), text(request.testingStrategy())));
		var job = jobs.create(project.getId(), "PLAN", plan.getId(), member.getUserId(), JobStatus.WAITING_FOR_APPROVAL);
		return Response.from(plan, job.getId());
	}

	@Transactional(readOnly = true)
	public Response get(UUID id) {
		ImplementationPlan plan = require(id);
		Feedback feedback = feedbackItems.require(plan.getFeedbackId());
		memberships.requireProjectStaff(feedback.getProjectId());
		return Response.from(plan, null);
	}

	@Transactional
	public Response approve(UUID id) {
		ImplementationPlan plan = requirePending(id);
		Feedback feedback = feedbackItems.require(plan.getFeedbackId());
		Project project = projects.requireExisting(feedback.getProjectId());
		ProjectMember member = memberships.requireProjectStaff(feedback.getProjectId());
		plans.findByFeedbackIdAndStatus(plan.getFeedbackId(), PlanStatus.APPROVED).forEach(ImplementationPlan::supersede);
		plan.approve(member.getUserId());
		jobs.markLatest("PLAN", plan.getId(), JobStatus.COMPLETED);
		audit.record(member.getUserId(), project.getWorkspaceId(), project.getId(), "PLAN_APPROVED", "PLAN", plan.getId(),
				"SUCCESS", null);
		return Response.from(plan, null);
	}

	@Transactional
	public Response reject(UUID id) {
		ImplementationPlan plan = requirePending(id);
		Feedback feedback = feedbackItems.require(plan.getFeedbackId());
		Project project = projects.requireExisting(feedback.getProjectId());
		ProjectMember member = memberships.requireProjectStaff(feedback.getProjectId());
		plan.reject();
		jobs.markLatest("PLAN", plan.getId(), JobStatus.COMPLETED);
		audit.record(member.getUserId(), project.getWorkspaceId(), project.getId(), "PLAN_REJECTED", "PLAN", plan.getId(),
				"SUCCESS", null);
		return Response.from(plan, null);
	}

	@Transactional(readOnly = true)
	public List<Response> versions(UUID id) {
		ImplementationPlan plan = require(id);
		Feedback feedback = feedbackItems.require(plan.getFeedbackId());
		memberships.requireProjectStaff(feedback.getProjectId());
		return plans.findByFeedbackIdOrderByPlanVersionAsc(plan.getFeedbackId()).stream()
				.map(item -> Response.from(item, null))
				.toList();
	}

	@Transactional(readOnly = true)
	public ImplementationPlan requireApproved(UUID id) {
		ImplementationPlan plan = load(id);
		if (plan.getStatus() != PlanStatus.APPROVED) {
			throw new ApiException(HttpStatus.CONFLICT, "PLAN_NOT_APPROVED", "Execution requires an approved plan.");
		}
		return plan;
	}

	@Transactional(readOnly = true)
	public ImplementationPlan load(UUID id) {
		return require(id);
	}

	private ImplementationPlan requirePending(UUID id) {
		ImplementationPlan plan = require(id);
		if (plan.getStatus() != PlanStatus.PENDING_APPROVAL) {
			throw new ApiException(HttpStatus.CONFLICT, "PLAN_NOT_PENDING", "Only a plan waiting for approval can be decided.");
		}
		return plan;
	}

	private ImplementationPlan require(UUID id) {
		return plans.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PLAN_NOT_FOUND", "Plan not found."));
	}

	private static String text(String value) {
		return value == null ? "" : value.trim();
	}

}
