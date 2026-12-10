package com.coderobo.integration.mcp.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Schema {

	private Schema() {
	}

	static Map<String, Object> object(List<String> required, Map<String, Object> properties) {
		Map<String, Object> schema = new LinkedHashMap<>();
		schema.put("type", "object");
		schema.put("properties", properties);
		schema.put("required", required);
		schema.put("additionalProperties", false);
		return schema;
	}

	static Map<String, Object> properties(Map.Entry<String, Object>... entries) {
		Map<String, Object> properties = new LinkedHashMap<>();
		for (Map.Entry<String, Object> entry : entries) {
			properties.put(entry.getKey(), entry.getValue());
		}
		return properties;
	}

	static Map.Entry<String, Object> prop(String name, String type, String description) {
		Map<String, Object> property = new LinkedHashMap<>();
		property.put("type", type);
		property.put("description", description);
		return Map.entry(name, property);
	}

	static Map.Entry<String, Object> uuid(String name, String description) {
		Map<String, Object> property = new LinkedHashMap<>();
		property.put("type", "string");
		property.put("format", "uuid");
		property.put("description", description);
		return Map.entry(name, property);
	}

}
