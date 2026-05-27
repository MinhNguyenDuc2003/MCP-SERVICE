package com.minh.admin.token.estimation;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HeuristicTokenEstimator implements TokenEstimator {

    private static final int CHARS_PER_TOKEN = 4;

    @Override
    public int estimateInputTokens(String model, String systemPrompt, String userPrompt, List<String> history, String summary) {
        int total = 0;
        if (systemPrompt != null) total += systemPrompt.length() / CHARS_PER_TOKEN;
        if (summary != null && !summary.isBlank()) total += summary.length() / CHARS_PER_TOKEN;
        if (history != null) for (String h : history) total += h.length() / CHARS_PER_TOKEN;
        if (userPrompt != null) total += userPrompt.length() / CHARS_PER_TOKEN;
        return Math.max(1, total);
    }

    @Override
    public int estimateOutputTokens(String model, String text) {
        if (text == null || text.isBlank()) return 0;
        return Math.max(1, text.length() / CHARS_PER_TOKEN);
    }
}
