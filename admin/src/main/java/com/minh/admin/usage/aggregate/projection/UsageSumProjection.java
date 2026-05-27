package com.minh.admin.usage.aggregate.projection;

public interface UsageSumProjection {
    long getTotalTokens();
    long getPromptTokens();
    long getCompletionTokens();
}
