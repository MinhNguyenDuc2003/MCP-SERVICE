package com.minh.admin.token.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RedisDailyTokenUsageCache implements DailyTokenUsageCache {

    private final StringRedisTemplate redisTemplate;

    @Override
    public Long getUsedTokens(String userId, LocalDate date) {
        String value = redisTemplate.opsForValue().get(key(userId, date));
        return value == null ? null : Long.parseLong(value);
    }

    @Override
    public void incrementUsedTokens(String userId, LocalDate date, long delta) {
        String k = key(userId, date);
        Long newValue = redisTemplate.opsForValue().increment(k, delta);
        if (newValue != null && newValue == delta) {
            redisTemplate.expire(k, durationUntilEndOfDay(date));
        }
    }

    @Override
    public void setUsedTokens(String userId, LocalDate date, long value, long ttlSeconds) {
        redisTemplate.opsForValue().set(key(userId, date), String.valueOf(value), ttlSeconds, TimeUnit.SECONDS);
    }

    private String key(String userId, LocalDate date) {
        return "token:used:" + userId + ":" + date;
    }

    private Duration durationUntilEndOfDay(LocalDate date) {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime endOfDay = date.plusDays(1).atStartOfDay(ZoneOffset.UTC);
        return Duration.between(now, endOfDay);
    }
}
