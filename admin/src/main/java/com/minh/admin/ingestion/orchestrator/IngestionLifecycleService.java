package com.minh.admin.ingestion.orchestrator;

import com.minh.admin.ingestion.job.IngestionJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionLifecycleService {

    private final IngestionJobService ingestionJobService;

    @Async("taskExecutor")
    public void triggerIngestionAsync(UUID agentId, UUID knowledgeId) {
        log.info("triggerIngestionAsync on thread '{}' for knowledge={}",
                Thread.currentThread().getName(), knowledgeId);
        ingestionJobService.enqueue(agentId, knowledgeId);
    }
}
