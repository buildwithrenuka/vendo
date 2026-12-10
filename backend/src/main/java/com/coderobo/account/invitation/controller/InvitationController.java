package com.coderobo.account.invitation.controller;

import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.account.invitation.dto.InvitationDtos.Accepted;
import com.coderobo.account.invitation.dto.InvitationDtos.CreateRequest;
import com.coderobo.account.invitation.dto.InvitationDtos.Created;
import com.coderobo.account.invitation.dto.InvitationDtos.Preview;
import com.coderobo.account.invitation.service.InvitationService;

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
public class InvitationController {

	private final InvitationService invitations;

	public InvitationController(InvitationService invitations) {
		this.invitations = invitations;
	}

	@PostMapping("/projects/{id}/invitations")
	public ResponseEntity<ApiResponse<Created>> create(@PathVariable UUID id, @Valid @RequestBody CreateRequest request,
			HttpServletRequest httpRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Responses.ok(invitations.create(id, request), httpRequest));
	}

	@GetMapping("/invitations/{token}")
	public ApiResponse<Preview> get(@PathVariable String token, HttpServletRequest httpRequest) {
		return Responses.ok(invitations.get(token), httpRequest);
	}

	@PostMapping("/invitations/{token}/accept")
	public ApiResponse<Accepted> accept(@PathVariable String token, HttpServletRequest httpRequest) {
		return Responses.ok(invitations.accept(token), httpRequest);
	}

}
