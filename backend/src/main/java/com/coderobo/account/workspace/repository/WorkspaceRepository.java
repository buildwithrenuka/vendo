package com.coderobo.account.workspace.repository;

import java.util.UUID;

import com.coderobo.account.workspace.entity.Workspace;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {

	boolean existsBySlug(String slug);

	boolean existsBySlugAndIdNot(String slug, UUID id);

}
