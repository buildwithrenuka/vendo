package com.coderobo.project.repository;

import java.util.UUID;

import com.coderobo.project.entity.Project;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
}
