package com.coderobo.account.project.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.account.membership.dto.MemberResponse;
import com.coderobo.account.project.dto.ProjectDtos.CreateRequest;
import com.coderobo.account.project.dto.ProjectDtos.Response;
import com.coderobo.account.project.dto.ProjectDtos.UpdateRequest;
import com.coderobo.account.project.service.ProjectService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
public class ProjectController {

	private final ProjectService projects;

	public ProjectController(ProjectService projects) {
		this.projects = projects;
	}

	@PostMapping("/workspaces/{workspaceId}/projects")
	public ResponseEntity<ApiResponse<Response>> create(@PathVariable UUID workspaceId, @Valid @RequestBody CreateRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(projects.create(workspaceId, request), httpRequest));
	}

	@GetMapping("/projects")
	public ApiResponse<List<Response>> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
			HttpServletRequest httpRequest) {
		Page<Response> result = projects.list(page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/projects/{id}")
	public ApiResponse<Response> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(projects.get(id), httpRequest);
	}

	@PatchMapping("/projects/{id}")
	public ApiResponse<Response> update(@PathVariable UUID id, @Valid @RequestBody UpdateRequest request,
			HttpServletRequest httpRequest) {
		return Responses.ok(projects.update(id, request), httpRequest);
	}

	@GetMapping("/projects/{id}/members")
	public ApiResponse<List<MemberResponse>> members(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<MemberResponse> result = projects.members(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

}
