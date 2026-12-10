package com.coderobo.delivery.planning.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.planning.dto.PlanDtos.CreateRequest;
import com.coderobo.delivery.planning.dto.PlanDtos.Response;
import com.coderobo.delivery.planning.service.PlanningService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class PlanningController {

	private final PlanningService plans;

	public PlanningController(PlanningService plans) {
		this.plans = plans;
	}

	@PostMapping("/feedback/{id}/plans")
	public ResponseEntity<ApiResponse<Response>> create(@PathVariable UUID id, @Valid @RequestBody CreateRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(plans.create(id, request), httpRequest));
	}

	@GetMapping("/plans/{id}")
	public ApiResponse<Response> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(plans.get(id), httpRequest);
	}

	@PostMapping("/plans/{id}/approve")
	public ApiResponse<Response> approve(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(plans.approve(id), httpRequest);
	}

	@PostMapping("/plans/{id}/reject")
	public ApiResponse<Response> reject(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(plans.reject(id), httpRequest);
	}

	@GetMapping("/plans/{id}/versions")
	public ApiResponse<List<Response>> versions(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(plans.versions(id), httpRequest);
	}

}
