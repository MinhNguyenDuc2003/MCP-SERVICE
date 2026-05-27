package com.minh.admin.embedding.recovery;

import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.admin.data.repository.EmbeddingJobRepository;
import com.minh.enumeration.JobStatus;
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
public class EmbeddingRecoveryService implements ApplicationRunner {

    private final EmbeddingJobRepository embeddingJobRepo;

    @Transactional
    @Override
    public void run(ApplicationArguments args) {
        List<EmbeddingJobEntity> running = embeddingJobRepo.findAllByStatus(JobStatus.RUNNING);

        if (!running.isEmpty()) {
            log.warn("Recovering {} embedding jobs stuck in RUNNING state...", running.size());
        }

        running.forEach(job -> {
            job.setStatus(JobStatus.PENDING);
            job.setStartedAt(null);
            job.setFinishedAt(null);
            job.setErrorMessage("Server restarted before embedding completed. Retrying.");
            embeddingJobRepo.save(job);
        });

        if (!running.isEmpty()) {
            log.info("Recovered {} embedding jobs.", running.size());
        }
    }
}
