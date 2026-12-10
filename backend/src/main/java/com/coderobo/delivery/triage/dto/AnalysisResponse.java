package com.coderobo.delivery.triage.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.coderobo.delivery.triage.entity.FeedbackAnalysis;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public record AnalysisResponse(
		UUID id,
		UUID feedbackId,
		String category,
		String summary,
		String suggestedPriority,
		List<String> duplicateCandidates,
		List<String> missingInformation,
		List<String> clarificationQuestions,
		double confidence,
		Instant createdAt) {

	public static AnalysisResponse from(FeedbackAnalysis analysis, ObjectMapper mapper) {
		return new AnalysisResponse(analysis.getId(), analysis.getFeedbackId(), analysis.getCategory(), analysis.getSummary(),
				analysis.getSuggestedPriority(), read(mapper, analysis.getDuplicateCandidates()),
				read(mapper, analysis.getMissingInformation()), read(mapper, analysis.getClarificationQuestions()),
				analysis.getConfidence(), analysis.getCreatedAt());
	}

	private static List<String> read(ObjectMapper mapper, String json) {
		try {
			JsonNode node = mapper.readTree(json);
			if (!node.isArray()) {
				return List.of();
			}
			List<String> values = new ArrayList<>();
			for (JsonNode item : node) {
				String text = item.asText("").trim();
				if (!text.isBlank()) {
					values.add(text);
				}
			}
			return values;
		}
		catch (Exception exception) {
			return List.of();
		}
	}

}
