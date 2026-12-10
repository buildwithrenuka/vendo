package com.coderobo.delivery.pullrequest.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.ai.job.JobResponse;
import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.pullrequest.dto.PullRequestDtos.FindingResponse;
import com.coderobo.delivery.pullrequest.dto.PullRequestDtos.Response;
import com.coderobo.delivery.pullrequest.service.PullRequestService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1")
public class PullRequestController {

	private final PullRequestService pullRequests;

	public PullRequestController(PullRequestService pullRequests) {
		this.pullRequests = pullRequests;
	}

	@GetMapping("/projects/{id}/pull-requests")
	public ApiResponse<List<Response>> list(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<Response> result = pullRequests.list(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/pull-requests/{id}")
	public ApiResponse<Response> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(pullRequests.get(id), httpRequest);
	}

	@PostMapping("/pull-requests/{id}/review")
	public ResponseEntity<ApiResponse<JobResponse>> review(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(Responses.ok(pullRequests.requestReview(id), httpRequest));
	}

	@GetMapping("/pull-requests/{id}/reviews")
	public ApiResponse<List<FindingResponse>> reviews(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<FindingResponse> result = pullRequests.reviews(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

}
