package com.minh.admin.embedding.job;

import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.admin.data.repository.EmbeddingJobRepository;
import com.minh.enumeration.JobStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmbeddingJobService {

    private final EmbeddingJobRepository jobRepo;

    @Transactional
    public Optional<EmbeddingJobEntity> takeJob() {
        List<EmbeddingJobEntity> pending = jobRepo.findPendingJobsReady(
                JobStatus.PENDING, LocalDateTime.now(), 1);
        if (pending.isEmpty()) return Optional.empty();

        EmbeddingJobEntity job = pending.get(0);
        job.setStatus(JobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());
        job.setNextAttemptAt(null);
        return Optional.of(jobRepo.save(job));
    }

    @Transactional
    public List<EmbeddingJobEntity> takeBatch(int limit) {
        List<EmbeddingJobEntity> result = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            Optional<EmbeddingJobEntity> job = takeJob();
            if (job.isEmpty()) break;
            result.add(job.get());
        }
        return result;
    }
}
