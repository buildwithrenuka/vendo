package com.coderobo.account.accessrequest.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.account.accessrequest.dto.AccessRequestDtos.CreateRequest;
import com.coderobo.account.accessrequest.dto.AccessRequestDtos.Response;
import com.coderobo.account.accessrequest.service.AccessRequestService;
import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;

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
public class AccessRequestController {

	private final AccessRequestService requests;

	public AccessRequestController(AccessRequestService requests) {
		this.requests = requests;
	}

	@PostMapping("/projects/{id}/access-requests")
	public ResponseEntity<ApiResponse<Response>> create(@PathVariable UUID id,
			@RequestBody(required = false) @Valid CreateRequest request, HttpServletRequest httpRequest) {
		CreateRequest body = request == null ? new CreateRequest(null) : request;
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(requests.create(id, body), httpRequest));
	}

	@GetMapping("/projects/{id}/access-requests")
	public ApiResponse<List<Response>> list(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<Response> result = requests.list(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@PostMapping("/access-requests/{id}/approve")
	public ApiResponse<Response> approve(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(requests.approve(id), httpRequest);
	}

	@PostMapping("/access-requests/{id}/reject")
	public ApiResponse<Response> reject(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(requests.reject(id), httpRequest);
	}

}
