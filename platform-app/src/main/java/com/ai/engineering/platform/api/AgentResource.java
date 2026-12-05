package com.ai.engineering.platform.api;

import com.ai.engineering.platform.api.dto.RegisterAgentRequest;
import com.ai.engineering.platform.domain.AgentDefinition;
import com.ai.engineering.platform.service.AgentService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/agents")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AgentResource {

    private final AgentService agentService;

    public AgentResource(AgentService agentService) {
        this.agentService = agentService;
    }

    @POST
    public Response register(@Valid RegisterAgentRequest request) {
        AgentDefinition agent = agentService.register(request);
        return Response.created(URI.create("/api/v1/agents/" + agent.id()))
                .entity(agent)
                .build();
    }

    @GET
    public List<AgentDefinition> list() {
        return agentService.findAll();
    }

    @GET
    @Path("/{id}")
    public AgentDefinition getById(@PathParam("id") UUID id) {
        return agentService.findById(id);
    }
}
