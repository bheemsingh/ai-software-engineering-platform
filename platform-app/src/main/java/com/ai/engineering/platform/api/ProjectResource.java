package com.ai.engineering.platform.api;

import com.ai.engineering.platform.api.dto.CreateProjectRequest;
import com.ai.engineering.platform.domain.Project;
import com.ai.engineering.platform.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/projects")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProjectResource {

    private final ProjectService projectService;

    public ProjectResource(ProjectService projectService) {
        this.projectService = projectService;
    }

    @POST
    public Response create(@Valid CreateProjectRequest request) {
        Project project = projectService.create(request);
        return Response.created(URI.create("/api/v1/projects/" + project.id()))
                .entity(project)
                .build();
    }

    @GET
    public List<Project> list() {
        return projectService.findAll();
    }

    @GET
    @Path("/{id}")
    public Project getById(@PathParam("id") UUID id) {
        return projectService.findById(id);
    }
}
