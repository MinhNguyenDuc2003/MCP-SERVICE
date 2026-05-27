package com.minh.admin.usage.query.dto.response.user;

public record UsageByUserRowDto(String userId, String userName, long promptTokens, long completionTokens, long totalTokens) {}
