package com.coderobo.delivery.feedback.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.coderobo.ai.job.JobResponse;
import com.coderobo.ai.job.JobService;
import com.coderobo.ai.job.JobStatus;
import com.coderobo.ai.orchestrator.AgentJobRequested;
import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.ClarificationRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CommentRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CommentResponse;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CreateRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.Response;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.UpdateRequest;
import com.coderobo.delivery.feedback.entity.Feedback;
import com.coderobo.delivery.feedback.entity.FeedbackAttachment;
import com.coderobo.delivery.feedback.entity.FeedbackComment;
import com.coderobo.delivery.feedback.entity.FeedbackStatus;
import com.coderobo.delivery.feedback.repository.FeedbackAttachmentRepository;
import com.coderobo.delivery.feedback.repository.FeedbackCommentRepository;
import com.coderobo.delivery.feedback.repository.FeedbackRepository;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.entity.ProjectRole;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.notification.service.NotificationService;
import com.coderobo.account.project.service.ProjectService;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {

	private final FeedbackRepository feedbackItems;
	private final FeedbackCommentRepository comments;
	private final FeedbackAttachmentRepository attachments;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final JobService jobs;
	private final NotificationService notifications;
	private final AuditService audit;
	private final ApplicationEventPublisher events;

	public FeedbackService(FeedbackRepository feedbackItems, FeedbackCommentRepository comments,
			FeedbackAttachmentRepository attachments, ProjectService projects, MembershipService memberships, JobService jobs,
			NotificationService notifications, AuditService audit, ApplicationEventPublisher events) {
		this.feedbackItems = feedbackItems;
		this.comments = comments;
		this.attachments = attachments;
		this.projects = projects;
		this.memberships = memberships;
		this.jobs = jobs;
		this.notifications = notifications;
		this.audit = audit;
		this.events = events;
	}

	@Transactional
	public Response create(UUID projectId, CreateRequest request) {
		projects.requireExisting(projectId);
		ProjectMember member = memberships.requireProjectMember(projectId);
		String reference = "CR-" + feedbackItems.nextReference();
		Feedback feedback = feedbackItems.save(Feedback.create(projectId, member.getUserId(), reference, request.title().trim(),
				request.description().trim(), request.type(), request.priority()));
		if (request.attachments() != null) {
			for (var attachment : request.attachments()) {
				attachments.save(FeedbackAttachment.create(feedback.getId(), attachment.fileName().trim(),
						attachment.contentType().trim(), attachment.storageKey().trim()));
			}
		}
		return Response.from(feedback);
	}

	@Transactional(readOnly = true)
	public Page<Response> list(UUID projectId, int page, int size) {
		projects.requireExisting(projectId);
		ProjectMember member = memberships.requireProjectMember(projectId);
		var pageable = PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		Page<Feedback> result = member.getRole() == ProjectRole.CUSTOMER
				? feedbackItems.findByProjectIdAndSubmittedBy(projectId, member.getUserId(), pageable)
				: feedbackItems.findByProjectId(projectId, pageable);
		return result.map(Response::from);
	}

	@Transactional(readOnly = true)
	public Response get(UUID id) {
		return Response.from(requireReadable(id).feedback());
	}

	@Transactional
	public Response update(UUID id, UpdateRequest request) {
		if (request.title() == null && request.description() == null && request.priority() == null && request.status() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "At least one field is required.");
		}
		if (request.title() != null && request.title().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "title: must not be blank.");
		}
		if (request.description() != null && request.description().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "description: must not be blank.");
		}
		Readable readable = requireReadable(id);
		if (readable.member().getRole() == ProjectRole.CUSTOMER) {
			throw MembershipService.forbidden();
		}
		readable.feedback().change(blankToNull(request.title()), blankToNull(request.description()), request.priority(),
				request.status());
		return Response.from(readable.feedback());
	}

	@Transactional
	public CommentResponse comment(UUID id, CommentRequest request) {
		Readable readable = requireReadable(id);
		FeedbackComment comment = comments.save(FeedbackComment.create(id, readable.member().getUserId(), request.body().trim()));
		return CommentResponse.from(comment);
	}

	@Transactional
	public JobResponse triage(UUID id) {
		Readable readable = requireStaff(id);
		Feedback feedback = readable.feedback();
		var job = jobs.create(feedback.getProjectId(), "TRIAGE", feedback.getId(), readable.member().getUserId(), JobStatus.PENDING);
		var project = projects.requireExisting(feedback.getProjectId());
		audit.record(readable.member().getUserId(), project.getWorkspaceId(), project.getId(), "TRIAGE_REQUESTED", "FEEDBACK",
				feedback.getId(), "SUCCESS", job.getId().toString());
		events.publishEvent(new AgentJobRequested(job.getId()));
		return JobResponse.from(job);
	}

	@Transactional(readOnly = true)
	public TriageContext loadForAgent(UUID id) {
		Feedback feedback = require(id);
		List<Sibling> siblings = feedbackItems
				.findTop20ByProjectIdAndIdNotOrderByCreatedAtDesc(feedback.getProjectId(), feedback.getId())
				.stream()
				.map(item -> new Sibling(item.getId(), item.getReferenceCode(), item.getType().name(), item.getTitle()))
				.toList();
		return new TriageContext(feedback.getId(), feedback.getProjectId(), feedback.getReferenceCode(), feedback.getTitle(),
				feedback.getDescription(), feedback.getType().name(), feedback.getPriority().name(), siblings);
	}

	@Transactional
	public CommentResponse clarify(UUID id, ClarificationRequest request) {
		Readable readable = requireStaff(id);
		Feedback feedback = readable.feedback();
		if (feedback.getStatus() != FeedbackStatus.INFORMATION_REQUIRED) {
			feedback.change(null, null, null, FeedbackStatus.INFORMATION_REQUIRED);
		}
		String body = String.join("\n", request.questions().stream().map(String::trim).toList());
		FeedbackComment comment = comments.save(FeedbackComment.create(id, readable.member().getUserId(), body));
		notifications.notify(feedback.getSubmittedBy(), feedback.getProjectId(), "CLARIFICATION", "More information is needed",
				"A developer asked a question about " + feedback.getReferenceCode() + ".");
		return CommentResponse.from(comment);
	}

	@Transactional
	public void applyVerifiedDeployment(UUID feedbackId, boolean rolloutStarted, boolean deployed) {
		Feedback feedback = feedbackItems.findById(feedbackId).orElse(null);
		if (feedback == null) {
			return;
		}
		if (rolloutStarted) {
			feedback.applyVerified(FeedbackStatus.DEPLOYMENT_IN_PROGRESS);
		}
		if (deployed) {
			feedback.applyVerified(FeedbackStatus.DEPLOYMENT_IN_PROGRESS);
			feedback.applyVerified(FeedbackStatus.DEPLOYED);
			if (feedback.getStatus() == FeedbackStatus.DEPLOYED) {
				notifications.notify(feedback.getSubmittedBy(), feedback.getProjectId(), "DEPLOYMENT", "Request deployed",
						feedback.getReferenceCode() + " has been deployed.");
			}
		}
	}

	@Transactional(readOnly = true)
	public Feedback require(UUID id) {
		return feedbackItems.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "FEEDBACK_NOT_FOUND", "Feedback not found."));
	}

	private Readable requireStaff(UUID id) {
		Readable readable = requireReadable(id);
		if (readable.member().getRole() == ProjectRole.CUSTOMER) {
			throw MembershipService.forbidden();
		}
		return readable;
	}

	private Readable requireReadable(UUID id) {
		Feedback feedback = require(id);
		ProjectMember member = memberships.requireProjectMember(feedback.getProjectId());
		if (member.getRole() == ProjectRole.CUSTOMER && !feedback.getSubmittedBy().equals(member.getUserId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FEEDBACK_ACCESS_DENIED", "You can only read your own feedback.");
		}
		return new Readable(feedback, member);
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

	public record Readable(Feedback feedback, ProjectMember member) {
	}

	public record Sibling(UUID id, String referenceCode, String type, String title) {
	}

	public record TriageContext(
			UUID feedbackId,
			UUID projectId,
			String referenceCode,
			String title,
			String description,
			String type,
			String priority,
			List<Sibling> siblings) {

		public Set<UUID> siblingIds() {
			return siblings.stream().map(Sibling::id).collect(Collectors.toSet());
		}
	}

}
