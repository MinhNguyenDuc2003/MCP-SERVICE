package com.minh.admin.embedding.accounting;

import com.minh.admin.data.entity.EmbeddingTierConfigEntity;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Slf4j
@Component
public class EmbeddingRateLimiter {

    private static final Duration RATE_LIMITER_TIMEOUT = Duration.ofSeconds(2);
    private static final long MILLIS_PER_SECOND = 1000L;
    private static final int STATUS_TOO_MANY_REQUESTS = 429;

    private final ConcurrentHashMap<String, RateLimiter> rateLimiters = new ConcurrentHashMap<>();

    public <T> T apply(UUID agentId, String tier, EmbeddingTierConfigEntity cfg, Supplier<T> action) {
        RateLimiter rateLimiter = rateLimiters.computeIfAbsent(agentId + ":" + tier, key ->
                RateLimiter.of(key, RateLimiterConfig.custom()
                        .limitForPeriod(cfg.getMaxCallsPerInterval())
                        .limitRefreshPeriod(Duration.ofSeconds(cfg.getIntervalSeconds()))
                        .timeoutDuration(RATE_LIMITER_TIMEOUT)
                        .build()));

        RetryConfig retryConfig = RetryConfig.<T>custom()
                .maxAttempts(cfg.getMaxRetries())
                .retryOnException(this::shouldRetry)
                .waitDuration(Duration.ofMillis(cfg.getBaseBackoffMs()))
                .build();

        Retry retry = Retry.of("embedding-" + agentId, retryConfig);

        return Retry.decorateSupplier(retry,
                RateLimiter.decorateSupplier(rateLimiter, action)).get();
    }

    private boolean shouldRetry(Throwable ex) {
        if (ex instanceof RequestNotPermitted) return true;
        if (ex instanceof IOException) return true;
        if (ex instanceof HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            return status == STATUS_TOO_MANY_REQUESTS || e.getStatusCode().is5xxServerError();
        }
        return false;
    }

    private long parseRetryAfterHeader(String header) {
        if (header == null) return -1;
        Long seconds = tryParseLong(header);
        if (seconds != null) return seconds * MILLIS_PER_SECOND;
        try {
            long ms = Duration.between(Instant.now(), ZonedDateTime.parse(header).toInstant()).toMillis();
            return Math.max(ms, 0);
        } catch (Exception ignored) {
            return -1;
        }
    }

    private Long tryParseLong(String s) {
        try { return Long.parseLong(s); } catch (NumberFormatException e) { return null; }
    }
}
