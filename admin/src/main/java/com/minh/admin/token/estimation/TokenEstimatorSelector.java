package com.minh.admin.token.estimation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TokenEstimatorSelector {

    private final GptTokenEstimator gpt;
    private final HeuristicTokenEstimator heuristic;

    public TokenEstimator select(String model) {
        return isGptCompatible(model) ? gpt : heuristic;
    }

    private boolean isGptCompatible(String model) {
        if (model == null) return false;
        String lower = model.toLowerCase();
        return lower.startsWith("gpt-") || lower.startsWith("gpt_") || lower.contains("gpt") || lower.contains("claude");
    }
}
