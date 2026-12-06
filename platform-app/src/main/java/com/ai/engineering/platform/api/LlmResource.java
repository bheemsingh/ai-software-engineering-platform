package com.ai.engineering.platform.api;

import com.ai.engineering.platform.llm.api.*;
import com.ai.engineering.platform.llm.service.LlmService;
import com.ai.engineering.platform.llm.usage.*;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/api/v1/llm")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LlmResource {
    private final LlmService service;
    private final LlmUsageRepository usage;
    public LlmResource(LlmService service,LlmUsageRepository usage){this.service=service;this.usage=usage;}

    @GET @Path("/providers")
    public List<Map<String,String>> providers(){
        return List.of(Map.of("name","openai","configured","OPENAI_API_KEY environment variable"),
                       Map.of("name","claude","configured","ANTHROPIC_API_KEY environment variable"));
    }
    @POST @Path("/chat/completions")
    public LlmResponse complete(@Valid LlmRequest request){return service.complete(request);}
    @GET @Path("/usage")
    public List<LlmUsageRecord> usage(@QueryParam("limit") @DefaultValue("50") int limit){
        if(limit<1||limit>500)throw new BadRequestException("limit must be between 1 and 500");
        return usage.recent(limit);
    }
}
