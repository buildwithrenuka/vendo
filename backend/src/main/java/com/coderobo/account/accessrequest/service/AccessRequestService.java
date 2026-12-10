package com.coderobo.account.accessrequest.service;

import java.util.UUID;

import com.coderobo.account.accessrequest.dto.AccessRequestDtos.CreateRequest;
import com.coderobo.account.accessrequest.dto.AccessRequestDtos.Response;
import com.coderobo.account.accessrequest.entity.AccessRequest;
import com.coderobo.account.accessrequest.entity.AccessRequestStatus;
import com.coderobo.account.accessrequest.repository.AccessRequestRepository;
import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.account.membership.entity.MembershipStatus;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.entity.ProjectRole;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.notification.service.NotificationService;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.account.user.entity.UserProfile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessRequestService {

	private final AccessRequestRepository requests;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final AuditService audit;
	private final NotificationService notifications;

	public AccessRequestService(AccessRequestRepository requests, ProjectService projects, MembershipService memberships,
			AuditService audit, NotificationService notifications) {
		this.requests = requests;
		this.projects = projects;
		this.memberships = memberships;
		this.audit = audit;
		this.notifications = notifications;
	}

	@Transactional
	public Response create(UUID projectId, CreateRequest request) {
		Project project = projects.requireExisting(projectId);
		UserProfile requester = memberships.ensureCurrentProfile();
		memberships.findProjectMember(projectId, requester.getId())
				.filter(member -> member.getStatus() == MembershipStatus.ACTIVE)
				.ifPresent(member -> {
					throw new ApiException(HttpStatus.CONFLICT, "ALREADY_A_MEMBER", "This user is already a project member.");
				});
		if (requests.existsByProjectIdAndRequesterUserIdAndStatus(projectId, requester.getId(), AccessRequestStatus.PENDING)) {
			throw new ApiException(HttpStatus.CONFLICT, "ACCESS_REQUEST_PENDING", "A request for this project is already pending.");
		}
		String message = request.message() == null || request.message().isBlank() ? null : request.message().trim();
		AccessRequest saved = requests.save(AccessRequest.create(projectId, requester.getId(), message));
		audit.record(requester.getId(), project.getWorkspaceId(), projectId, "ACCESS_REQUESTED", "ACCESS_REQUEST", saved.getId(),
				"SUCCESS", null);
		return Response.from(saved);
	}

	@Transactional(readOnly = true)
	public Page<Response> list(UUID projectId, int page, int size) {
		projects.requireExisting(projectId);
		memberships.requireProjectAdmin(projectId);
		return requests.findByProjectId(projectId, PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
				.map(Response::from);
	}

	@Transactional
	public Response approve(UUID id) {
		return resolve(id, AccessRequestStatus.APPROVED, "ACCESS_APPROVED");
	}

	@Transactional
	public Response reject(UUID id) {
		return resolve(id, AccessRequestStatus.REJECTED, "ACCESS_REJECTED");
	}

	private Response resolve(UUID id, AccessRequestStatus status, String action) {
		AccessRequest request = requests.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCESS_REQUEST_NOT_FOUND", "Access request not found."));
		Project project = projects.requireExisting(request.getProjectId());
		ProjectMember admin = memberships.requireProjectAdmin(request.getProjectId());
		if (request.getStatus() != AccessRequestStatus.PENDING) {
			throw new ApiException(HttpStatus.CONFLICT, "ACCESS_REQUEST_NOT_PENDING", "This access request is no longer pending.");
		}
		if (status == AccessRequestStatus.APPROVED) {
			memberships.grantProjectRole(request.getProjectId(), request.getRequesterUserId(), ProjectRole.CUSTOMER);
			notifications.notify(request.getRequesterUserId(), request.getProjectId(), "ACCESS", "Project access approved",
					"Your request to join " + project.getName() + " was approved.");
		}
		request.resolve(status, admin.getUserId());
		audit.record(admin.getUserId(), project.getWorkspaceId(), project.getId(), action, "ACCESS_REQUEST", request.getId(),
				"SUCCESS", null);
		return Response.from(request);
	}

}
