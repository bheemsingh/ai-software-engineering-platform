package com.ai.engineering.platform.api;

import com.ai.engineering.platform.llm.prompt.*;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/prompts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PromptResource {
    private final PromptRepository repository;
    public PromptResource(PromptRepository repository){this.repository=repository;}

    @POST public Response create(@Valid CreatePromptRequest request){
        PromptTemplate prompt=repository.create(request);
        return Response.created(URI.create("/api/v1/prompts/"+prompt.id())).entity(prompt).build();
    }
    @GET public List<PromptTemplate> list(){return repository.list();}
    @GET @Path("/{id}/versions")
    public List<PromptVersion> versions(@PathParam("id") UUID id){return repository.versions(id);}
    @POST @Path("/{id}/versions")
    public PromptVersion createVersion(@PathParam("id") UUID id,@Valid CreatePromptVersionRequest request){
        return repository.createVersion(id,request);
    }
    @POST @Path("/{id}/publish/{version}")
    public PromptVersion publish(@PathParam("id") UUID id,@PathParam("version") int version){
        return repository.publish(id,version);
    }
}
