package com.coderobo.delivery.execution.service;

import java.util.List;
import java.util.UUID;

import com.coderobo.ai.job.JobService;
import com.coderobo.ai.job.JobStatus;
import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.delivery.execution.dto.ExecutionDtos.LogResponse;
import com.coderobo.delivery.execution.dto.ExecutionDtos.Response;
import com.coderobo.delivery.execution.dto.ExecutionDtos.StartRequest;
import com.coderobo.delivery.execution.entity.AiExecution;
import com.coderobo.delivery.execution.entity.ExecutionLog;
import com.coderobo.delivery.execution.repository.AiExecutionRepository;
import com.coderobo.delivery.execution.repository.ExecutionLogRepository;
import com.coderobo.delivery.feedback.entity.Feedback;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.delivery.planning.entity.ImplementationPlan;
import com.coderobo.delivery.planning.service.PlanningService;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.integration.repository.entity.RepositoryConnection;
import com.coderobo.integration.repository.service.RepositoryConnectionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExecutionService {

	private final AiExecutionRepository executions;
	private final ExecutionLogRepository logs;
	private final PlanningService plans;
	private final FeedbackService feedbackItems;
	private final RepositoryConnectionService repositories;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final JobService jobs;
	private final AuditService audit;

	public ExecutionService(AiExecutionRepository executions, ExecutionLogRepository logs, PlanningService plans,
			FeedbackService feedbackItems, RepositoryConnectionService repositories, ProjectService projects,
			MembershipService memberships, JobService jobs, AuditService audit) {
		this.executions = executions;
		this.logs = logs;
		this.plans = plans;
		this.feedbackItems = feedbackItems;
		this.repositories = repositories;
		this.projects = projects;
		this.memberships = memberships;
		this.jobs = jobs;
		this.audit = audit;
	}

	@Transactional
	public Response start(UUID planId, StartRequest request) {
		ImplementationPlan plan = plans.requireApproved(planId);
		Feedback feedback = feedbackItems.require(plan.getFeedbackId());
		Project project = projects.requireExisting(feedback.getProjectId());
		ProjectMember member = memberships.requireProjectStaff(project.getId());
		RepositoryConnection repository = repositories.requireConnected(request.repositoryId());
		if (!repository.getProjectId().equals(project.getId())) {
			throw new ApiException(HttpStatus.CONFLICT, "REPOSITORY_NOT_IN_PROJECT",
					"The repository is not connected to this project.");
		}
		AiExecution execution = executions.save(AiExecution.create(plan.getId(), repository.getId()));
		logs.save(ExecutionLog.create(execution.getId(), "INFO", "Execution queued for branch " + execution.getBranchName() + "."));
		var job = jobs.create(project.getId(), "EXECUTION", execution.getId(), member.getUserId(), JobStatus.PENDING);
		audit.record(member.getUserId(), project.getWorkspaceId(), project.getId(), "EXECUTION_STARTED", "EXECUTION",
				execution.getId(), "SUCCESS", null);
		return Response.from(execution, job.getId());
	}

	@Transactional(readOnly = true)
	public Response get(UUID id) {
		AiExecution execution = requireStaffExecution(id);
		return Response.from(execution, null);
	}

	@Transactional(readOnly = true)
	public Page<LogResponse> logs(UUID id, int page, int size) {
		requireStaffExecution(id);
		return logs.findByExecutionId(id, PageRequests.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt")))
				.map(LogResponse::from);
	}

	@Transactional
	public Response cancel(UUID id) {
		AiExecution execution = requireStaffExecution(id);
		if (!execution.getStatus().canCancel()) {
			throw new ApiException(HttpStatus.CONFLICT, "EXECUTION_NOT_CANCELLABLE", "This execution can no longer be cancelled.");
		}
		execution.cancel();
		jobs.markLatest("EXECUTION", execution.getId(), JobStatus.CANCELLED);
		logs.save(ExecutionLog.create(execution.getId(), "INFO", "Execution cancelled."));
		return Response.from(execution, null);
	}

	@Transactional
	public Response retry(UUID id) {
		AiExecution execution = requireStaffExecution(id);
		if (!execution.getStatus().canRetry()) {
			throw new ApiException(HttpStatus.CONFLICT, "EXECUTION_NOT_RETRYABLE", "Only a failed or cancelled execution can be retried.");
		}
		execution.retry();
		jobs.markLatest("EXECUTION", execution.getId(), JobStatus.PENDING);
		logs.save(ExecutionLog.create(execution.getId(), "INFO", "Execution queued for retry."));
		return Response.from(execution, null);
	}

	@Transactional(readOnly = true)
	public UUID projectId(UUID executionId) {
		AiExecution execution = requireStaffExecution(executionId);
		ImplementationPlan plan = plans.load(execution.getPlanId());
		return feedbackItems.require(plan.getFeedbackId()).getProjectId();
	}

	@Transactional(readOnly = true)
	public AiExecution requireApprovedExecution(UUID id) {
		AiExecution execution = requireStaffExecution(id);
		plans.requireApproved(execution.getPlanId());
		return execution;
	}

	@Transactional
	public void recordAgentNote(UUID executionId, String message) {
		AiExecution execution = requireApprovedExecution(executionId);
		String text = message == null ? "" : message.trim();
		if (text.length() > 500) {
			text = text.substring(0, 500);
		}
		logs.save(ExecutionLog.create(execution.getId(), "INFO", text));
	}

	@Transactional(readOnly = true)
	public List<BranchView> branches(UUID repositoryId) {
		RepositoryConnection connection = repositories.requireConnected(repositoryId);
		memberships.requireProjectStaff(connection.getProjectId());
		return executions.findByRepositoryIdOrderByCreatedAtDesc(repositoryId).stream()
				.map(execution -> new BranchView(execution.getId(), execution.getBranchName(), execution.getStatus().name()))
				.toList();
	}

	public record BranchView(UUID executionId, String branchName, String status) {
	}

	@Transactional(readOnly = true)
	public AiExecution requireStaffExecution(UUID id) {
		AiExecution execution = executions.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "EXECUTION_NOT_FOUND", "Execution not found."));
		ImplementationPlan plan = plans.load(execution.getPlanId());
		Feedback feedback = feedbackItems.require(plan.getFeedbackId());
		memberships.requireProjectStaff(feedback.getProjectId());
		return execution;
	}

}
