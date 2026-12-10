package com.coderobo.account.invitation.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.security.TokenHashes;
import com.coderobo.account.invitation.dto.InvitationDtos.Accepted;
import com.coderobo.account.invitation.dto.InvitationDtos.CreateRequest;
import com.coderobo.account.invitation.dto.InvitationDtos.Created;
import com.coderobo.account.invitation.dto.InvitationDtos.Preview;
import com.coderobo.account.invitation.entity.Invitation;
import com.coderobo.account.invitation.entity.InvitationStatus;
import com.coderobo.account.invitation.repository.InvitationRepository;
import com.coderobo.mail.MailService;
import com.coderobo.account.membership.entity.ProjectMember;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.account.user.entity.UserProfile;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvitationService {

	private static final int LIFETIME_DAYS = 7;

	private final InvitationRepository invitations;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final AuditService audit;
	private final MailService mail;

	public InvitationService(InvitationRepository invitations, ProjectService projects, MembershipService memberships,
			AuditService audit, MailService mail) {
		this.invitations = invitations;
		this.projects = projects;
		this.memberships = memberships;
		this.audit = audit;
		this.mail = mail;
	}

	@Transactional
	public Created create(java.util.UUID projectId, CreateRequest request) {
		Project project = projects.requireExisting(projectId);
		ProjectMember admin = memberships.requireProjectAdmin(projectId);
		String token = TokenHashes.newToken();
		Instant expiresAt = Instant.now().plus(LIFETIME_DAYS, ChronoUnit.DAYS);
		Invitation invitation = invitations.save(Invitation.create(projectId, request.email().trim().toLowerCase(Locale.ROOT),
				request.role(), TokenHashes.sha256(token), admin.getUserId(), expiresAt));
		audit.record(admin.getUserId(), project.getWorkspaceId(), projectId, "INVITATION_CREATED", "INVITATION", invitation.getId(),
				"SUCCESS", null);
		String link = mail.appUrl("/accept-invitation?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8));
		mail.send(invitation.getEmail(), "You're invited to " + project.getName() + " on CodeRobo",
				"You have been invited to join the project \"" + project.getName() + "\" as "
						+ invitation.getRole().name() + ".\n\nSign in with this email address and accept the invitation:\n"
						+ link + "\n\nThe link expires in " + LIFETIME_DAYS + " days.");
		return new Created(invitation.getId(), projectId, invitation.getEmail(), invitation.getRole().name(),
				invitation.getStatus().name(), invitation.getExpiresAt(), token);
	}

	@Transactional
	public Preview get(String token) {
		Invitation invitation = require(token);
		requireEmail(invitation);
		return Preview.from(invitation);
	}

	@Transactional
	public Accepted accept(String token) {
		Invitation invitation = require(token);
		UserProfile profile = requireEmail(invitation);
		if (invitation.getStatus() != InvitationStatus.PENDING) {
			throw new ApiException(HttpStatus.CONFLICT, "INVITATION_NOT_PENDING", "This invitation is no longer pending.");
		}
		var member = memberships.grantProjectRole(invitation.getProjectId(), profile.getId(), invitation.getRole());
		invitation.accept();
		Project project = projects.requireExisting(invitation.getProjectId());
		audit.record(profile.getId(), project.getWorkspaceId(), project.getId(), "INVITATION_ACCEPTED", "INVITATION",
				invitation.getId(), "SUCCESS", null);
		return new Accepted(invitation.getId(), invitation.getProjectId(), member.getUserId(), member.getRole().name(),
				invitation.getStatus().name());
	}

	private Invitation require(String token) {
		Invitation invitation = invitations.findByTokenHash(TokenHashes.sha256(token))
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "INVITATION_NOT_FOUND", "Invitation not found."));
		if (invitation.getStatus() == InvitationStatus.PENDING && invitation.getExpiresAt().isBefore(Instant.now())) {
			invitation.expire();
		}
		if (invitation.getStatus() == InvitationStatus.EXPIRED) {
			throw new ApiException(HttpStatus.GONE, "INVITATION_EXPIRED", "This invitation has expired.");
		}
		return invitation;
	}

	private UserProfile requireEmail(Invitation invitation) {
		UserProfile profile = memberships.ensureCurrentProfile();
		if (!invitation.getEmail().equals(profile.getEmail().toLowerCase(Locale.ROOT))) {
			throw new ApiException(HttpStatus.FORBIDDEN, "INVITATION_EMAIL_MISMATCH",
					"This invitation was sent to a different email address.");
		}
		return profile;
	}

}
