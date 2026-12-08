package com.coderobo.repository.persistence;

import java.util.Optional;
import java.util.UUID;

import com.coderobo.repository.entity.RepositoryConnection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryConnectionRepository extends JpaRepository<RepositoryConnection, UUID> {

	Page<RepositoryConnection> findByProjectId(UUID projectId, Pageable pageable);

	Optional<RepositoryConnection> findByProjectIdAndProviderAndOwnerAndRepositoryName(UUID projectId, String provider,
			String owner, String repositoryName);

	java.util.List<RepositoryConnection> findByOwnerAndRepositoryNameAndConnectionStatus(String owner, String repositoryName,
			com.coderobo.repository.entity.ConnectionStatus connectionStatus);

}
