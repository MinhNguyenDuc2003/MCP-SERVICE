package com.minh.admin.ingestion.recovery;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.entity.IngestionJobEntity;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.data.repository.IngestionJobRepository;
import com.minh.enumeration.JobStatus;
import com.minh.enumeration.KnowledgeStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class IngestionRecoveryService implements ApplicationRunner {

    private static final String RECOVERY_JOB_MESSAGE =
            "Server restarted before ingestion completed. Retrying.";
    private static final String RECOVERY_KNOWLEDGE_MESSAGE =
            "Server restarted before ingestion completed.";

    private final IngestionJobRepository jobRepo;
    private final AgentKnowledgeRepository knowledgeRepo;

    @Transactional
    @Override
    public void run(ApplicationArguments args) {
        log.info("IngestionRecoveryService starting...");
        int jobCount = resetRunningJobs();
        int knowledgeCount = resetStuckKnowledge();
        log.info("IngestionRecoveryService completed. Jobs recovered={}, knowledge recovered={}",
                jobCount, knowledgeCount);
    }

    private int resetRunningJobs() {
        List<IngestionJobEntity> running = jobRepo.findAllByStatus(JobStatus.RUNNING);
        if (running.isEmpty()) return 0;

        log.warn("Recovering {} ingestion jobs stuck in RUNNING state...", running.size());
        running.forEach(job -> {
            job.setStatus(JobStatus.PENDING);
            job.setStartedAt(null);
            job.setFinishedAt(null);
            job.setErrorMessage(RECOVERY_JOB_MESSAGE);
            jobRepo.save(job);
        });
        log.info("Recovered {} ingestion jobs.", running.size());
        return running.size();
    }

    private int resetStuckKnowledge() {
        List<AgentKnowledgeEntity> stuck = knowledgeRepo.findAllByStatusAndDeletedAtIsNull(KnowledgeStatus.INGESTING);
        if (stuck.isEmpty()) return 0;

        log.warn("Recovering {} knowledge entries stuck in INGESTING state...", stuck.size());
        stuck.forEach(k -> {
            k.setStatus(KnowledgeStatus.PENDING);
            k.setErrorMessage(RECOVERY_KNOWLEDGE_MESSAGE);
            knowledgeRepo.save(k);
        });
        log.info("Recovered {} knowledge entries.", stuck.size());
        return stuck.size();
    }
}
