package com.ai.engineering.platform.tools;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class JdbcToolAuditRepository implements ToolAuditRepository {
    @Inject DataSource dataSource;

    @Override
    public void append(ToolExecutionAudit audit) {
        String sql = "INSERT INTO tool_execution_audits " +
                "(id, agent_instance_id, agent_key, tool_key, success, error_message, started_at, completed_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setObject(1, audit.id());
            statement.setObject(2, audit.agentInstanceId());
            statement.setString(3, audit.agentKey());
            statement.setString(4, audit.toolKey());
            statement.setBoolean(5, audit.success());
            statement.setString(6, audit.error());
            statement.setObject(7, audit.startedAt());
            statement.setObject(8, audit.completedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to persist tool execution audit", e);
        }
    }

    @Override
    public List<ToolExecutionAudit> findByAgentInstance(UUID instanceId) {
        String sql = "SELECT id, agent_instance_id, agent_key, tool_key, success, error_message, started_at, completed_at " +
                "FROM tool_execution_audits WHERE agent_instance_id = ? ORDER BY created_at DESC";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setObject(1, instanceId);
            try (var rs = statement.executeQuery()) {
                var result = new java.util.ArrayList<ToolExecutionAudit>();
                while (rs.next()) {
                    result.add(new ToolExecutionAudit(
                            rs.getObject("id", UUID.class),
                            rs.getObject("agent_instance_id", UUID.class),
                            rs.getString("agent_key"), rs.getString("tool_key"),
                            rs.getBoolean("success"), rs.getString("error_message"),
                            rs.getObject("started_at", java.time.OffsetDateTime.class),
                            rs.getObject("completed_at", java.time.OffsetDateTime.class)));
                }
                return List.copyOf(result);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to retrieve tool execution audit", e);
        }
    }
}
