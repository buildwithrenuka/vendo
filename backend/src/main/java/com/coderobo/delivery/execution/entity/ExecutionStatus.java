package com.coderobo.delivery.execution.entity;

public enum ExecutionStatus {
	PENDING,
	PROVISIONING,
	RUNNING,
	TESTING,
	WAITING_FOR_DEVELOPER,
	COMPLETED,
	FAILED,
	CANCELLED;

	public boolean canCancel() {
		return this == PENDING || this == PROVISIONING || this == RUNNING || this == TESTING || this == WAITING_FOR_DEVELOPER;
	}

	public boolean canRetry() {
		return this == FAILED || this == CANCELLED;
	}
}
