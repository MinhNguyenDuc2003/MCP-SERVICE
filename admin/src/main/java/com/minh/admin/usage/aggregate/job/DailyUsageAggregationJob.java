package com.minh.admin.usage.aggregate.job;

import com.minh.admin.usage.aggregate.service.UsageAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class DailyUsageAggregationJob {

    private final UsageAggregationService aggregationService;

    @Scheduled(cron = "0 5 0 * * *", zone = "UTC")
    public void scheduledRun() {
        run();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        run();
    }

    private void run() {
        aggregationService.runAggregation(LocalDate.now(ZoneOffset.UTC));
    }
}
