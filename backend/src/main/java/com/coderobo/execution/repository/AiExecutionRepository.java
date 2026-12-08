package com.coderobo.execution.repository;

import java.util.List;
import java.util.UUID;

import com.coderobo.execution.entity.AiExecution;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AiExecutionRepository extends JpaRepository<AiExecution, UUID> {

	List<AiExecution> findByRepositoryIdOrderByCreatedAtDesc(UUID repositoryId);

}

