package com.minh.admin.service;

import com.minh.admin.data.vo.TokenUsageLogVo;
import com.minh.admin.data.vo.TokenUsageSummaryVo;
import com.minh.admin.model.filter.TokenUsageFilter;
import com.minh.enumeration.TokenOperation;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TokenUsageService {

    void logUsage(UUID agentId, String userId, String provider, String model,
                  TokenOperation operation, Long promptTokens, Long completionTokens,
                  String correlationId, UUID conversationId, UUID messageId, UUID jobId, String toolName);

    Page<TokenUsageLogVo> getPaging(TokenUsageFilter filter);

    List<TokenUsageSummaryVo> getSummary(UUID agentId, String userId, LocalDate fromDate, LocalDate toDate);

    LocalDate getAggregationFreshness();
}
