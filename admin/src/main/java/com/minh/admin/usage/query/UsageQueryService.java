package com.minh.admin.usage.query;

import com.minh.admin.data.repository.UsageAggregationRepository;
import com.minh.admin.model.UsageGroupBy;
import com.minh.admin.usage.query.dto.response.agent.UsageByAgentResponseDto;
import com.minh.admin.usage.query.dto.response.agent.UsageByAgentRowDto;
import com.minh.admin.usage.query.dto.response.freshness.UsageFreshnessDto;
import com.minh.admin.usage.query.dto.response.summary.UsageSummaryResponseDto;
import com.minh.admin.usage.query.dto.response.timeseries.UsageTimeSeriesPointDto;
import com.minh.admin.usage.query.dto.response.timeseries.UsageTimeSeriesResponseDto;
import com.minh.admin.usage.query.dto.response.user.UsageByUserResponseDto;
import com.minh.admin.usage.query.dto.response.user.UsageByUserRowDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsageQueryService {

    private static final String INVALID_DATE_RANGE = "`from` must be before or equal to `to`";

    private final UsageAggregationRepository usageRepository;

    public UsageSummaryResponseDto getSummary(LocalDate from, LocalDate to) {
        var usage = usageRepository.sumUsage(from, to);
        if (usage == null) return new UsageSummaryResponseDto(0, 0, 0);
        return new UsageSummaryResponseDto(usage.getTotalTokens(), usage.getPromptTokens(), usage.getCompletionTokens());
    }

    public UsageTimeSeriesResponseDto getDailyTimeSeries(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) throw new IllegalArgumentException(INVALID_DATE_RANGE);
        List<UsageTimeSeriesPointDto> points = usageRepository.aggregateDaily(from, to).stream()
                .map(p -> new UsageTimeSeriesPointDto(p.getUsageDate(), p.getTotalTokens(), p.getPromptTokens(), p.getCompletionTokens()))
                .toList();
        return new UsageTimeSeriesResponseDto(UsageGroupBy.DAY, points);
    }

    public UsageByAgentResponseDto getUsageByAgent(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) throw new IllegalArgumentException(INVALID_DATE_RANGE);
        List<UsageByAgentRowDto> rows = usageRepository.aggregateByAgent(from, to).stream()
                .map(r -> new UsageByAgentRowDto(r.getAgentId(), r.getAgentName(), r.getPromptTokens(), r.getCompletionTokens(), r.getTotalTokens()))
                .toList();
        return new UsageByAgentResponseDto(from, to, rows);
    }

    public UsageByUserResponseDto getUsageByUser(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) throw new IllegalArgumentException(INVALID_DATE_RANGE);
        List<UsageByUserRowDto> rows = usageRepository.aggregateByUser(from, to).stream()
                .map(r -> new UsageByUserRowDto(r.getUserId(), r.getUserName(), r.getPromptTokens(), r.getCompletionTokens(), r.getTotalTokens()))
                .toList();
        return new UsageByUserResponseDto(from, to, rows);
    }

    public UsageFreshnessDto getFreshness() {
        return new UsageFreshnessDto(usageRepository.findLatestAggregatedDate());
    }
}
