package com.minh.admin.token.estimation;

import java.util.List;

public interface TokenEstimator {
    int estimateInputTokens(String model, String systemPrompt, String userPrompt, List<String> history, String summary);
    int estimateOutputTokens(String model, String text);
}
