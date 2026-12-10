package com.coderobo.delivery.deployment.repository;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.delivery.deployment.entity.Deployment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeploymentRepository extends JpaRepository<Deployment, UUID> {

	Page<Deployment> findByProjectId(UUID projectId, Pageable pageable);

	Optional<Deployment> findByProviderAndExternalDeploymentId(String provider, String externalDeploymentId);

}
