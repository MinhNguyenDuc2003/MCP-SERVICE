package com.minh.admin.usage.aggregate.service;

import com.minh.admin.data.repository.UsageAggregationRepository;
import com.minh.admin.data.repository.UsageAggregationStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsageAggregationService {

    private final UsageAggregationStateRepository stateRepo;
    private final UsageAggregationRepository aggRepo;

    /**
     * Aggregates all finalized days up to yesterday.
     * Idempotent: each day is processed exactly once; gaps from downtime are recovered automatically.
     */
    @Transactional
    public void runAggregation(LocalDate todayUtc) {
        LocalDate targetDay = todayUtc.minusDays(1);
        LocalDate fallback  = targetDay.minusDays(1);
        LocalDate lastProcessed = stateRepo.getLastProcessedDate(fallback);

        if (lastProcessed.isBefore(targetDay)) {
            lastProcessed.plusDays(1).datesUntil(targetDay.plusDays(1)).forEach(day -> {
                log.debug("Aggregating usage for {}", day);
                aggRepo.recomputeDay(day);
            });
            stateRepo.updateLastProcessedDate(targetDay);
        }
    }
}
