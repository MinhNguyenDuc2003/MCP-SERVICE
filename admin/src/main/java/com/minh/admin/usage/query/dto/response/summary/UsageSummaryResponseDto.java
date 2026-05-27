package com.minh.admin.usage.query.dto.response.summary;

public record UsageSummaryResponseDto(long totalTokens, long promptTokens, long completionTokens) {}
