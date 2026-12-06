package com.ai.engineering.platform.api;

import com.ai.engineering.platform.agent.AgentInstanceService;
import com.ai.engineering.platform.agent.AgentRuntimeService;
import com.ai.engineering.platform.agent.ExecuteAgentTaskRequest;
import com.ai.engineering.platform.agent.core.AgentInstance;
import com.ai.engineering.platform.agent.runtime.AgentExecutionRecord;
import com.ai.engineering.platform.agent.runtime.AgentTaskResult;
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
public class AgentInstanceResource {
    private final AgentInstanceService instances;
    private final AgentRuntimeService runtime;

    public AgentInstanceResource(AgentInstanceService instances, AgentRuntimeService runtime) {
        this.instances = instances;
        this.runtime = runtime;
    }

    @POST
    @Path("/{agentId}/instances")
    public Response create(@PathParam("agentId") UUID agentId) {
        AgentInstance instance = instances.create(agentId);
        return Response.created(URI.create("/api/v1/agents/instances/" + instance.instanceId()))
                .entity(instance).build();
    }

    @GET
    @Path("/instances/{instanceId}")
    public AgentInstance get(@PathParam("instanceId") UUID instanceId) {
        return instances.find(instanceId);
    }

    @POST
    @Path("/instances/{instanceId}/initialize")
    public AgentInstance initialize(@PathParam("instanceId") UUID instanceId) {
        return runtime.initialize(instanceId);
    }

    @POST
    @Path("/instances/{instanceId}/stop")
    public AgentInstance stop(@PathParam("instanceId") UUID instanceId) {
        return runtime.stop(instanceId);
    }

    @POST
    @Path("/instances/{instanceId}/tasks")
    public AgentTaskResult execute(@PathParam("instanceId") UUID instanceId,
                                   @Valid ExecuteAgentTaskRequest request) {
        return runtime.execute(instanceId, request);
    }

    @GET
    @Path("/instances/{instanceId}/executions")
    public List<AgentExecutionRecord> history(@PathParam("instanceId") UUID instanceId) {
        return runtime.history(instanceId);
    }
}
