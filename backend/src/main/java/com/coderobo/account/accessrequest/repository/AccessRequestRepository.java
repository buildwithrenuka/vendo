package com.coderobo.account.accessrequest.repository;

import java.util.UUID;

import com.coderobo.account.accessrequest.entity.AccessRequest;
import com.coderobo.account.accessrequest.entity.AccessRequestStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, UUID> {

	Page<AccessRequest> findByProjectId(UUID projectId, Pageable pageable);

	boolean existsByProjectIdAndRequesterUserIdAndStatus(UUID projectId, UUID requesterUserId, AccessRequestStatus status);

}
