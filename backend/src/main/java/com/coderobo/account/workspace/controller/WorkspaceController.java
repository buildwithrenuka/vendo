package com.coderobo.account.workspace.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.account.membership.dto.MemberResponse;
import com.coderobo.account.workspace.dto.CreateWorkspaceRequest;
import com.coderobo.account.workspace.dto.UpdateWorkspaceRequest;
import com.coderobo.account.workspace.dto.WorkspaceResponse;
import com.coderobo.account.workspace.service.WorkspaceService;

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
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

	private final WorkspaceService workspaces;

	public WorkspaceController(WorkspaceService workspaces) {
		this.workspaces = workspaces;
	}

	@GetMapping
	public ApiResponse<List<WorkspaceResponse>> list(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			HttpServletRequest httpRequest) {
		Page<WorkspaceResponse> result = workspaces.list(page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/{id}")
	public ApiResponse<WorkspaceResponse> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(workspaces.get(id), httpRequest);
	}

	@PatchMapping("/{id}")
	public ApiResponse<WorkspaceResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateWorkspaceRequest request,
			HttpServletRequest httpRequest) {
		return Responses.ok(workspaces.update(id, request), httpRequest);
	}

	@GetMapping("/{id}/members")
	public ApiResponse<List<MemberResponse>> members(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<MemberResponse> result = workspaces.members(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@PostMapping
	public ResponseEntity<ApiResponse<WorkspaceResponse>> create(
			@Valid @RequestBody CreateWorkspaceRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(workspaces.create(request), httpRequest));
	}

}
