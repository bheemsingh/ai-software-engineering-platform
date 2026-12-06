package com.ai.engineering.platform.api;

import com.ai.engineering.platform.knowledge.*;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;

@Path("/api/v1/knowledge")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class KnowledgeResource {
    private final KnowledgeService service;
    private final KnowledgeUploadService uploadService;
    private final KnowledgeAnswerService answerService;
    public KnowledgeResource(KnowledgeService service, KnowledgeUploadService uploadService,
                             KnowledgeAnswerService answerService) {
        this.service = service;
        this.uploadService = uploadService;
        this.answerService = answerService;
    }

    @POST
    @Path("/ask")
    public KnowledgeAskResponse ask(@Valid KnowledgeAskRequest request) {
        return answerService.ask(request);
    }

    @POST
    @Path("/documents/upload")
    public Response upload(@Valid UploadKnowledgeRequest request) {
        KnowledgeDocumentResponse result = uploadService.upload(request);
        return Response.created(URI.create("/api/v1/knowledge/documents/" + result.id()))
                .entity(result).build();
    }

    @POST
    @Path("/documents")
    public Response ingest(@Valid IngestKnowledgeRequest request) {
        KnowledgeDocumentResponse result = service.ingest(request);
        return Response.created(URI.create("/api/v1/knowledge/documents/" + result.id()))
                .entity(result).build();
    }

    @POST
    @Path("/search")
    public KnowledgeSearchResponse search(@Valid KnowledgeSearchRequest request) {
        return service.search(request.projectId(), request.query(), request.topK());
    }
}
