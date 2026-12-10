package com.coderobo.delivery.feedback.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.ai.job.JobResponse;
import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.ClarificationRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CommentRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CommentResponse;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.CreateRequest;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.Response;
import com.coderobo.delivery.feedback.dto.FeedbackDtos.UpdateRequest;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.delivery.triage.dto.AnalysisResponse;
import com.coderobo.delivery.triage.service.TriageQueryService;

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
public class FeedbackController {

	private final FeedbackService feedback;
	private final TriageQueryService triage;

	public FeedbackController(FeedbackService feedback, TriageQueryService triage) {
		this.feedback = feedback;
		this.triage = triage;
	}

	@PostMapping("/projects/{id}/feedback")
	public ResponseEntity<ApiResponse<Response>> create(@PathVariable UUID id, @Valid @RequestBody CreateRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(feedback.create(id, request), httpRequest));
	}

	@GetMapping("/projects/{id}/feedback")
	public ApiResponse<List<Response>> list(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<Response> result = feedback.list(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/feedback/{id}")
	public ApiResponse<Response> get(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(feedback.get(id), httpRequest);
	}

	@PatchMapping("/feedback/{id}")
	public ApiResponse<Response> update(@PathVariable UUID id, @Valid @RequestBody UpdateRequest request,
			HttpServletRequest httpRequest) {
		return Responses.ok(feedback.update(id, request), httpRequest);
	}

	@PostMapping("/feedback/{id}/comments")
	public ResponseEntity<ApiResponse<CommentResponse>> comment(@PathVariable UUID id, @Valid @RequestBody CommentRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(feedback.comment(id, request), httpRequest));
	}

	@PostMapping("/feedback/{id}/triage")
	public ResponseEntity<ApiResponse<JobResponse>> triage(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(Responses.ok(feedback.triage(id), httpRequest));
	}

	@GetMapping("/feedback/{id}/triage")
	public ApiResponse<JobResponse> triageJob(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(triage.latestJob(id), httpRequest);
	}

	@GetMapping("/feedback/{id}/analysis")
	public ApiResponse<AnalysisResponse> analysis(@PathVariable UUID id, HttpServletRequest httpRequest) {
		return Responses.ok(triage.latestAnalysis(id), httpRequest);
	}

	@PostMapping("/feedback/{id}/clarifications")
	public ResponseEntity<ApiResponse<CommentResponse>> clarify(@PathVariable UUID id,
			@Valid @RequestBody ClarificationRequest request, HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(feedback.clarify(id, request), httpRequest));
	}

}
