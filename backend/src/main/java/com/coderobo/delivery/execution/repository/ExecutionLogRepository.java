package com.coderobo.delivery.execution.repository;

import java.util.UUID;

import com.coderobo.delivery.execution.entity.ExecutionLog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, UUID> {

	Page<ExecutionLog> findByExecutionId(UUID executionId, Pageable pageable);

}
