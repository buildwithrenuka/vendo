package com.coderobo.ai.model;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class HttpOpenAiClient implements OpenAiClient {

	private final OpenAiProperties properties;
	private final ObjectMapper mapper;
	private final HttpClient http;

	public HttpOpenAiClient(OpenAiProperties properties, ObjectMapper mapper) {
		this.properties = properties;
		this.mapper = mapper;
		this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
	}

	@Override
	public String completeJson(String systemPrompt, String userPrompt) {
		if (!properties.hasApiKey()) {
			throw new IllegalStateException("OpenAI API key is missing.");
		}
		try {
			String body = mapper.writeValueAsString(Map.of(
					"model", properties.getModel(),
					"temperature", 0.2,
					"response_format", Map.of("type", "json_object"),
					"messages", List.of(
							Map.of("role", "system", "content", systemPrompt),
							Map.of("role", "user", "content", userPrompt))));
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create("https://api.openai.com/v1/chat/completions"))
					.header("Authorization", "Bearer " + properties.getApiKey())
					.header("Content-Type", "application/json")
					.timeout(Duration.ofSeconds(45))
					.POST(HttpRequest.BodyPublishers.ofString(body))
					.build();
			HttpResponse<String> response = send(request);
			if (response.statusCode() == 429 || response.statusCode() >= 500) {
				response = send(request);
			}
			if (response.statusCode() / 100 != 2) {
				throw new IllegalStateException("OpenAI request failed with status " + response.statusCode() + ".");
			}
			JsonNode root = mapper.readTree(response.body());
			String content = root.path("choices").path(0).path("message").path("content").asText("");
			if (content.isBlank()) {
				throw new IllegalStateException("OpenAI returned an empty response.");
			}
			return content;
		}
		catch (IllegalStateException exception) {
			throw exception;
		}
		catch (Exception exception) {
			throw new IllegalStateException("OpenAI request failed.");
		}
	}

	private HttpResponse<String> send(HttpRequest request) throws Exception {
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}

}
