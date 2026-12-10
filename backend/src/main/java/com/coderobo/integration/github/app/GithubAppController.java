package com.coderobo.integration.github.app;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.integration.github.app.GithubAppDtos.AvailableRepository;
import com.coderobo.integration.github.app.GithubAppDtos.CompleteRequest;
import com.coderobo.integration.github.app.GithubAppDtos.InstallUrl;
import com.coderobo.integration.github.app.GithubAppDtos.InstallationResponse;
import com.coderobo.integration.github.app.GithubAppDtos.RepositoryStatus;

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
public class GithubAppController {

	private final GithubInstallationService service;

	public GithubAppController(GithubInstallationService service) {
		this.service = service;
	}

	@GetMapping("/projects/{id}/github/install-url")
	public ApiResponse<InstallUrl> installUrl(@PathVariable UUID id, HttpServletRequest request) {
		return Responses.ok(service.installUrl(id), request);
	}

	@PostMapping("/github/installations/complete")
	public ApiResponse<InstallationResponse> complete(@Valid @RequestBody CompleteRequest body, HttpServletRequest request) {
		return Responses.ok(service.complete(body), request);
	}

	@GetMapping("/projects/{id}/github/installations")
	public ApiResponse<List<InstallationResponse>> installations(@PathVariable UUID id, HttpServletRequest request) {
		return Responses.ok(service.list(id), request);
	}

	@GetMapping("/projects/{id}/github/repositories")
	public ApiResponse<List<AvailableRepository>> repositories(@PathVariable UUID id, HttpServletRequest request) {
		return Responses.ok(service.availableRepositories(id), request);
	}

	@GetMapping("/repositories/{id}/github-status")
	public ApiResponse<RepositoryStatus> status(@PathVariable UUID id, HttpServletRequest request) {
		return Responses.ok(service.status(id), request);
	}

}
