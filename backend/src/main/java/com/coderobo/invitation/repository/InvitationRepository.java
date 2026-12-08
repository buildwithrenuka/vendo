package com.coderobo.invitation.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.invitation.entity.Invitation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

	Optional<Invitation> findByTokenHash(String tokenHash);

}
