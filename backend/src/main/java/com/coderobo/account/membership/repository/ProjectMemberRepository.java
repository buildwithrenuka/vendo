package com.coderobo.account.membership.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import com.coderobo.account.membership.entity.MembershipStatus;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.entity.ProjectRole;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {

	Optional<ProjectMember> findByProjectIdAndUserId(UUID projectId, UUID userId);

	Page<ProjectMember> findByProjectIdAndStatus(UUID projectId, MembershipStatus status, Pageable pageable);

	Page<ProjectMember> findByUserIdAndStatus(UUID userId, MembershipStatus status, Pageable pageable);

	boolean existsByUserIdAndStatusAndRoleIn(UUID userId, MembershipStatus status, Collection<ProjectRole> roles);

}
