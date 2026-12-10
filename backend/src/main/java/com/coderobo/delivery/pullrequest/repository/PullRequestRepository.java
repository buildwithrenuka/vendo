package com.coderobo.delivery.pullrequest.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.delivery.pullrequest.entity.PullRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PullRequestRepository extends JpaRepository<PullRequest, UUID> {

	Page<PullRequest> findByProjectId(UUID projectId, Pageable pageable);

	Optional<PullRequest> findByRepositoryIdAndExternalNumber(UUID repositoryId, int externalNumber);

}
