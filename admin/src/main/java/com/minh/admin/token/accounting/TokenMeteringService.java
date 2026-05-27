package com.minh.admin.token.accounting;

import com.minh.admin.data.entity.TokenUsageLogEntity;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.repository.TokenUsageLogRepository;
import com.minh.admin.data.repository.UserTokenQuotaRepository;
import com.minh.admin.exception.TokenLimitExceededException;
import com.minh.admin.exception.TokenQuotaUnavailableException;
import com.minh.admin.token.cache.DailyTokenUsageCache;
import com.minh.enumeration.TokenOperation;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service("tokenAccountingMeteringService")
@RequiredArgsConstructor
public class TokenMeteringService {

    private static final long DEFAULT_DAILY_LIMIT = 100_000L;
    private static final long MIN_CACHE_TTL_SECONDS = 60L;

    private final TokenUsageLogRepository tokenUsageLogRepository;
    private final UserTokenQuotaRepository userTokenQuotaRepository;
    private final AgentRepository agentRepository;
    private final DailyTokenUsageCache dailyTokenUsageCache;
    private final MeterRegistry meterRegistry;

    // ── Quota enforcement ─────────────────────────────────────────────────

    public void assertWithinBudget(String userId, int estimatedInputTokens) {
        TokenBudget budget = getBudget(userId);
        if (estimatedInputTokens > budget.remaining()) {
            throw new TokenLimitExceededException(
                    "Token limit exceeded. Required=" + estimatedInputTokens + ", Remaining=" + budget.remaining());
        }
    }

    public TokenBudget getBudget(String userId) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        long quota = userTokenQuotaRepository.findByUserId(userId)
                .map(q -> q.getDailyLimit())
                .orElse(DEFAULT_DAILY_LIMIT);

        Long cached = dailyTokenUsageCache.getUsedTokens(userId, today);
        if (cached != null) return new TokenBudget(quota, cached);

        long usedFromDb = tokenUsageLogRepository.sumTotalTokensByUserAndDate(userId, today) != null
                ? tokenUsageLogRepository.sumTotalTokensByUserAndDate(userId, today)
                : 0L;

        try {
            dailyTokenUsageCache.setUsedTokens(userId, today, usedFromDb, secondsUntilEndOfDayUtc());
        } catch (Exception ex) {
            log.error("Quota cache population failed — enforcement cannot proceed safely", ex);
            throw new TokenQuotaUnavailableException(ex);
        }

        return new TokenBudget(quota, usedFromDb);
    }

    // ── Accounting (best-effort) ──────────────────────────────────────────

    public void record(String userId, UUID agentId, TokenOperation operation,
                       Usage usage, String toolName, String correlationId) {
        if (userId == null || usage == null || usage.getTotalTokens() <= 0) return;
        try {
            var agent = agentRepository.findById(agentId).orElse(null);
            String provider = agent != null ? agent.getProvider().toString() : "UNKNOWN";
            String model    = agent != null ? agent.getModel() : "UNKNOWN";

            var entity = buildEntity(userId, agentId, operation, provider, model,
                    usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens(),
                    toolName, correlationId);
            tokenUsageLogRepository.save(entity);
            incrementDailyUsageBestEffort(userId, entity.getTotalTokens());
        } catch (Exception ex) {
            handleAccountingFailure(ex, correlationId);
        }
    }

    public void recordEstimated(String userId, UUID agentId, TokenOperation operation,
                                int estimatedPromptTokens, int estimatedCompletionTokens,
                                String correlationId) {
        if (userId == null) return;
        long prompt     = Math.max(0, estimatedPromptTokens);
        long completion = Math.max(0, estimatedCompletionTokens);
        long total      = prompt + completion;
        if (total <= 0) return;
        try {
            var entity = buildEntity(userId, agentId, operation, "ESTIMATED", "ESTIMATED",
                    prompt, completion, total, null, correlationId);
            tokenUsageLogRepository.save(entity);
            incrementDailyUsageBestEffort(userId, total);
        } catch (Exception ex) {
            handleAccountingFailure(ex, correlationId);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private TokenUsageLogEntity buildEntity(String userId, UUID agentId, TokenOperation operation,
                                             String provider, String model,
                                             long prompt, long completion, long total,
                                             String toolName, String correlationId) {
        TokenUsageLogEntity e = new TokenUsageLogEntity();
        e.setId(UUID.randomUUID());
        e.setUserId(userId);
        e.setAgentId(agentId);
        e.setOperation(operation);
        e.setProvider(provider);
        e.setModel(model);
        e.setPromptTokens(prompt);
        e.setCompletionTokens(completion);
        e.setTotalTokens(total);
        e.setToolName(toolName);
        e.setCorrelationId(correlationId);
        return e;
    }

    private void incrementDailyUsageBestEffort(String userId, long delta) {
        try {
            dailyTokenUsageCache.incrementUsedTokens(userId, LocalDate.now(ZoneOffset.UTC), delta);
        } catch (Exception ex) {
            log.error("Quota cache update failed (best-effort). userId={}", userId, ex);
            meterRegistry.counter("token.accounting.cache.failure").increment();
        }
    }

    private void handleAccountingFailure(Exception ex, String correlationId) {
        log.error("Best-effort token accounting failed. correlationId={}", correlationId, ex);
        meterRegistry.counter("token.accounting.failure").increment();
    }

    public long secondsUntilEndOfDayUtc() {
        Instant now = Instant.now();
        Instant endOfDay = LocalDate.now(ZoneOffset.UTC).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        return Math.max(MIN_CACHE_TTL_SECONDS, Duration.between(now, endOfDay).getSeconds());
    }
}
