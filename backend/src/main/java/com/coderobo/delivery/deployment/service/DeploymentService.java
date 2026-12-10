package com.coderobo.delivery.deployment.service;

import java.util.UUID;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.delivery.deployment.dto.DeploymentResponse;
import com.coderobo.delivery.deployment.entity.Deployment;
import com.coderobo.delivery.deployment.entity.DeploymentStatus;
import com.coderobo.delivery.deployment.repository.DeploymentRepository;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.integration.github.webhook.WebhookEventService;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.integration.repository.entity.RepositoryConnection;
import com.coderobo.integration.repository.service.RepositoryConnectionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeploymentService {

	public record IngestResult(boolean duplicate, UUID deploymentId, String status) {
	}

	public record IngestCommand(String deliveryId, UUID projectId, UUID repositoryId, String commitSha, String environment,
			String status, String provider, String externalDeploymentId, UUID feedbackId) {
	}

	private final DeploymentRepository deployments;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final RepositoryConnectionService repositories;
	private final FeedbackService feedback;
	private final WebhookEventService events;
	private final AuditService audit;

	public DeploymentService(DeploymentRepository deployments, ProjectService projects, MembershipService memberships,
			RepositoryConnectionService repositories, FeedbackService feedback, WebhookEventService events, AuditService audit) {
		this.deployments = deployments;
		this.projects = projects;
		this.memberships = memberships;
		this.repositories = repositories;
		this.feedback = feedback;
		this.events = events;
		this.audit = audit;
	}

	@Transactional(readOnly = true)
	public Page<DeploymentResponse> list(UUID projectId, int page, int size) {
		projects.requireExisting(projectId);
		memberships.requireProjectMember(projectId);
		return deployments.findByProjectId(projectId, PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
				.map(DeploymentResponse::from);
	}

	@Transactional(readOnly = true)
	public DeploymentResponse get(UUID id) {
		Deployment deployment = deployments.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEPLOYMENT_NOT_FOUND", "Deployment not found."));
		memberships.requireProjectMember(deployment.getProjectId());
		return DeploymentResponse.from(deployment);
	}

	@Transactional
	public IngestResult ingest(IngestCommand command) {
		if (command.deliveryId() == null || command.deliveryId().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "delivery: is required.");
		}
		DeploymentStatus status = DeploymentStatus.parse(command.status());
		if (status == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DEPLOYMENT_STATUS", "Deployment status is not recognized.");
		}
		if (command.provider() == null || command.provider().isBlank() || command.commitSha() == null || command.commitSha().isBlank()
				|| command.environment() == null || command.environment().isBlank()
				|| command.externalDeploymentId() == null || command.externalDeploymentId().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Deployment event is missing required fields.");
		}
		if (command.projectId() == null || command.repositoryId() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "projectId and repositoryId are required.");
		}
		projects.requireExisting(command.projectId());
		RepositoryConnection repository = repositories.load(command.repositoryId());
		if (!repository.getProjectId().equals(command.projectId())) {
			throw new ApiException(HttpStatus.CONFLICT, "REPOSITORY_NOT_IN_PROJECT",
					"The repository is not connected to this project.");
		}
		String provider = command.provider().trim();
		String externalId = command.externalDeploymentId().trim();
		if (!events.claim(provider, command.deliveryId().trim(), status.name())) {
			return deployments.findByProviderAndExternalDeploymentId(provider, externalId)
					.map(existing -> new IngestResult(true, existing.getId(), existing.getStatus().name()))
					.orElseGet(() -> new IngestResult(true, null, status.name()));
		}
		Deployment deployment = deployments.findByProviderAndExternalDeploymentId(provider, externalId)
				.orElseGet(() -> Deployment.create(command.projectId(), command.repositoryId(), command.commitSha().trim(),
						command.environment().trim(), status, provider, externalId));
		if (deployment.getId() != null) {
			deployment.apply(command.commitSha().trim(), command.environment().trim(), status);
		}
		Deployment saved = deployments.saveAndFlush(deployment);
		if (command.feedbackId() != null) {
			feedback.applyVerifiedDeployment(command.feedbackId(), status.isActiveRollout(), status == DeploymentStatus.DEPLOYED);
		}
		audit.record(null, null, command.projectId(), "DEPLOYMENT_RECORDED", "DEPLOYMENT", saved.getId(), "SUCCESS", status.name());
		return new IngestResult(false, saved.getId(), saved.getStatus().name());
	}

}
