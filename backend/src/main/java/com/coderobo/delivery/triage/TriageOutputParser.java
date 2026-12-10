package com.coderobo.delivery.triage;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.coderobo.delivery.feedback.entity.FeedbackPriority;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class TriageOutputParser {

	private final ObjectMapper mapper;

	public TriageOutputParser(ObjectMapper mapper) {
		this.mapper = mapper;
	}

	public TriageOutput parse(String content, Set<UUID> allowedDuplicateIds) {
		try {
			JsonNode root = mapper.readTree(stripFence(content));
			if (!root.isObject()) {
				throw new IllegalArgumentException("Triage output must be a JSON object.");
			}
			String category = cut(text(root, "category"), 64);
			String summary = cut(text(root, "summary"), 8000);
			if (category.isBlank() || summary.isBlank()) {
				throw new IllegalArgumentException("Triage output is missing a category or summary.");
			}
			String priority = text(root, "suggestedPriority").toUpperCase();
			FeedbackPriority.valueOf(priority);
			double confidence = root.path("confidence").asDouble(-1);
			if (confidence < 0 || confidence > 1) {
				throw new IllegalArgumentException("Triage confidence must be between 0 and 1.");
			}
			List<String> duplicates = new ArrayList<>();
			for (String candidate : strings(root.path("duplicateCandidates"), 8)) {
				try {
					UUID id = UUID.fromString(candidate);
					if (allowedDuplicateIds.contains(id)) {
						duplicates.add(id.toString());
					}
				}
				catch (IllegalArgumentException ignored) {
					// The model may invent an id. Drop it.
				}
			}
			return new TriageOutput(category, summary, priority, fit(duplicates), fit(strings(root.path("missingInformation"), 8)),
					fit(strings(root.path("clarificationQuestions"), 8)), confidence);
		}
		catch (IllegalArgumentException exception) {
			throw exception;
		}
		catch (Exception exception) {
			throw new IllegalArgumentException("Triage output is not valid JSON.");
		}
	}

	private String fit(List<String> items) throws Exception {
		List<String> copy = new ArrayList<>(items);
		while (true) {
			String json = mapper.writeValueAsString(copy);
			if (json.length() <= 4000) {
				return json;
			}
			if (copy.isEmpty()) {
				return "[]";
			}
			copy.remove(copy.size() - 1);
		}
	}

	private static List<String> strings(JsonNode node, int maxItems) {
		List<String> values = new ArrayList<>();
		if (!node.isArray()) {
			return values;
		}
		for (JsonNode item : node) {
			if (values.size() == maxItems) {
				break;
			}
			String text = cut(item.asText("").trim(), 240);
			if (!text.isBlank()) {
				values.add(text);
			}
		}
		return values;
	}

	private static String text(JsonNode root, String field) {
		return root.path(field).asText("").trim();
	}

	private static String cut(String value, int max) {
		if (value.length() <= max) {
			return value;
		}
		return value.substring(0, max);
	}

	private static String stripFence(String content) {
		String trimmed = content == null ? "" : content.trim();
		if (!trimmed.startsWith("```")) {
			return trimmed;
		}
		int firstBreak = trimmed.indexOf('\n');
		int lastFence = trimmed.lastIndexOf("```");
		if (firstBreak < 0 || lastFence <= firstBreak) {
			return trimmed;
		}
		return trimmed.substring(firstBreak + 1, lastFence).trim();
	}

}
