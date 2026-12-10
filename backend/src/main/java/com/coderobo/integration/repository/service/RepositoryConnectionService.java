package com.coderobo.integration.repository.service;

import java.util.List;
import java.util.UUID;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.integration.github.app.GithubInstallationService;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.integration.repository.dto.RepositoryDtos.ConnectRequest;
import com.coderobo.integration.repository.dto.RepositoryDtos.Response;
import com.coderobo.integration.repository.entity.ConnectionStatus;
import com.coderobo.integration.repository.entity.RepositoryConnection;
import com.coderobo.integration.repository.persistence.RepositoryConnectionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepositoryConnectionService {

	private final RepositoryConnectionRepository connections;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final AuditService audit;
	private final GithubInstallationService github;

	public RepositoryConnectionService(RepositoryConnectionRepository connections, ProjectService projects,
			MembershipService memberships, AuditService audit, GithubInstallationService github) {
		this.connections = connections;
		this.projects = projects;
		this.memberships = memberships;
		this.audit = audit;
		this.github = github;
	}

	@Transactional
	public Response connect(UUID projectId, ConnectRequest request) {
		Project project = projects.requireExisting(projectId);
		ProjectMember member = memberships.requireProjectStaff(projectId);
		String provider = request.provider() == null || request.provider().isBlank() ? "GITHUB" : request.provider().trim();
		if (!"GITHUB".equals(provider)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "provider: must be GITHUB.");
		}
		String owner = request.owner().trim();
		String name = request.repositoryName().trim();
		String branch = request.defaultBranch() == null || request.defaultBranch().isBlank() ? "main" : request.defaultBranch().trim();
		String externalId = blankToNull(request.externalRepositoryId());
		String installation = blankToNull(request.installationReference());
		if (github.hasInstallations(projectId)) {
			var resolved = github.requireAccessible(projectId, owner, name);
			owner = resolved.repo().owner();
			name = resolved.repo().name();
			branch = resolved.repo().defaultBranch();
			externalId = String.valueOf(resolved.repo().id());
			installation = String.valueOf(resolved.installationId());
		}
		String finalOwner = owner;
		String finalName = name;
		String finalBranch = branch;
		String finalExternalId = externalId;
		String finalInstallation = installation;
		RepositoryConnection connection = connections
				.findByProjectIdAndProviderAndOwnerAndRepositoryName(projectId, provider, finalOwner, finalName)
				.orElseGet(() -> RepositoryConnection.connect(projectId, provider, finalExternalId, finalOwner, finalName,
						finalBranch, finalInstallation));
		if (connection.getId() != null) {
			connection.reconnect(finalExternalId, finalBranch, finalInstallation);
		}
		RepositoryConnection saved = connections.save(connection);
		audit.record(member.getUserId(), project.getWorkspaceId(), projectId, "REPOSITORY_CONNECTED", "REPOSITORY", saved.getId(),
				"SUCCESS", null);
		return Response.from(saved);
	}

	@Transactional(readOnly = true)
	public Page<Response> list(UUID projectId, int page, int size) {
		projects.requireExisting(projectId);
		memberships.requireProjectStaff(projectId);
		return connections.findByProjectId(projectId, PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
				.map(Response::from);
	}

	@Transactional(readOnly = true)
	public Response get(UUID id) {
		RepositoryConnection connection = require(id);
		memberships.requireProjectStaff(connection.getProjectId());
		return Response.from(connection);
	}

	@Transactional
	public Response disconnect(UUID id) {
		RepositoryConnection connection = require(id);
		Project project = projects.requireExisting(connection.getProjectId());
		ProjectMember member = memberships.requireProjectStaff(connection.getProjectId());
		connection.disconnect();
		audit.record(member.getUserId(), project.getWorkspaceId(), project.getId(), "REPOSITORY_DISCONNECTED", "REPOSITORY",
				connection.getId(), "SUCCESS", null);
		return Response.from(connection);
	}

	@Transactional(readOnly = true)
	public RepositoryConnection load(UUID id) {
		return require(id);
	}

	@Transactional(readOnly = true)
	public RepositoryConnection requireConnected(UUID id) {
		RepositoryConnection connection = require(id);
		if (connection.getConnectionStatus() != ConnectionStatus.CONNECTED) {
			throw new ApiException(HttpStatus.CONFLICT, "REPOSITORY_NOT_CONNECTED", "This repository is not connected.");
		}
		return connection;
	}

	@Transactional(readOnly = true)
	public List<RepositoryConnection> findConnected(String owner, String repositoryName) {
		return connections.findByOwnerAndRepositoryNameAndConnectionStatus(owner, repositoryName, ConnectionStatus.CONNECTED);
	}

	private RepositoryConnection require(UUID id) {
		return connections.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "REPOSITORY_NOT_FOUND", "Repository not found."));
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

}
