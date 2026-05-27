package com.minh.admin.token.cache;

import java.time.LocalDate;

public interface DailyTokenUsageCache {
    Long getUsedTokens(String userId, LocalDate date);
    void incrementUsedTokens(String userId, LocalDate date, long delta);
    void setUsedTokens(String userId, LocalDate date, long value, long ttlSeconds);
}
