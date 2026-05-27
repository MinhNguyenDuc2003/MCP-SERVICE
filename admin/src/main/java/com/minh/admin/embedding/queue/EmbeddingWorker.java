package com.minh.admin.embedding.queue;

import com.minh.admin.configuration.properties.EmbeddingWorkerProperties;
import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.admin.data.entity.KnowledgeChunkEntity;
import com.minh.admin.data.repository.KnowledgeChunkRepository;
import com.minh.admin.embedding.job.EmbeddingJobService;
import com.minh.admin.embedding.job.EmbeddingJobStatusService;
import com.minh.admin.embedding.runtime.EmbeddingService;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingWorker {

    private final EmbeddingJobService embeddingJobService;
    private final KnowledgeChunkRepository chunkRepo;
    private final EmbeddingService embeddingService;
    private final EmbeddingJobStatusService statusService;
    private final EmbeddingWorkerProperties props;
    private final ApplicationContext applicationContext;

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    @Scheduled(fixedDelayString = "${embedding.worker.poll-interval-ms:500}")
    public void processQueue() {
        List<EmbeddingJobEntity> jobs = embeddingJobService.takeBatch(props.getBatchSize());
        if (jobs.isEmpty()) return;

        for (EmbeddingJobEntity job : jobs) {
            executor.submit(() -> processJob(job));
        }
    }

    private void processJob(EmbeddingJobEntity job) {
        String correlationId = "embed-" + job.getId();
        try {
            KnowledgeChunkEntity chunk = chunkRepo.findById(job.getChunkId())
                    .orElseThrow(() -> new EntityNotFoundException("Chunk missing for job " + job.getId()));

            embeddingService.embed(job.getAgentId(), chunk.getContent(),
                    correlationId + ":chunk-" + chunk.getId());

            VectorStore vectorStore = applicationContext.getBean(VectorStore.class);
            vectorStore.add(List.of(toDocument(chunk)));

            statusService.markSuccess(job);
        } catch (RequestNotPermitted ex) {
            log.warn("RateLimiter blocked job {}. Retrying later.", job.getId());
            statusService.markRetryLater(job, ex);
        } catch (DataAccessException ex) {
            log.warn("DB failure for job {}: {}. Retrying later.", job.getId(), ex.getMessage());
            statusService.markRetryLater(job, ex);
        } catch (EntityNotFoundException ex) {
            log.error("Missing chunk for job {}: {}", job.getId(), ex.getMessage());
            statusService.markFailure(job, ex);
        } catch (Exception ex) {
            log.error("Job {} failed: {}", job.getId(), ex.getMessage(), ex);
            statusService.markFailure(job, ex);
        }
    }

    private Document toDocument(KnowledgeChunkEntity chunk) {
        return new Document(
                chunk.getId().toString(),
                chunk.getContent(),
                Map.of(
                        "chunkId", chunk.getId().toString(),
                        "chunkOrder", chunk.getChunkOrder(),
                        "knowledgeId", chunk.getKnowledgeId().toString()
                )
        );
    }
}
