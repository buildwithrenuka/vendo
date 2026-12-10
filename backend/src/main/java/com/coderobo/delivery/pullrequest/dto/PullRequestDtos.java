package com.coderobo.delivery.pullrequest.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.ai.job.JobResponse;
import com.coderobo.delivery.codereview.entity.CodeReviewFinding;
import com.coderobo.delivery.pullrequest.entity.PullRequest;

public final class PullRequestDtos {

	private PullRequestDtos() {
	}

	public record Response(
			UUID id,
			UUID projectId,
			UUID repositoryId,
			int externalNumber,
			String title,
			String url,
			String headBranch,
			String baseBranch,
			String state,
			Instant createdAt,
			Instant updatedAt) {

		public static Response from(PullRequest pullRequest) {
			return new Response(pullRequest.getId(), pullRequest.getProjectId(), pullRequest.getRepositoryId(),
					pullRequest.getExternalNumber(), pullRequest.getTitle(), pullRequest.getUrl(), pullRequest.getHeadBranch(),
					pullRequest.getBaseBranch(), pullRequest.getState(), pullRequest.getCreatedAt(), pullRequest.getUpdatedAt());
		}
	}

	public record ReviewResponse(JobResponse job) {
	}

	public record FindingResponse(
			UUID id,
			String severity,
			String filePath,
			Integer lineNumber,
			String category,
			String description,
			String suggestion,
			Instant createdAt) {

		public static FindingResponse from(CodeReviewFinding finding) {
			return new FindingResponse(finding.getId(), finding.getSeverity().name(), finding.getFilePath(), finding.getLineNumber(),
					finding.getCategory(), finding.getDescription(), finding.getSuggestion(), finding.getCreatedAt());
		}
	}

}
