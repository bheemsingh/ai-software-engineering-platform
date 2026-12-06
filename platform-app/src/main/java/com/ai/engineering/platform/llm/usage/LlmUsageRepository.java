package com.ai.engineering.platform.llm.usage;

import java.util.List;

public interface LlmUsageRepository {
    void save(LlmUsageRecord record);
    List<LlmUsageRecord> recent(int limit);
}
