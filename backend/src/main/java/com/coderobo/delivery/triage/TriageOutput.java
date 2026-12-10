package com.coderobo.delivery.triage;

public record TriageOutput(
		String category,
		String summary,
		String suggestedPriority,
		String duplicateCandidates,
		String missingInformation,
		String clarificationQuestions,
		double confidence) {
}
