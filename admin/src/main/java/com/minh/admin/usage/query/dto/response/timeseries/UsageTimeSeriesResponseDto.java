package com.minh.admin.usage.query.dto.response.timeseries;

import com.minh.admin.model.UsageGroupBy;

import java.util.List;

public record UsageTimeSeriesResponseDto(UsageGroupBy groupBy, List<UsageTimeSeriesPointDto> points) {}
