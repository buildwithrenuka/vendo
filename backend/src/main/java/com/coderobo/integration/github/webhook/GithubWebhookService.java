package com.coderobo.integration.github.webhook;

import java.util.Locale;

import com.coderobo.common.exception.ApiException;
import com.coderobo.delivery.pullrequest.service.PullRequestService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GithubWebhookService {

	public record Result(boolean duplicate, boolean accepted, int matched) {
	}

	private final ObjectMapper mapper;
	private final WebhookEventService events;
	private final PullRequestService pullRequests;

	public GithubWebhookService(ObjectMapper mapper, WebhookEventService events, PullRequestService pullRequests) {
		this.mapper = mapper;
		this.events = events;
		this.pullRequests = pullRequests;
	}

	@Transactional
	public Result ingest(String deliveryId, String eventType, byte[] body) {
		if (deliveryId == null || deliveryId.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "delivery: is required.");
		}
		String event = eventType == null || eventType.isBlank() ? "unknown" : eventType.trim();
		JsonNode root = read(body);
		JsonNode repository = root.path("repository");
		String owner = repository.path("owner").path("login").asText("");
		String name = repository.path("name").asText("");
		JsonNode pullRequest = root.path("pull_request");
		int number = pullRequest.path("number").asInt(0);
		if ("pull_request".equals(event) && (owner.isBlank() || name.isBlank() || number < 1)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Pull request event is missing repository fields.");
		}
		if (!events.claim("github", deliveryId.trim(), event)) {
			return new Result(true, true, 0);
		}
		if (!"pull_request".equals(event)) {
			return new Result(false, true, 0);
		}
		boolean merged = pullRequest.path("merged").asBoolean(false);
		String rawState = pullRequest.path("state").asText("open");
		String state = merged ? "MERGED" : rawState.toUpperCase(Locale.ROOT);
		pullRequests.syncFromGitHub(owner, name, number, pullRequest.path("title").asText(""),
				pullRequest.path("html_url").asText(null), pullRequest.path("head").path("ref").asText(""),
				pullRequest.path("base").path("ref").asText(""), state);
		return new Result(false, true, 1);
	}

	private JsonNode read(byte[] body) {
		try {
			return mapper.readTree(body);
		}
		catch (Exception exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Webhook body is invalid.");
		}
	}

}
