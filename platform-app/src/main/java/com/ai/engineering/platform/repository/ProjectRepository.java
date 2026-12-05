package com.ai.engineering.platform.repository;

import com.ai.engineering.platform.domain.Project;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import javax.sql.DataSource;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ProjectRepository {

    @Inject
    DataSource dataSource;

    public Project insert(String projectKey, String name, String description) throws SQLException {
        UUID id = UUID.randomUUID();
        String sql = """
                INSERT INTO projects (id, project_key, name, description)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            statement.setString(2, projectKey);
            statement.setString(3, name);
            statement.setString(4, description);
            statement.executeUpdate();
        }
        return findById(id).orElseThrow();
    }

    public List<Project> findAll() throws SQLException {
        String sql = """
                SELECT id, project_key, name, description, created_at, updated_at
                FROM projects ORDER BY created_at DESC
                """;
        List<Project> projects = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                projects.add(map(rs));
            }
        }
        return projects;
    }

    public Optional<Project> findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, project_key, name, description, created_at, updated_at
                FROM projects WHERE id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    private Project map(ResultSet rs) throws SQLException {
        return new Project(
                rs.getObject("id", UUID.class),
                rs.getString("project_key"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class));
    }
}
