package com.coderobo.delivery.execution.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.execution.dto.ExecutionDtos.LogResponse;
import com.coderobo.delivery.execution.dto.ExecutionDtos.Response;
import com.coderobo.delivery.execution.dto.ExecutionDtos.StartRequest;
import com.coderobo.delivery.execution.service.ExecutionService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class ExecutionController {

	private final ExecutionService executions;

	public ExecutionController(ExecutionService executions) {
		this.executions = executions;
	}

	@PostMapping("/plans/{id}/executions")
	public ResponseEntity<ApiResponse<Response>> start(@PathVariable UUID id, @Valid @RequestBody StartRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(Responses.ok(executions.start(id, request), httpRequest));
	}

	@GetMapping("/executions/{id}")
	public ApiResponse<Response> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(executions.get(id), httpRequest);
	}

	@GetMapping("/executions/{id}/logs")
	public ApiResponse<List<LogResponse>> logs(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<LogResponse> result = executions.logs(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@PostMapping("/executions/{id}/cancel")
	public ApiResponse<Response> cancel(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(executions.cancel(id), httpRequest);
	}

	@PostMapping("/executions/{id}/retry")
	public ApiResponse<Response> retry(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(executions.retry(id), httpRequest);
	}

}
