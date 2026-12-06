package com.ai.engineering.platform.llm.service;

import com.ai.engineering.platform.llm.api.*;
import com.ai.engineering.platform.llm.prompt.*;
import com.ai.engineering.platform.llm.usage.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.ws.rs.BadRequestException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@ApplicationScoped
public class LlmService {
    private final Map<String,LlmProvider> providers;
    private final PromptRepository prompts;
    private final LlmUsageRepository usage;
    private final String defaultProvider, defaultModel, claudeDefaultModel, fallbackProvider, fallbackModel;
    private final int retries, defaultMaxTokens;
    private final double inputCostPerMillion, outputCostPerMillion;

    public LlmService(Instance<LlmProvider> providerList, PromptRepository prompts, LlmUsageRepository usage,
            @ConfigProperty(name="llm.default.provider",defaultValue="openai") String defaultProvider,
            @ConfigProperty(name="llm.default.model",defaultValue="gpt-4o-mini") String defaultModel,
            @ConfigProperty(name="llm.claude.default-model",defaultValue="claude-3-5-haiku-latest") String claudeDefaultModel,
            @ConfigProperty(name="llm.fallback.provider",defaultValue="claude") String fallbackProvider,
            @ConfigProperty(name="llm.fallback.model",defaultValue="claude-3-5-haiku-latest") String fallbackModel,
            @ConfigProperty(name="llm.retry.max-attempts",defaultValue="2") int retries,
            @ConfigProperty(name="llm.default.max-output-tokens",defaultValue="1500") int defaultMaxTokens,
            @ConfigProperty(name="llm.cost.input-usd-per-million",defaultValue="0.15") double inputCost,
            @ConfigProperty(name="llm.cost.output-usd-per-million",defaultValue="0.60") double outputCost) {
        this.providers=new HashMap<>(); providerList.forEach(p->this.providers.put(p.name(),p));
        this.prompts=prompts;this.usage=usage;this.defaultProvider=defaultProvider;this.defaultModel=defaultModel;
        this.claudeDefaultModel=claudeDefaultModel;this.fallbackProvider=fallbackProvider;this.fallbackModel=fallbackModel;
        this.retries=Math.max(1,Math.min(retries,5));this.defaultMaxTokens=defaultMaxTokens;
        this.inputCostPerMillion=inputCost;this.outputCostPerMillion=outputCost;
    }

    public LlmResponse complete(LlmRequest request) {
        String providerName=blank(request.provider(),defaultProvider).toLowerCase(Locale.ROOT);
        String model=blank(request.model(), "claude".equals(providerName) ? claudeDefaultModel : defaultModel);
        String system= request.systemPrompt()==null?"":request.systemPrompt();
        String prompt=request.prompt();
        if(request.promptKey()!=null&&!request.promptKey().isBlank()){
            PromptVersion version;
            if(request.promptVersion()!=null&&!request.promptVersion().isBlank()) {
                try { version=prompts.findVersion(request.promptKey(),Integer.parseInt(request.promptVersion())); }
                catch(NumberFormatException e) { throw new BadRequestException("promptVersion must be an integer"); }
            } else {
                version=prompts.findPublished(request.promptKey());
            }
            system=prompts.render(version.systemPrompt(),request.variables());
            prompt=prompts.render(version.userTemplate(),request.variables());
        } else if(request.variables()!=null&&!request.variables().isEmpty()) {
            prompt=prompts.render(prompt,request.variables());
            system=prompts.render(system,request.variables());
        }
        if(prompt==null||prompt.isBlank()) throw new BadRequestException("prompt is required unless a prompt template provides user content");
        ProviderRequest providerRequest=new ProviderRequest(model,system,prompt,
                request.temperature()==null?0.2:request.temperature(),
                request.maxOutputTokens()==null?defaultMaxTokens:request.maxOutputTokens());
        LlmResponse response;
        try {
            response=invoke(providerName,providerRequest);
        } catch (LlmException first) {
            if(!first.retryable() || fallbackProvider.isBlank() || fallbackProvider.equalsIgnoreCase(providerName)) {
                persistFailure(providerName,model,request.promptKey());
                throw first;
            }
            persistFailure(providerName,model,request.promptKey());
            try {
                response=invoke(fallbackProvider,new ProviderRequest(fallbackModel,system,prompt,
                        providerRequest.temperature(),providerRequest.maxOutputTokens()));
            } catch (LlmException fallbackFailure) {
                persistFailure(fallbackProvider,fallbackModel,request.promptKey());
                throw fallbackFailure;
            }
        }
        double cost=(response.inputTokens()*inputCostPerMillion+
                response.outputTokens()*outputCostPerMillion)/1_000_000d;
        usage.save(new LlmUsageRecord(UUID.randomUUID(),response.provider(),response.model(),
                response.inputTokens(),response.outputTokens(),cost,response.latencyMs(),"SUCCESS",request.promptKey()));
        return response;
    }
    private LlmResponse invoke(String providerName,ProviderRequest request){
        LlmProvider provider=providers.get(providerName.toLowerCase(Locale.ROOT));
        if(provider==null)throw new LlmException("Unknown or unavailable LLM provider: "+providerName,false,400);
        LlmException last=null;
        for(int attempt=1;attempt<=retries;attempt++){
            try{return provider.complete(request);}
            catch(LlmException e){
                last=e;if(!e.retryable()||attempt==retries)break;
                try{Thread.sleep(Math.min(4000L,(long)Math.pow(2,attempt-1)*500L)+ThreadLocalRandom.current().nextLong(100,300));}
                catch(InterruptedException interrupted){Thread.currentThread().interrupt();throw new LlmException("LLM retry interrupted",interrupted,false,500);}
            }
        }
        throw last==null?new LlmException("LLM call failed",false,500):last;
    }
    private void persistFailure(String provider,String model,String promptKey){
        usage.save(new LlmUsageRecord(UUID.randomUUID(),provider,model,0,0,0,0,"FAILED",promptKey));
    }
    private static String blank(String value,String fallback){return value==null||value.isBlank()?fallback:value;}
}
