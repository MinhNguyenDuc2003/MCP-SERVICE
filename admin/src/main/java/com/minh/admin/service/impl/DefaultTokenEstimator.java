package com.minh.admin.service.impl;

import com.minh.admin.service.TokenEstimator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DefaultTokenEstimator implements TokenEstimator {

    private static final int CHARS_PER_TOKEN = 4;

    @Override
    public int estimateInputTokens(String model, String systemPrompt, String userPrompt,
                                    List<String> history, String summary) {
        int total = 0;
        if (systemPrompt != null) total += systemPrompt.length() / CHARS_PER_TOKEN;
        if (userPrompt != null) total += userPrompt.length() / CHARS_PER_TOKEN;
        if (summary != null) total += summary.length() / CHARS_PER_TOKEN;
        if (history != null) {
            for (String h : history) {
                if (h != null) total += h.length() / CHARS_PER_TOKEN;
            }
        }
        return total;
    }
}
