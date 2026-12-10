package com.coderobo.account.user.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "better_auth_user_id", nullable = false, unique = true, length = 255)
	private String betterAuthUserId;

	@Column(name = "display_name", nullable = false, length = 255)
	private String displayName;

	@Column(nullable = false, length = 320)
	private String email;

	@Column(name = "avatar_url", length = 2048)
	private String avatarUrl;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected UserProfile() {
	}

	public static UserProfile create(String betterAuthUserId, String email, String displayName) {
		UserProfile profile = new UserProfile();
		profile.betterAuthUserId = betterAuthUserId;
		profile.email = email;
		profile.displayName = displayName;
		return profile;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getBetterAuthUserId() {
		return betterAuthUserId;
	}

	public String getDisplayName() {
		return displayName;
	}

	public String getEmail() {
		return email;
	}

}
