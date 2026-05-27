package com.minh.admin.usage.aggregate.projection;

public interface UsageByUserProjection {
    String getUserId();
    String getUserName();
    long getPromptTokens();
    long getCompletionTokens();
    long getTotalTokens();
}
