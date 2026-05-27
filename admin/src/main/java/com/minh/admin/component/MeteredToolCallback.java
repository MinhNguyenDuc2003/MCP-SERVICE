package com.minh.admin.component;

import com.minh.admin.service.TokenMeteringService;
import com.minh.enumeration.TokenOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.util.UUID;

@RequiredArgsConstructor
public class MeteredToolCallback implements ToolCallback {

    private final ToolCallback delegate;
    private final TokenMeteringService tokenMeteringService;
    private final String userId;
    private final UUID agentId;
    private final String rootCorrelationId;

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public String call(String toolInput) {
        int estimatedPrompt = estimateTokens(toolInput);
        String result = delegate.call(toolInput);
        int estimatedCompletion = estimateTokens(result);
        try {
            tokenMeteringService.recordEstimated(
                    userId, agentId, TokenOperation.TOOL,
                    estimatedPrompt, estimatedCompletion,
                    rootCorrelationId);
        } catch (Exception ignored) {
        }
        return result;
    }

    private int estimateTokens(String text) {
        if (text == null || text.isBlank()) return 0;
        return Math.max(1, text.length() / 4);
    }
}
