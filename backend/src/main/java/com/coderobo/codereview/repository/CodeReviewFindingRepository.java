package com.coderobo.codereview.repository;

import java.util.UUID;

import com.coderobo.codereview.entity.CodeReviewFinding;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodeReviewFindingRepository extends JpaRepository<CodeReviewFinding, UUID> {

	Page<CodeReviewFinding> findByPullRequestId(UUID pullRequestId, Pageable pageable);

}
