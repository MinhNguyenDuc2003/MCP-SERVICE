package com.minh.admin.token.accounting;

import com.minh.enumeration.TokenOperation;

import java.util.UUID;

public record LlmAccountingContext(
        String userId,
        UUID agentId,
        TokenOperation operation,
        String model,
        String inputText,
        String outputText,
        int estimatedInputTokens,
        String correlationId
) {}
