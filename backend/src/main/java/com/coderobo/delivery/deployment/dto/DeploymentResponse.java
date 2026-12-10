package com.coderobo.delivery.deployment.dto;

import java.time.Instant;
import java.util.UUID;

import com.coderobo.delivery.deployment.entity.Deployment;

public record DeploymentResponse(
		UUID id,
		UUID projectId,
		UUID repositoryId,
		String commitSha,
		String environment,
		String status,
		String provider,
		String externalDeploymentId,
		Instant deployedAt,
		Instant createdAt) {

	public static DeploymentResponse from(Deployment deployment) {
		return new DeploymentResponse(deployment.getId(), deployment.getProjectId(), deployment.getRepositoryId(),
				deployment.getCommitSha(), deployment.getEnvironment(), deployment.getStatus().name(), deployment.getProvider(),
				deployment.getExternalDeploymentId(), deployment.getDeployedAt(), deployment.getCreatedAt());
	}

}
