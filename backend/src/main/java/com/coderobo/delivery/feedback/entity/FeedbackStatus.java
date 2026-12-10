package com.coderobo.delivery.feedback.entity;

public enum FeedbackStatus {
	SUBMITTED,
	UNDER_REVIEW,
	INFORMATION_REQUIRED,
	APPROVED_FOR_DEVELOPMENT,
	IN_DEVELOPMENT,
	IN_REVIEW,
	APPROVED_FOR_RELEASE,
	DEPLOYMENT_IN_PROGRESS,
	DEPLOYED,
	CLOSED;

	public boolean staffCanMoveTo(FeedbackStatus next) {
		return switch (this) {
			case SUBMITTED -> next == UNDER_REVIEW || next == INFORMATION_REQUIRED || next == CLOSED;
			case UNDER_REVIEW -> next == INFORMATION_REQUIRED || next == APPROVED_FOR_DEVELOPMENT || next == CLOSED;
			case INFORMATION_REQUIRED -> next == UNDER_REVIEW || next == CLOSED;
			case APPROVED_FOR_DEVELOPMENT -> next == IN_DEVELOPMENT || next == CLOSED;
			case IN_DEVELOPMENT -> next == IN_REVIEW || next == CLOSED;
			case IN_REVIEW -> next == APPROVED_FOR_RELEASE || next == IN_DEVELOPMENT || next == CLOSED;
			case APPROVED_FOR_RELEASE, DEPLOYMENT_IN_PROGRESS -> next == CLOSED;
			case DEPLOYED -> next == CLOSED;
			case CLOSED -> false;
		};
	}

	public boolean verifiedCanMoveTo(FeedbackStatus next) {
		return switch (this) {
			case APPROVED_FOR_RELEASE -> next == DEPLOYMENT_IN_PROGRESS;
			case DEPLOYMENT_IN_PROGRESS -> next == DEPLOYED;
			default -> false;
		};
	}
}
