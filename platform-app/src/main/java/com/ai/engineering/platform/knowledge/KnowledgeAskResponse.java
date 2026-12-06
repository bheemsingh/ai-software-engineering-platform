package com.ai.engineering.platform.knowledge;

import com.ai.engineering.platform.llm.api.LlmResponse;
import java.util.List;

public record KnowledgeAskResponse(String question, String answer,
                                   List<KnowledgeSearchResult> sources,
                                   LlmResponse llm) {}
