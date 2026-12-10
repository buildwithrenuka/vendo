package com.coderobo.account.user.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.account.user.entity.UserProfile;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {

	Optional<UserProfile> findByBetterAuthUserId(String betterAuthUserId);

}
