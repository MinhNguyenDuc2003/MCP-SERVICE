package com.minh.admin.ingestion.job;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.entity.IngestionJobEntity;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.repository.IngestionJobRepository;
import com.minh.enumeration.JobStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IngestionJobService {

    private final IngestionJobRepository repo;
    private final AgentRepository agentRepo;
    private final AgentKnowledgeRepository knowledgeRepo;

    @Transactional
    public IngestionJobEntity enqueue(UUID agentId, UUID knowledgeId) {
        agentRepo.findById(agentId)
                .orElseThrow(() -> new EntityNotFoundException("Agent not found: " + agentId));
        knowledgeRepo.findById(knowledgeId)
                .orElseThrow(() -> new EntityNotFoundException("Knowledge not found: " + knowledgeId));

        IngestionJobEntity job = new IngestionJobEntity();
        job.setAgentId(agentId);
        job.setAgentKnowledgeId(knowledgeId);
        return repo.save(job);
    }

    @Transactional
    public void markRunning(IngestionJobEntity job) {
        job.setStatus(JobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());
        repo.save(job);
    }

    @Transactional
    public void markSuccess(IngestionJobEntity job) {
        job.setStatus(JobStatus.SUCCESS);
        job.setFinishedAt(LocalDateTime.now());
        job.setErrorMessage(null);
        repo.save(job);
    }

    @Transactional
    public void markFailed(IngestionJobEntity job, String error) {
        job.setStatus(JobStatus.FAILED);
        job.setFinishedAt(LocalDateTime.now());
        job.setErrorMessage(error);
        repo.save(job);
    }

    @Transactional
    public void incrementAttempts(IngestionJobEntity job) {
        job.setAttempts((short) (job.getAttempts() + 1));
        repo.save(job);
    }

    @Transactional(readOnly = true)
    public IngestionJobEntity nextPending() {
        return repo.findNextPending(JobStatus.PENDING, PageRequest.of(0, 1))
                .stream().findFirst().orElse(null);
    }
}
