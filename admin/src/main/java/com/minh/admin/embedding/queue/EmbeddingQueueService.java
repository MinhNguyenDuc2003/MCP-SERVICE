package com.minh.admin.embedding.queue;

import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.admin.data.entity.KnowledgeChunkEntity;
import com.minh.admin.data.repository.EmbeddingJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmbeddingQueueService {

    private final EmbeddingJobRepository embeddingJobRepo;

    @Transactional
    public EmbeddingJobEntity enqueueForChunk(KnowledgeChunkEntity chunk) {
        EmbeddingJobEntity job = new EmbeddingJobEntity();
        job.setAgentId(chunk.getKnowledgeId()); // will be resolved in worker via knowledge
        job.setAgentKnowledgeId(chunk.getKnowledgeId());
        job.setChunkId(chunk.getId());
        return embeddingJobRepo.save(job);
    }
}
