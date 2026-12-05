package com.ai.engineering.platform.service;

import com.ai.engineering.platform.api.dto.RegisterAgentRequest;
import com.ai.engineering.platform.domain.AgentDefinition;
import com.ai.engineering.platform.exception.ConflictException;
import com.ai.engineering.platform.exception.NotFoundException;
import com.ai.engineering.platform.repository.AgentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class AgentService {

    @Inject
    AgentRepository repository;

    @Inject
    ObjectMapper objectMapper;

    public AgentDefinition register(RegisterAgentRequest request) {
        try {
            String configuration = objectMapper.writeValueAsString(
                    request.configuration() == null ? Map.of() : request.configuration());
            return repository.insert(
                    request.agentKey(), request.name().trim(), request.category(),
                    request.description(), request.version(), configuration);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Agent configuration is not valid JSON", exception);
        } catch (SQLException exception) {
            if ("23505".equals(exception.getSQLState())) {
                throw new ConflictException("Agent key already exists: " + request.agentKey());
            }
            throw new IllegalStateException("Unable to register agent", exception);
        }
    }

    public List<AgentDefinition> findAll() {
        try {
            return repository.findAll();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve agents", exception);
        }
    }

    public AgentDefinition findById(UUID id) {
        try {
            return repository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Agent not found: " + id));
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve agent", exception);
        }
    }
}
