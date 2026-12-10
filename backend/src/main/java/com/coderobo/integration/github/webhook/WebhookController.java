package com.coderobo.integration.github.webhook;

import java.util.UUID;

import com.coderobo.common.exception.ApiException;
import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.security.HmacSignatures;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.deployment.service.DeploymentService;
import com.coderobo.delivery.deployment.service.DeploymentService.IngestCommand;
import com.coderobo.delivery.deployment.service.DeploymentService.IngestResult;
import com.coderobo.security.config.WebhookProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

	private final WebhookProperties properties;
	private final GithubWebhookService github;
	private final DeploymentService deployments;
	private final ObjectMapper mapper;

	public WebhookController(WebhookProperties properties, GithubWebhookService github, DeploymentService deployments,
			ObjectMapper mapper) {
		this.properties = properties;
		this.github = github;
		this.deployments = deployments;
		this.mapper = mapper;
	}

	@PostMapping("/github")
	public ApiResponse<GithubWebhookService.Result> github(@RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
			@RequestHeader(value = "X-GitHub-Delivery", required = false) String deliveryId,
			@RequestHeader(value = "X-GitHub-Event", required = false) String event, @RequestBody byte[] body,
			HttpServletRequest httpRequest) {
		HmacSignatures.requireSha256(properties.githubSecret(), body, signature);
		return Responses.ok(github.ingest(deliveryId, event, body), httpRequest);
	}

	@PostMapping("/deployments")
	public ApiResponse<IngestResult> deployments(
			@RequestHeader(value = "X-Deployment-Signature-256", required = false) String signature,
			@RequestHeader(value = "X-Coderobo-Delivery", required = false) String deliveryId, @RequestBody byte[] body,
			HttpServletRequest httpRequest) {
		HmacSignatures.requireSha256(properties.deploymentSecret(), body, signature);
		return Responses.ok(deployments.ingest(command(deliveryId, body)), httpRequest);
	}

	private IngestCommand command(String deliveryId, byte[] body) {
		JsonNode root;
		try {
			root = mapper.readTree(body);
		}
		catch (Exception exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Webhook body is invalid.");
		}
		return new IngestCommand(deliveryId, uuid(root, "projectId"), uuid(root, "repositoryId"), text(root, "commitSha"),
				text(root, "environment"), text(root, "status"), text(root, "provider"), text(root, "id"), uuid(root, "feedbackId"));
	}

	private static String text(JsonNode root, String field) {
		JsonNode node = root.get(field);
		if (node == null || node.isNull()) {
			return null;
		}
		return node.asText();
	}

	private static UUID uuid(JsonNode root, String field) {
		String value = text(root, field);
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return UUID.fromString(value);
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field + ": must be a UUID.");
		}
	}

}
