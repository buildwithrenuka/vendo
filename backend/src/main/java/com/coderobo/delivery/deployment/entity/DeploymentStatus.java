package com.coderobo.delivery.deployment.entity;

public enum DeploymentStatus {
	PENDING_DEPLOYMENT,
	DEPLOYMENT_SCHEDULED,
	DEPLOYING,
	DEPLOYED,
	DEPLOYMENT_FAILED;

	public static DeploymentStatus parse(String raw) {
		if (raw == null) {
			return null;
		}
		return switch (raw.trim().toLowerCase(java.util.Locale.ROOT).replace(' ', '_')) {
			case "pending", "pending_deployment", "queued" -> PENDING_DEPLOYMENT;
			case "scheduled", "deployment_scheduled" -> DEPLOYMENT_SCHEDULED;
			case "deploying", "in_progress", "in-progress" -> DEPLOYING;
			case "deployed", "success", "succeeded" -> DEPLOYED;
			case "failed", "failure", "deployment_failed" -> DEPLOYMENT_FAILED;
			default -> null;
		};
	}

	public boolean isActiveRollout() {
		return this == PENDING_DEPLOYMENT || this == DEPLOYMENT_SCHEDULED || this == DEPLOYING;
	}
}
