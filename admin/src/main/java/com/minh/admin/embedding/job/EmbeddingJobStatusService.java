package com.minh.admin.embedding.job;

import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.admin.data.repository.EmbeddingJobRepository;
import com.minh.admin.service.KnowledgeReadinessService;
import com.minh.enumeration.JobStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class EmbeddingJobStatusService {

    private static final int MAX_ERROR_MESSAGE_LEN = 2_000;
    private static final long BASE_BACKOFF_MS = 1_000L;
    private static final long MAX_BACKOFF_MS = 30_000L;
    private static final long MAX_JITTER_MS = 800L;

    private final EmbeddingJobRepository jobRepo;
    private final KnowledgeReadinessService readinessService;

    @Transactional
    public void markSuccess(EmbeddingJobEntity job) {
        job.setStatus(JobStatus.SUCCESS);
        job.setFinishedAt(LocalDateTime.now());
        job.setErrorMessage(null);
        job.setNextAttemptAt(null);
        jobRepo.save(job);
        readinessService.refreshReadiness(job.getAgentKnowledgeId());
    }

    @Transactional
    public void markRetryLater(EmbeddingJobEntity job, Throwable ex) {
        job.setErrorMessage(truncate(ex.getMessage()));
        long delayMs = computeBackoffMs(job.getAttempts());
        job.setNextAttemptAt(LocalDateTime.now().plusNanos(delayMs * 1_000_000L));
        job.setStatus(JobStatus.PENDING);
        jobRepo.save(job);
    }

    @Transactional
    public void markFailure(EmbeddingJobEntity job, Throwable ex) {
        job.setAttempts((short) (job.getAttempts() + 1));
        job.setErrorMessage(truncate(ex.getMessage()));

        if (job.getAttempts() >= job.getMaxAttempts()) {
            job.setStatus(JobStatus.FAILED);
            job.setFinishedAt(LocalDateTime.now());
            job.setNextAttemptAt(null);
        } else {
            long delayMs = computeBackoffMs(job.getAttempts());
            job.setNextAttemptAt(LocalDateTime.now().plusNanos(delayMs * 1_000_000L));
            job.setStatus(JobStatus.PENDING);
        }

        jobRepo.save(job);
        readinessService.refreshReadiness(job.getAgentKnowledgeId());
    }

    private long computeBackoffMs(int attempt) {
        long base = (long) (Math.pow(2, attempt) * BASE_BACKOFF_MS);
        long jitter = ThreadLocalRandom.current().nextLong(0, MAX_JITTER_MS);
        return Math.min(base + jitter, MAX_BACKOFF_MS);
    }

    private String truncate(String msg) {
        return msg != null && msg.length() > MAX_ERROR_MESSAGE_LEN
                ? msg.substring(0, MAX_ERROR_MESSAGE_LEN) : msg;
    }
}
