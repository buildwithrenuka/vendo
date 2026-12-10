package com.coderobo.delivery.deployment.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.deployment.dto.DeploymentResponse;
import com.coderobo.delivery.deployment.service.DeploymentService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1")
public class DeploymentController {

	private final DeploymentService deployments;

	public DeploymentController(DeploymentService deployments) {
		this.deployments = deployments;
	}

	@GetMapping("/projects/{id}/deployments")
	public ApiResponse<List<DeploymentResponse>> list(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<DeploymentResponse> result = deployments.list(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/deployments/{id}")
	public ApiResponse<DeploymentResponse> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(deployments.get(id), httpRequest);
	}

}
