package com.minh.admin.ingestion.worker;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.entity.IngestionJobEntity;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.data.repository.IngestionJobRepository;
import com.minh.admin.ingestion.job.IngestionJobService;
import com.minh.admin.ingestion.orchestrator.IngestionOrchestrator;
import com.minh.admin.service.KnowledgeChunkService;
import com.minh.enumeration.JobStatus;
import com.minh.enumeration.KnowledgeStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class IngestionWorker {

    private static final long WORKER_FIXED_DELAY_MS = 1_000L;
    private static final int MAX_ERROR_MSG_LEN = 2_000;

    private final IngestionJobRepository jobRepo;
    private final IngestionJobService jobService;
    private final AgentKnowledgeRepository knowledgeRepo;
    private final KnowledgeChunkService knowledgeChunkService;
    private final IngestionOrchestrator orchestrator;
    private final PlatformTransactionManager txManager;

    @Scheduled(fixedDelay = WORKER_FIXED_DELAY_MS)
    public void processQueue() {
        IngestionJobEntity job = jobService.nextPending();
        if (job == null) return;
        execute(job);
    }

    private void execute(IngestionJobEntity job) {
        try {
            log.info("Processing ingestion job {} (agent={}, attempts={})",
                    job.getId(), job.getAgentId(), job.getAttempts());
            executeJob(job);
        } catch (Exception ex) {
            log.error("Unexpected ingestion error: {}", ex.getMessage(), ex);
            handleFailure(job, ex.getMessage());
        }
    }

    private void executeJob(IngestionJobEntity job) {
        AgentKnowledgeEntity knowledge = knowledgeRepo.findById(job.getAgentKnowledgeId())
                .orElseThrow();
        UUID agentId = knowledge.getAgentId();
        UUID knowledgeId = knowledge.getId();

        // STEP 1: Mark job RUNNING
        transactional(() -> jobService.markRunning(job));

        // STEP 2: Mark knowledge INGESTING
        transactional(() -> {
            knowledge.setStatus(KnowledgeStatus.INGESTING);
            knowledge.setLastProcessedAt(LocalDateTime.now());
            knowledgeRepo.save(knowledge);
        });

        // STEP 3: Delete old chunks
        transactional(() -> knowledgeChunkService.deleteAllChunks(agentId, knowledgeId));

        // STEP 4: Long-running ingestion (no TX)
        orchestrator.process(knowledge);

        // STEP 5: Mark success
        transactional(() -> {
            jobService.markSuccess(job);
            knowledge.setStatus(KnowledgeStatus.EMBEDDING_PENDING);
            knowledgeRepo.save(knowledge);
        });
    }

    private void handleFailure(IngestionJobEntity job, String message) {
        String truncated = message != null && message.length() > MAX_ERROR_MSG_LEN
                ? message.substring(0, MAX_ERROR_MSG_LEN) : message;

        transactional(() -> {
            jobService.incrementAttempts(job);
            boolean exceeded = job.getAttempts() >= job.getMaxAttempts();

            if (exceeded) {
                log.error("Ingestion permanently failed: job={}, knowledge={}, reason={}",
                        job.getId(), job.getAgentKnowledgeId(), truncated);
                jobService.markFailed(job, truncated != null ? truncated : "Unknown error");

                knowledgeRepo.findById(job.getAgentKnowledgeId()).ifPresent(k -> {
                    k.setStatus(KnowledgeStatus.FAILED);
                    k.setErrorMessage(truncated);
                    knowledgeRepo.save(k);
                });
            } else {
                log.warn("Requeuing ingestion job {} (attempt {})", job.getId(), job.getAttempts());
                job.setStatus(JobStatus.PENDING);
                job.setErrorMessage(truncated);
                jobRepo.save(job);
            }
        });
    }

    private void transactional(Runnable block) {
        new TransactionTemplate(txManager).executeWithoutResult(status -> block.run());
    }
}
