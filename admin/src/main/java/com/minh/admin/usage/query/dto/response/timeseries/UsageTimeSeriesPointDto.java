package com.minh.admin.usage.query.dto.response.timeseries;

import java.time.LocalDate;

public record UsageTimeSeriesPointDto(LocalDate date, long totalTokens, long promptTokens, long completionTokens) {}
