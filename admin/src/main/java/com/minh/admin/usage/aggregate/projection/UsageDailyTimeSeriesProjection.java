package com.minh.admin.usage.aggregate.projection;

import java.time.LocalDate;

public interface UsageDailyTimeSeriesProjection {
    LocalDate getUsageDate();
    long getTotalTokens();
    long getPromptTokens();
    long getCompletionTokens();
}
