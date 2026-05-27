package com.minh.admin.usage.aggregate.projection;

import java.util.UUID;

public interface UsageByAgentProjection {
    UUID getAgentId();
    String getAgentName();
    long getPromptTokens();
    long getCompletionTokens();
    long getTotalTokens();
}
