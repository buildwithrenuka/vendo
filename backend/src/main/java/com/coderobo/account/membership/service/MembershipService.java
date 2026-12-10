package com.coderobo.account.membership.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.coderobo.account.membership.dto.MemberResponse;

import com.coderobo.common.exception.ApiException;
import com.coderobo.account.membership.entity.MembershipStatus;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.entity.ProjectRole;
import com.coderobo.account.membership.entity.WorkspaceMember;
import com.coderobo.account.membership.entity.WorkspaceRole;
import com.coderobo.account.membership.repository.ProjectMemberRepository;
import com.coderobo.account.membership.repository.WorkspaceMemberRepository;
import com.coderobo.security.token.CurrentIdentity;
import com.coderobo.account.user.entity.UserProfile;
import com.coderobo.account.user.service.UserProfileService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipService {

	private final WorkspaceMemberRepository workspaceMembers;
	private final ProjectMemberRepository projectMembers;
	private final UserProfileService profiles;

	public MembershipService(WorkspaceMemberRepository workspaceMembers, ProjectMemberRepository projectMembers,
			UserProfileService profiles) {
		this.workspaceMembers = workspaceMembers;
		this.projectMembers = projectMembers;
		this.profiles = profiles;
	}

	@Transactional
	public void addWorkspaceOwner(UUID workspaceId, UUID userId) {
		workspaceMembers.save(WorkspaceMember.owner(workspaceId, userId));
	}

	@Transactional(readOnly = true)
	public Page<UUID> activeWorkspaceIds(UUID userId, Pageable pageable) {
		return workspaceMembers.findByUserIdAndStatus(userId, MembershipStatus.ACTIVE, pageable)
				.map(WorkspaceMember::getWorkspaceId);
	}

	@Transactional(readOnly = true)
	public boolean isActiveWorkspaceMember(UUID workspaceId, UUID userId) {
		return findActiveWorkspaceMember(workspaceId, userId).isPresent();
	}

	@Transactional(readOnly = true)
	public Optional<WorkspaceMember> findActiveWorkspaceMember(UUID workspaceId, UUID userId) {
		return workspaceMembers.findByWorkspaceIdAndUserId(workspaceId, userId)
				.filter(member -> member.getStatus() == MembershipStatus.ACTIVE);
	}

	@Transactional(readOnly = true)
	public Page<WorkspaceMember> activeWorkspaceMembers(UUID workspaceId, Pageable pageable) {
		return workspaceMembers.findByWorkspaceIdAndStatus(workspaceId, MembershipStatus.ACTIVE, pageable);
	}

	@Transactional(readOnly = true)
	public Optional<UserProfile> findCurrentProfile() {
		return profiles.find(CurrentIdentity.get());
	}

	@Transactional(readOnly = true)
	public UserProfile currentProfile() {
		return findCurrentProfile().orElseThrow(MembershipService::unauthenticated);
	}

	@Transactional
	public UserProfile ensureCurrentProfile() {
		return profiles.ensure(CurrentIdentity.get());
	}

	@Transactional(readOnly = true)
	public WorkspaceMember requireWorkspaceMember(UUID workspaceId) {
		UserProfile profile = currentProfile();
		return findActiveWorkspaceMember(workspaceId, profile.getId()).orElseThrow(MembershipService::workspaceDenied);
	}

	@Transactional(readOnly = true)
	public WorkspaceMember requireWorkspaceManager(UUID workspaceId) {
		WorkspaceMember member = requireWorkspaceMember(workspaceId);
		if (member.getRole() != WorkspaceRole.WORKSPACE_OWNER && member.getRole() != WorkspaceRole.WORKSPACE_ADMIN) {
			throw forbidden();
		}
		return member;
	}

	@Transactional(readOnly = true)
	public Page<ProjectMember> activeMemberships(UUID userId, Pageable pageable) {
		return projectMembers.findByUserIdAndStatus(userId, MembershipStatus.ACTIVE, pageable);
	}

	@Transactional(readOnly = true)
	public Page<ProjectMember> activeProjectMembers(UUID projectId, Pageable pageable) {
		return projectMembers.findByProjectIdAndStatus(projectId, MembershipStatus.ACTIVE, pageable);
	}

	@Transactional(readOnly = true)
	public Optional<ProjectMember> findProjectMember(UUID projectId, UUID userId) {
		return projectMembers.findByProjectIdAndUserId(projectId, userId);
	}

	@Transactional(readOnly = true)
	public ProjectMember requireProjectMember(UUID projectId) {
		UserProfile profile = currentProfile();
		return projectMembers.findByProjectIdAndUserId(projectId, profile.getId())
				.filter(member -> member.getStatus() == MembershipStatus.ACTIVE)
				.orElseThrow(MembershipService::projectDenied);
	}

	@Transactional(readOnly = true)
	public void requireAnyProjectStaff() {
		UserProfile profile = currentProfile();
		boolean staff = projectMembers.existsByUserIdAndStatusAndRoleIn(profile.getId(), MembershipStatus.ACTIVE,
				java.util.List.of(ProjectRole.PROJECT_ADMIN, ProjectRole.DEVELOPER));
		if (!staff) {
			throw forbidden();
		}
	}

	@Transactional(readOnly = true)
	public ProjectMember requireProjectStaff(UUID projectId) {
		ProjectMember member = requireProjectMember(projectId);
		if (member.getRole() == ProjectRole.CUSTOMER) {
			throw forbidden();
		}
		return member;
	}

	@Transactional(readOnly = true)
	public ProjectMember requireProjectAdmin(UUID projectId) {
		ProjectMember member = requireProjectMember(projectId);
		if (member.getRole() != ProjectRole.PROJECT_ADMIN) {
			throw forbidden();
		}
		return member;
	}

	@Transactional(readOnly = true)
	public List<MemberResponse> toWorkspaceResponses(List<WorkspaceMember> members) {
		Map<UUID, UserProfile> byId = index(members.stream().map(WorkspaceMember::getUserId).toList());
		return members.stream()
				.map(member -> response(member.getId(), member.getUserId(), member.getRole().name(), member.getStatus().name(),
						member.getCreatedAt(), byId))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<MemberResponse> toProjectResponses(List<ProjectMember> members) {
		Map<UUID, UserProfile> byId = index(members.stream().map(ProjectMember::getUserId).toList());
		return members.stream()
				.map(member -> response(member.getId(), member.getUserId(), member.getRole().name(), member.getStatus().name(),
						member.getCreatedAt(), byId))
				.toList();
	}

	@Transactional
	public ProjectMember grantProjectRole(UUID projectId, UUID userId, ProjectRole role) {
		Optional<ProjectMember> existing = projectMembers.findByProjectIdAndUserId(projectId, userId);
		if (existing.isPresent()) {
			ProjectMember member = existing.get();
			if (member.getStatus() == MembershipStatus.ACTIVE) {
				throw new ApiException(HttpStatus.CONFLICT, "ALREADY_A_MEMBER", "This user is already a project member.");
			}
			member.grant(role);
			return projectMembers.save(member);
		}
		return projectMembers.save(ProjectMember.create(projectId, userId, role));
	}

	public static ApiException projectDenied() {
		return new ApiException(HttpStatus.FORBIDDEN, "PROJECT_ACCESS_DENIED", "You do not have access to this project.");
	}

	public static ApiException workspaceDenied() {
		return new ApiException(HttpStatus.FORBIDDEN, "WORKSPACE_ACCESS_DENIED", "You do not have access to this workspace.");
	}

	public static ApiException forbidden() {
		return new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not have permission to perform this action.");
	}

	private Map<UUID, UserProfile> index(List<UUID> ids) {
		return profiles.findAll(ids).stream().collect(Collectors.toMap(UserProfile::getId, Function.identity()));
	}

	private static MemberResponse response(UUID id, UUID userId, String role, String status, java.time.Instant createdAt,
			Map<UUID, UserProfile> byId) {
		UserProfile profile = byId.get(userId);
		return new MemberResponse(id, userId, profile == null ? "" : profile.getDisplayName(),
				profile == null ? "" : profile.getEmail(), role, status, createdAt);
	}

	private static ApiException unauthenticated() {
		return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Authentication is required.");
	}

}
