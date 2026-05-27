package com.minh.admin.service.impl;

import com.minh.admin.data.entity.TokenUsageLogEntity;
import com.minh.admin.data.repository.TokenUsageLogRepository;
import com.minh.enumeration.ProviderType;
import com.minh.enumeration.TokenOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenMeteringServiceImpl implements com.minh.admin.service.TokenMeteringService {

    private final TokenUsageLogRepository tokenUsageLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordEstimated(String userId, UUID agentId, TokenOperation operation,
                                 int estimatedPromptTokens, int estimatedCompletionTokens,
                                 String correlationId) {
        if (estimatedPromptTokens <= 0 && estimatedCompletionTokens <= 0) return;

        try {
            TokenUsageLogEntity log = new TokenUsageLogEntity();
            log.setId(UUID.randomUUID());
            log.setUserId(userId);
            log.setAgentId(agentId);
            log.setOperation(operation);
            log.setPromptTokens((long) estimatedPromptTokens);
            log.setCompletionTokens((long) estimatedCompletionTokens);
            log.setTotalTokens((long) (estimatedPromptTokens + estimatedCompletionTokens));
            log.setCorrelationId(correlationId);
            tokenUsageLogRepository.save(log);
        } catch (Exception ex) {
            log.warn("Failed to record token usage (non-fatal): {}", ex.getMessage());
        }
    }
}
