package com.coderobo.account.project.repository;

import java.util.UUID;

import com.coderobo.account.project.entity.Project;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
}
