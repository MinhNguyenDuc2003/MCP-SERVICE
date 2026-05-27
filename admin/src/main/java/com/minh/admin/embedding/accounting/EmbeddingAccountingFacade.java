package com.minh.admin.embedding.accounting;

import com.minh.admin.service.impl.TokenMeteringServiceImpl;
import com.minh.admin.token.estimation.TokenEstimatorSelector;
import com.minh.enumeration.TokenOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmbeddingAccountingFacade {

    private static final int FALLBACK_CHARS_PER_TOKEN = 4;

    private final TokenEstimatorSelector tokenEstimatorSelector;
    private final TokenMeteringServiceImpl tokenMeteringService;

    public void record(UUID agentId, String model, Object input, String correlationId) {
        int estimatedPromptTokens;
        try {
            estimatedPromptTokens = estimatePromptTokens(model, input);
        } catch (Exception e) {
            estimatedPromptTokens = fallbackEstimate(input);
        }

        if (estimatedPromptTokens <= 0) return;

        tokenMeteringService.recordEstimated(null, agentId, TokenOperation.EMBEDDING,
                estimatedPromptTokens, 0, correlationId);
    }

    private int estimatePromptTokens(String model, Object input) {
        var estimator = tokenEstimatorSelector.select(model);
        if (input instanceof String text) {
            return estimator.estimateInputTokens(model, "", text, Collections.emptyList(), "");
        }
        if (input instanceof List<?> list) {
            return list.stream()
                    .filter(i -> i instanceof String)
                    .mapToInt(i -> estimator.estimateInputTokens(model, "", (String) i,
                            Collections.emptyList(), ""))
                    .sum();
        }
        return 0;
    }

    private int fallbackEstimate(Object input) {
        if (input instanceof String text) return text.length() / FALLBACK_CHARS_PER_TOKEN;
        if (input instanceof List<?> list) {
            return list.stream().filter(i -> i instanceof String)
                    .mapToInt(i -> ((String) i).length() / FALLBACK_CHARS_PER_TOKEN).sum();
        }
        return 0;
    }
}
