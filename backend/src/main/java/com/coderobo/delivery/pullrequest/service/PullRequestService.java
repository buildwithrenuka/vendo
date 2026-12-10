package com.coderobo.delivery.pullrequest.service;

import java.util.UUID;

import com.coderobo.ai.job.JobResponse;
import com.coderobo.ai.job.JobService;
import com.coderobo.ai.job.JobStatus;
import com.coderobo.audit.service.AuditService;
import com.coderobo.delivery.codereview.repository.CodeReviewFindingRepository;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.delivery.pullrequest.dto.PullRequestDtos.FindingResponse;
import com.coderobo.delivery.pullrequest.dto.PullRequestDtos.Response;
import com.coderobo.delivery.pullrequest.entity.PullRequest;
import com.coderobo.delivery.pullrequest.repository.PullRequestRepository;
import com.coderobo.integration.repository.entity.RepositoryConnection;
import com.coderobo.integration.repository.service.RepositoryConnectionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PullRequestService {

	private final PullRequestRepository pullRequests;
	private final CodeReviewFindingRepository findings;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final RepositoryConnectionService repositories;
	private final JobService jobs;
	private final AuditService audit;

	public PullRequestService(PullRequestRepository pullRequests, CodeReviewFindingRepository findings, ProjectService projects,
			MembershipService memberships, RepositoryConnectionService repositories, JobService jobs, AuditService audit) {
		this.pullRequests = pullRequests;
		this.findings = findings;
		this.projects = projects;
		this.memberships = memberships;
		this.repositories = repositories;
		this.jobs = jobs;
		this.audit = audit;
	}

	@Transactional(readOnly = true)
	public Page<Response> list(UUID projectId, int page, int size) {
		projects.requireExisting(projectId);
		memberships.requireProjectStaff(projectId);
		return pullRequests.findByProjectId(projectId, PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
				.map(Response::from);
	}

	@Transactional(readOnly = true)
	public Response get(UUID id) {
		return Response.from(requireStaff(id));
	}

	@Transactional
	public JobResponse requestReview(UUID id) {
		PullRequest pullRequest = requireStaff(id);
		Project project = projects.requireExisting(pullRequest.getProjectId());
		ProjectMember member = memberships.requireProjectStaff(pullRequest.getProjectId());
		var job = jobs.create(project.getId(), "CODE_REVIEW", pullRequest.getId(), member.getUserId(), JobStatus.PENDING);
		audit.record(member.getUserId(), project.getWorkspaceId(), project.getId(), "REVIEW_REQUESTED", "PULL_REQUEST",
				pullRequest.getId(), "SUCCESS", null);
		return JobResponse.from(job);
	}

	@Transactional(readOnly = true)
	public Page<FindingResponse> reviews(UUID id, int page, int size) {
		PullRequest pullRequest = requireStaff(id);
		return findings
				.findByPullRequestId(pullRequest.getId(), PageRequests.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt")))
				.map(FindingResponse::from);
	}

	@Transactional
	public void syncFromGitHub(String owner, String repositoryName, int number, String title, String url, String head, String base,
			String state) {
		for (RepositoryConnection connection : repositories.findConnected(owner, repositoryName)) {
			PullRequest pullRequest = pullRequests.findByRepositoryIdAndExternalNumber(connection.getId(), number)
					.orElseGet(() -> PullRequest.open(connection.getProjectId(), connection.getId(), number, title, url, head, base,
							state));
			if (pullRequest.getId() != null) {
				pullRequest.sync(title, url, head, base, state);
			}
			pullRequests.save(pullRequest);
		}
	}

	private PullRequest requireStaff(UUID id) {
		PullRequest pullRequest = pullRequests.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PULL_REQUEST_NOT_FOUND", "Pull request not found."));
		memberships.requireProjectStaff(pullRequest.getProjectId());
		return pullRequest;
	}

}
