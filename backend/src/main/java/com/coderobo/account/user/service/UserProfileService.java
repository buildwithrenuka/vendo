package com.coderobo.account.user.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coderobo.security.token.AuthenticatedIdentity;
import com.coderobo.account.user.entity.UserProfile;
import com.coderobo.account.user.repository.UserProfileRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

	private final UserProfileRepository profiles;

	public UserProfileService(UserProfileRepository profiles) {
		this.profiles = profiles;
	}

	@Transactional(readOnly = true)
	public Optional<UserProfile> find(AuthenticatedIdentity identity) {
		return profiles.findByBetterAuthUserId(identity.subject());
	}

	@Transactional(readOnly = true)
	public Optional<UserProfile> findById(UUID id) {
		return profiles.findById(id);
	}

	@Transactional(readOnly = true)
	public List<UserProfile> findAll(Collection<UUID> ids) {
		return profiles.findAllById(ids);
	}

	@Transactional
	public UserProfile ensure(AuthenticatedIdentity identity) {
		return profiles.findByBetterAuthUserId(identity.subject()).orElseGet(() -> create(identity));
	}

	private UserProfile create(AuthenticatedIdentity identity) {
		try {
			return profiles.saveAndFlush(UserProfile.create(identity.subject(), identity.email(), identity.displayName()));
		}
		catch (DataIntegrityViolationException exception) {
			return profiles.findByBetterAuthUserId(identity.subject()).orElseThrow(() -> exception);
		}
	}

}
