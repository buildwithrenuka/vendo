package com.coderobo.integration.repository.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.integration.repository.dto.RepositoryDtos.ConnectRequest;
import com.coderobo.integration.repository.dto.RepositoryDtos.Response;
import com.coderobo.integration.repository.service.RepositoryConnectionService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
public class RepositoryConnectionController {

	private final RepositoryConnectionService repositories;

	public RepositoryConnectionController(RepositoryConnectionService repositories) {
		this.repositories = repositories;
	}

	@PostMapping("/projects/{id}/repositories")
	public ResponseEntity<ApiResponse<Response>> connect(@PathVariable UUID id, @Valid @RequestBody ConnectRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(repositories.connect(id, request), httpRequest));
	}

	@GetMapping("/projects/{id}/repositories")
	public ApiResponse<List<Response>> list(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<Response> result = repositories.list(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/repositories/{id}")
	public ApiResponse<Response> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(repositories.get(id), httpRequest);
	}

	@DeleteMapping("/repositories/{id}")
	public ApiResponse<Response> disconnect(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(repositories.disconnect(id), httpRequest);
	}

}
