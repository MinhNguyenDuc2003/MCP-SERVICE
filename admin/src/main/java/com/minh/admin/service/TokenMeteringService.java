package com.minh.admin.service;

import com.minh.enumeration.TokenOperation;

import java.util.UUID;

public interface TokenMeteringService {

    void recordEstimated(String userId, UUID agentId, TokenOperation operation,
                         int estimatedPromptTokens, int estimatedCompletionTokens,
                         String correlationId);
}
