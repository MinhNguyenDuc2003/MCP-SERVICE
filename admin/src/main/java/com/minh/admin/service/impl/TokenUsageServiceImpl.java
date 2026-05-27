package com.minh.admin.service.impl;

import com.minh.admin.data.entity.TokenUsageLogEntity;
import com.minh.admin.data.entity.UsageAggregationStateEntity;
import com.minh.admin.data.mapper.TokenUsageMapper;
import com.minh.admin.data.repository.TokenUsageLogRepository;
import com.minh.admin.data.repository.UserTokenQuotaRepository;
import com.minh.admin.data.vo.TokenUsageLogVo;
import com.minh.admin.data.vo.TokenUsageSummaryVo;
import com.minh.admin.model.filter.TokenUsageFilter;
import com.minh.admin.service.TokenUsageService;
import com.minh.enumeration.TokenOperation;
import com.minh.service.base.BaseService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenUsageServiceImpl extends BaseService implements TokenUsageService {

    private final TokenUsageLogRepository usageLogRepository;
    private final UserTokenQuotaRepository quotaRepository;
    private final TokenUsageMapper usageMapper;
    private final EntityManager entityManager;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logUsage(UUID agentId, String userId, String provider, String model,
                         TokenOperation operation, Long promptTokens, Long completionTokens,
                         String correlationId, UUID conversationId, UUID messageId, UUID jobId, String toolName) {
        TokenUsageLogEntity entity = new TokenUsageLogEntity();
        entity.setId(UUID.randomUUID());
        entity.setAgentId(agentId);
        entity.setUserId(userId);
        entity.setProvider(provider);
        entity.setModel(model);
        entity.setOperation(operation);
        entity.setPromptTokens(promptTokens != null ? promptTokens : 0L);
        entity.setCompletionTokens(completionTokens != null ? completionTokens : 0L);
        entity.setTotalTokens(entity.getPromptTokens() + entity.getCompletionTokens());
        entity.setCorrelationId(correlationId);
        entity.setConversationId(conversationId);
        entity.setMessageId(messageId);
        entity.setJobId(jobId);
        entity.setToolName(toolName);
        usageLogRepository.save(entity);
    }

    @Override
    public Page<TokenUsageLogVo> getPaging(TokenUsageFilter filter) {
        LocalDate from = filter.getFromDate() != null ? filter.getFromDate() : LocalDate.now().minusDays(30);
        LocalDate to = filter.getToDate() != null ? filter.getToDate() : LocalDate.now();
        return usageLogRepository.getPaging(filter.getPageable(), filter.getAgentId(), filter.getUserId(), from, to)
                .map(usageMapper::entityToVo);
    }

    @Override
    public List<TokenUsageSummaryVo> getSummary(UUID agentId, String userId, LocalDate fromDate, LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.now().minusDays(30);
        LocalDate to = toDate != null ? toDate : LocalDate.now();
        String jpql = """
                SELECT new com.minh.admin.data.vo.TokenUsageSummaryVo(
                    :fromDate, :toDate, t.agentId, NULL, t.userId,
                    SUM(t.promptTokens), SUM(t.completionTokens), SUM(t.totalTokens),
                    t.operation, t.model
                )
                FROM TokenUsageLogEntity t
                WHERE t.usageDate >= :fromDate AND t.usageDate <= :toDate
                  AND (:agentId IS NULL OR t.agentId = :agentId)
                  AND (:userId IS NULL OR t.userId = :userId)
                GROUP BY t.agentId, t.userId, t.operation, t.model
                """;
        TypedQuery<TokenUsageSummaryVo> query = entityManager.createQuery(jpql, TokenUsageSummaryVo.class);
        query.setParameter("fromDate", from);
        query.setParameter("toDate", to);
        query.setParameter("agentId", agentId);
        query.setParameter("userId", userId);
        return query.getResultList();
    }

    @Override
    public LocalDate getAggregationFreshness() {
        UsageAggregationStateEntity state = entityManager
                .createQuery("SELECT u FROM UsageAggregationStateEntity u WHERE u.id = 1", UsageAggregationStateEntity.class)
                .getResultStream().findFirst().orElse(null);
        return state != null ? state.getLastProcessedDate() : null;
    }
}
