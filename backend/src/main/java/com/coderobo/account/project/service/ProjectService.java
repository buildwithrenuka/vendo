package com.coderobo.account.project.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.account.membership.dto.MemberResponse;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.entity.ProjectRole;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.dto.ProjectDtos.CreateRequest;
import com.coderobo.account.project.dto.ProjectDtos.Response;
import com.coderobo.account.project.dto.ProjectDtos.UpdateRequest;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.repository.ProjectRepository;
import com.coderobo.account.user.entity.UserProfile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

	private final ProjectRepository projects;
	private final MembershipService memberships;
	private final AuditService audit;

	public ProjectService(ProjectRepository projects, MembershipService memberships, AuditService audit) {
		this.projects = projects;
		this.memberships = memberships;
		this.audit = audit;
	}

	@Transactional
	public Response create(UUID workspaceId, CreateRequest request) {
		memberships.requireWorkspaceManager(workspaceId);
		UserProfile creator = memberships.currentProfile();
		Project project = projects.saveAndFlush(Project.create(workspaceId, request.name().trim(), blankToNull(request.description()),
				creator.getId()));
		memberships.grantProjectRole(project.getId(), creator.getId(), ProjectRole.PROJECT_ADMIN);
		audit.record(creator.getId(), workspaceId, project.getId(), "PROJECT_CREATED", "PROJECT", project.getId(), "SUCCESS", null);
		return Response.from(project);
	}

	@Transactional(readOnly = true)
	public Page<Response> list(int page, int size) {
		Pageable pageable = PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return memberships.findCurrentProfile()
				.map(profile -> listFor(profile.getId(), pageable))
				.orElseGet(() -> new PageImpl<>(List.of(), pageable, 0));
	}

	private Page<Response> listFor(UUID userId, Pageable pageable) {
		Page<ProjectMember> membership = memberships.activeMemberships(userId, pageable);
		Map<UUID, Project> byId = projects.findAllById(membership.getContent().stream().map(ProjectMember::getProjectId).toList())
				.stream()
				.collect(Collectors.toMap(Project::getId, Function.identity()));
		List<Response> content = membership.getContent().stream()
				.map(member -> byId.get(member.getProjectId()))
				.filter(Objects::nonNull)
				.map(Response::from)
				.toList();
		return new PageImpl<>(content, pageable, membership.getTotalElements());
	}

	@Transactional(readOnly = true)
	public Response get(UUID id) {
		Project project = requireExisting(id);
		memberships.requireProjectMember(id);
		return Response.from(project);
	}

	@Transactional
	public Response update(UUID id, UpdateRequest request) {
		if (blank(request.name()) && request.description() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "At least one field is required.");
		}
		if (request.name() != null && request.name().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "name: must not be blank.");
		}
		Project project = requireExisting(id);
		ProjectMember member = memberships.requireProjectAdmin(id);
		project.rename(blank(request.name()) ? null : request.name().trim(), request.description());
		audit.record(member.getUserId(), project.getWorkspaceId(), project.getId(), "PROJECT_UPDATED", "PROJECT", project.getId(),
				"SUCCESS", null);
		return Response.from(project);
	}

	@Transactional(readOnly = true)
	public Page<MemberResponse> members(UUID id, int page, int size) {
		requireExisting(id);
		memberships.requireProjectMember(id);
		Pageable pageable = PageRequests.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
		Page<ProjectMember> result = memberships.activeProjectMembers(id, pageable);
		return new PageImpl<>(memberships.toProjectResponses(result.getContent()), pageable, result.getTotalElements());
	}

	@Transactional(readOnly = true)
	public Project requireExisting(UUID id) {
		return projects.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found."));
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

	private static boolean blank(String value) {
		return value == null || value.isBlank();
	}

}
