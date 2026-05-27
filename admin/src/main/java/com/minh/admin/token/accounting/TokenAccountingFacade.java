package com.minh.admin.token.accounting;

import com.minh.admin.token.estimation.TokenEstimatorSelector;
import com.minh.enumeration.TokenOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TokenAccountingFacade {

    private static final double SUMMARY_WEIGHT = 0.5;

    private final TokenMeteringService tokenMeteringService;
    private final TokenEstimatorSelector tokenEstimatorSelector;

    public int estimateInput(String model, String combinedPrompt, List<String> history, String summary) {
        return tokenEstimatorSelector.select(model)
                .estimateInputTokens(model, "", combinedPrompt, history, summary);
    }

    public int estimateOutput(String model, String text) {
        return tokenEstimatorSelector.select(model).estimateOutputTokens(model, text);
    }

    public void assertInputBudget(String userId, TokenOperation operation, int estimatedInputTokens) {
        switch (operation) {
            case CHAT -> tokenMeteringService.assertWithinBudget(userId, estimatedInputTokens);
            case SUMMARIZATION -> tokenMeteringService.assertWithinBudget(userId, (int) (estimatedInputTokens * SUMMARY_WEIGHT));
            default -> { /* EMBEDDING, TOOL, RERANK are not budget-gated */ }
        }
    }

    public void recordWithFallback(LlmAccountingContext ctx, ChatResponse response) {
        var usage = response.getMetadata().getUsage();
        if (usage != null && isMeaningfulUsage(usage)) {
            tokenMeteringService.record(ctx.userId(), ctx.agentId(), ctx.operation(),
                    usage, null, ctx.correlationId());
            return;
        }
        int estimatedOutput = estimateOutput(ctx.model(), ctx.outputText());
        tokenMeteringService.recordEstimated(ctx.userId(), ctx.agentId(), ctx.operation(),
                ctx.estimatedInputTokens(), estimatedOutput, ctx.correlationId());
    }

    private boolean isMeaningfulUsage(org.springframework.ai.chat.metadata.Usage usage) {
        return usage.getTotalTokens() > 0 || usage.getPromptTokens() > 0 || usage.getCompletionTokens() > 0;
    }
}
