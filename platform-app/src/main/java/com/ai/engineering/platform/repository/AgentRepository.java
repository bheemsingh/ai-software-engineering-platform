package com.ai.engineering.platform.repository;

import com.ai.engineering.platform.domain.AgentDefinition;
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
public class AgentRepository {

    @Inject
    DataSource dataSource;

    public AgentDefinition insert(String agentKey, String name, String category,
                                  String description, String version,
                                  String configurationJson) throws SQLException {
        UUID id = UUID.randomUUID();
        String sql = """
                INSERT INTO agents
                    (id, agent_key, name, category, description, version, enabled, configuration_json)
                VALUES (?, ?, ?, ?, ?, ?, TRUE, ?)
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            statement.setString(2, agentKey);
            statement.setString(3, name);
            statement.setString(4, category);
            statement.setString(5, description);
            statement.setString(6, version);
            statement.setString(7, configurationJson);
            statement.executeUpdate();
        }
        return findById(id).orElseThrow();
    }

    public List<AgentDefinition> findAll() throws SQLException {
        String sql = """
                SELECT id, agent_key, name, category, description, version,
                       enabled, configuration_json, created_at, updated_at
                FROM agents ORDER BY created_at DESC
                """;
        List<AgentDefinition> agents = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                agents.add(map(rs));
            }
        }
        return agents;
    }

    public Optional<AgentDefinition> findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, agent_key, name, category, description, version,
                       enabled, configuration_json, created_at, updated_at
                FROM agents WHERE id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    private AgentDefinition map(ResultSet rs) throws SQLException {
        return new AgentDefinition(
                rs.getObject("id", UUID.class),
                rs.getString("agent_key"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getString("version"),
                rs.getBoolean("enabled"),
                rs.getString("configuration_json"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class));
    }
}
