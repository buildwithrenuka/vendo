package com.coderobo.integration.github.app;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GithubInstallationRepository extends JpaRepository<GithubInstallation, UUID> {

	List<GithubInstallation> findByProjectIdOrderByCreatedAtAsc(UUID projectId);

	Optional<GithubInstallation> findByProjectIdAndInstallationId(UUID projectId, long installationId);

}
