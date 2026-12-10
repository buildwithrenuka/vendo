package com.coderobo.account.workspace.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.account.membership.dto.MemberResponse;
import com.coderobo.account.membership.entity.WorkspaceMember;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.security.token.CurrentIdentity;
import com.coderobo.account.user.entity.UserProfile;
import com.coderobo.account.user.service.UserProfileService;
import com.coderobo.account.workspace.dto.CreateWorkspaceRequest;
import com.coderobo.account.workspace.dto.UpdateWorkspaceRequest;
import com.coderobo.account.workspace.dto.WorkspaceResponse;
import com.coderobo.account.workspace.entity.Workspace;
import com.coderobo.account.workspace.repository.WorkspaceRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {

	private static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");

	private final WorkspaceRepository workspaces;
	private final UserProfileService profiles;
	private final MembershipService memberships;
	private final AuditService audit;

	public WorkspaceService(WorkspaceRepository workspaces, UserProfileService profiles, MembershipService memberships,
			AuditService audit) {
		this.workspaces = workspaces;
		this.profiles = profiles;
		this.memberships = memberships;
		this.audit = audit;
	}

	@Transactional(readOnly = true)
	public Page<WorkspaceResponse> list(int page, int size) {
		Pageable pageable = PageRequests.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return profiles.find(CurrentIdentity.get())
				.map(profile -> listFor(profile.getId(), pageable))
				.orElseGet(() -> new PageImpl<>(List.of(), pageable, 0));
	}

	@Transactional(readOnly = true)
	public WorkspaceResponse get(UUID id) {
		Workspace workspace = workspaces.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "WORKSPACE_NOT_FOUND", "Workspace not found."));
		UserProfile profile = profiles.find(CurrentIdentity.get()).orElseThrow(WorkspaceService::denied);
		if (!memberships.isActiveWorkspaceMember(id, profile.getId())) {
			throw denied();
		}
		return WorkspaceResponse.from(workspace);
	}

	@Transactional
	public WorkspaceResponse create(CreateWorkspaceRequest request) {
		UserProfile owner = profiles.ensure(CurrentIdentity.get());
		String slug = resolveSlug(request);
		if (workspaces.existsBySlug(slug)) {
			throw slugTaken();
		}
		try {
			Workspace workspace = workspaces.saveAndFlush(Workspace.create(request.name().trim(), slug, owner.getId()));
			memberships.addWorkspaceOwner(workspace.getId(), owner.getId());
			return WorkspaceResponse.from(workspace);
		}
		catch (DataIntegrityViolationException exception) {
			throw slugTaken();
		}
	}

	@Transactional
	public WorkspaceResponse update(UUID id, UpdateWorkspaceRequest request) {
		if ((request.name() == null || request.name().isBlank()) && (request.slug() == null || request.slug().isBlank())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "At least one field is required.");
		}
		Workspace workspace = workspaces.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "WORKSPACE_NOT_FOUND", "Workspace not found."));
		WorkspaceMember member = memberships.requireWorkspaceManager(id);
		String name = request.name() == null || request.name().isBlank() ? null : request.name().trim();
		String slug = request.slug() == null || request.slug().isBlank() ? null : request.slug().trim();
		if (slug != null && !SLUG.matcher(slug).matches()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
					"slug: must be lowercase letters, numbers, and hyphens.");
		}
		if (slug != null && workspaces.existsBySlugAndIdNot(slug, id)) {
			throw slugTaken();
		}
		workspace.rename(name, slug);
		try {
			workspaces.saveAndFlush(workspace);
		}
		catch (DataIntegrityViolationException exception) {
			throw slugTaken();
		}
		audit.record(member.getUserId(), workspace.getId(), null, "WORKSPACE_UPDATED", "WORKSPACE", workspace.getId(), "SUCCESS",
				null);
		return WorkspaceResponse.from(workspace);
	}

	@Transactional(readOnly = true)
	public Page<MemberResponse> members(UUID id, int page, int size) {
		if (workspaces.findById(id).isEmpty()) {
			throw new ApiException(HttpStatus.NOT_FOUND, "WORKSPACE_NOT_FOUND", "Workspace not found.");
		}
		memberships.requireWorkspaceMember(id);
		Pageable pageable = PageRequests.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
		Page<WorkspaceMember> result = memberships.activeWorkspaceMembers(id, pageable);
		return new PageImpl<>(memberships.toWorkspaceResponses(result.getContent()), pageable, result.getTotalElements());
	}

	private Page<WorkspaceResponse> listFor(UUID userId, Pageable pageable) {
		Page<UUID> ids = memberships.activeWorkspaceIds(userId, pageable);
		Map<UUID, Workspace> byId = workspaces.findAllById(ids.getContent()).stream()
				.collect(Collectors.toMap(Workspace::getId, Function.identity()));
		List<WorkspaceResponse> content = ids.getContent().stream()
				.map(byId::get)
				.filter(Objects::nonNull)
				.map(WorkspaceResponse::from)
				.toList();
		return new PageImpl<>(content, pageable, ids.getTotalElements());
	}

	private static String resolveSlug(CreateWorkspaceRequest request) {
		if (request.slug() != null && !request.slug().isBlank()) {
			String slug = request.slug().trim();
			if (!SLUG.matcher(slug).matches()) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
						"slug: must be lowercase letters, numbers, and hyphens.");
			}
			return slug;
		}
		String generated = request.name().trim().toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9]+", "-")
				.replaceAll("(^-|-$)", "");
		if (generated.isBlank() || !SLUG.matcher(generated).matches()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
					"name: must contain a letter or number so a slug can be created.");
		}
		if (generated.length() > 80) {
			generated = generated.substring(0, 80).replaceAll("-$", "");
		}
		return generated;
	}

	private static ApiException slugTaken() {
		return new ApiException(HttpStatus.CONFLICT, "SLUG_ALREADY_EXISTS", "A workspace with this slug already exists.");
	}

	private static ApiException denied() {
		return new ApiException(HttpStatus.FORBIDDEN, "WORKSPACE_ACCESS_DENIED",
				"You do not have access to this workspace.");
	}

}
