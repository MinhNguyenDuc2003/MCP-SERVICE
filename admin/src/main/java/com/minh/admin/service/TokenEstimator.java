package com.minh.admin.service;

import java.util.List;

public interface TokenEstimator {
    int estimateInputTokens(String model, String systemPrompt, String userPrompt,
                             List<String> history, String summary);
}
