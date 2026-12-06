package com.ai.engineering.platform.api;

import com.ai.engineering.platform.tools.*;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/tools")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ToolResource {
    private final ToolService service;
    public ToolResource(ToolService service) { this.service = service; }

    @GET
    public List<ToolDefinition> list() { return service.list(); }

    @POST
    @Path("/agents/{instanceId}/execute")
    public ToolResult execute(@PathParam("instanceId") UUID instanceId,
                              @Valid ExecuteToolRequest request) {
        return service.execute(instanceId, request);
    }

    @GET
    @Path("/agents/{instanceId}/audit")
    public List<ToolExecutionAudit> audit(@PathParam("instanceId") UUID instanceId) {
        return service.audit(instanceId);
    }
}
