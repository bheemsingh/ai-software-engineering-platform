package com.ai.engineering.platform.service;

import com.ai.engineering.platform.api.dto.CreateProjectRequest;
import com.ai.engineering.platform.domain.Project;
import com.ai.engineering.platform.exception.ConflictException;
import com.ai.engineering.platform.exception.NotFoundException;
import com.ai.engineering.platform.repository.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ProjectService {

    @Inject
    ProjectRepository repository;

    public Project create(CreateProjectRequest request) {
        try {
            return repository.insert(request.projectKey().toUpperCase(),
                    request.name().trim(), request.description());
        } catch (SQLException exception) {
            if ("23505".equals(exception.getSQLState())) {
                throw new ConflictException("Project key already exists: " + request.projectKey());
            }
            throw new IllegalStateException("Unable to create project", exception);
        }
    }

    public List<Project> findAll() {
        try {
            return repository.findAll();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve projects", exception);
        }
    }

    public Project findById(UUID id) {
        try {
            return repository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Project not found: " + id));
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve project", exception);
        }
    }
}
