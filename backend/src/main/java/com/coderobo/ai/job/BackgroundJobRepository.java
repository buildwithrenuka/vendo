package com.coderobo.ai.job;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BackgroundJobRepository extends JpaRepository<BackgroundJob, UUID> {

	Optional<BackgroundJob> findFirstByResourceTypeAndResourceIdOrderByCreatedAtDesc(String resourceType, UUID resourceId);

}
