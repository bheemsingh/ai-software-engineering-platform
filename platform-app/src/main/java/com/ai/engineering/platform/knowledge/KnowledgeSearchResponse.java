package com.ai.engineering.platform.knowledge;

import java.util.List;

public record KnowledgeSearchResponse(String query, List<KnowledgeSearchResult> results,
                                      String retrievedContext) {}
