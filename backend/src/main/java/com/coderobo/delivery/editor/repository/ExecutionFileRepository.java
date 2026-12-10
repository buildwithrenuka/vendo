package com.coderobo.delivery.editor.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coderobo.delivery.editor.entity.ExecutionFile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionFileRepository extends JpaRepository<ExecutionFile, UUID> {

	Page<ExecutionFile> findByExecutionId(UUID executionId, Pageable pageable);

	Optional<ExecutionFile> findByExecutionIdAndPath(UUID executionId, String path);

	List<ExecutionFile> findByExecutionIdOrderByPathAsc(UUID executionId);

}
