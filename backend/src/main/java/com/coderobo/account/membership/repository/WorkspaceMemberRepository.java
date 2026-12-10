package com.coderobo.account.membership.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.account.membership.entity.MembershipStatus;
import com.coderobo.account.membership.entity.WorkspaceMember;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, UUID> {

	Optional<WorkspaceMember> findByWorkspaceIdAndUserId(UUID workspaceId, UUID userId);

	Page<WorkspaceMember> findByUserIdAndStatus(UUID userId, MembershipStatus status, Pageable pageable);

	Page<WorkspaceMember> findByWorkspaceIdAndStatus(UUID workspaceId, MembershipStatus status, Pageable pageable);

}
