package com.coderobo.delivery.execution.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.delivery.execution.entity.AiExecution;
import com.coderobo.delivery.execution.entity.ExecutionLog;

import jakarta.validation.constraints.NotNull;

public final class ExecutionDtos {

	private ExecutionDtos() {
	}

	public record StartRequest(@NotNull UUID repositoryId) {
	}

	public record Response(
			UUID id,
			UUID jobId,
			UUID planId,
			UUID repositoryId,
			String branchName,
			String workspaceReference,
			String status,
			Instant startedAt,
			Instant completedAt,
			Instant createdAt) {

		public static Response from(AiExecution execution, UUID jobId) {
			return new Response(execution.getId(), jobId, execution.getPlanId(), execution.getRepositoryId(),
					execution.getBranchName(), execution.getWorkspaceReference(), execution.getStatus().name(),
					execution.getStartedAt(), execution.getCompletedAt(), execution.getCreatedAt());
		}
	}

	public record LogResponse(UUID id, String level, String message, Instant createdAt) {

		public static LogResponse from(ExecutionLog log) {
			return new LogResponse(log.getId(), log.getLevel(), log.getMessage(), log.getCreatedAt());
		}
	}

}
