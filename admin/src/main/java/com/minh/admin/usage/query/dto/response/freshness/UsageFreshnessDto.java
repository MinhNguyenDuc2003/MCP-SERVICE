package com.minh.admin.usage.query.dto.response.freshness;

import java.time.LocalDate;

public record UsageFreshnessDto(LocalDate latestAggregatedDate) {}
