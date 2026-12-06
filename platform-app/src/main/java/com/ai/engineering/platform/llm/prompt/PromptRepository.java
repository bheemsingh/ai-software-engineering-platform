package com.ai.engineering.platform.llm.prompt;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface PromptRepository {
    PromptTemplate create(CreatePromptRequest request);
    PromptVersion createVersion(UUID promptId, CreatePromptVersionRequest request);
    PromptVersion publish(UUID promptId, int version);
    PromptVersion findPublished(String promptKey);
    PromptVersion findVersion(String promptKey, int version);
    List<PromptTemplate> list();
    List<PromptVersion> versions(UUID promptId);
    String render(String template, Map<String,String> variables);
}
