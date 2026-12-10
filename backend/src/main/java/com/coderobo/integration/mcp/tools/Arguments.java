package com.coderobo.integration.mcp.tools;

import java.util.UUID;

import com.coderobo.common.exception.ApiException;
import tools.jackson.databind.JsonNode;

import org.springframework.http.HttpStatus;

public final class Arguments {

	private Arguments() {
	}

	public static UUID requiredUuid(JsonNode arguments, String field) {
		String value = requiredText(arguments, field, 64);
		try {
			return UUID.fromString(value);
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": must be a UUID.");
		}
	}

	public static UUID optionalUuid(JsonNode arguments, String field) {
		String value = optionalText(arguments, field);
		if (value == null) {
			return null;
		}
		try {
			return UUID.fromString(value);
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": must be a UUID.");
		}
	}

	public static String requiredText(JsonNode arguments, String field, int max) {
		String value = optionalText(arguments, field);
		if (value == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": is required.");
		}
		if (value.length() > max) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": is too long.");
		}
		return value;
	}

	public static String optionalText(JsonNode arguments, String field, int max) {
		String value = optionalText(arguments, field);
		if (value != null && value.length() > max) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": is too long.");
		}
		return value;
	}

	public static String optionalText(JsonNode arguments, String field) {
		if (arguments == null || !arguments.isObject()) {
			return null;
		}
		JsonNode node = arguments.get(field);
		if (node == null || node.isNull()) {
			return null;
		}
		String value = node.asText().trim();
		return value.isEmpty() ? null : value;
	}

	public static int page(JsonNode arguments, String field) {
		return bounded(arguments, field, 0, 0, 10_000);
	}

	public static int size(JsonNode arguments) {
		return bounded(arguments, "size", 20, 1, 50);
	}

	public static <E extends Enum<E>> E requiredEnum(Class<E> type, JsonNode arguments, String field) {
		String raw = requiredText(arguments, field, 64);
		try {
			return Enum.valueOf(type, raw);
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": is invalid.");
		}
	}

	private static int bounded(JsonNode arguments, String field, int fallback, int min, int max) {
		if (arguments == null || !arguments.isObject()) {
			return fallback;
		}
		JsonNode node = arguments.get(field);
		if (node == null || node.isNull()) {
			return fallback;
		}
		if (!node.isNumber()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": must be a number.");
		}
		int value = node.asInt();
		if (value < min || value > max) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": is out of range.");
		}
		return value;
	}

}
