package com.minh.admin.service.impl;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.data.repository.EmbeddingJobRepository;
import com.minh.enumeration.JobStatus;
import com.minh.enumeration.KnowledgeStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeReadinessServiceImpl implements com.minh.admin.service.KnowledgeReadinessService {

    private final EmbeddingJobRepository embeddingJobRepository;
    private final AgentKnowledgeRepository agentKnowledgeRepository;

    @Override
    @Transactional
    public void refreshReadiness(UUID knowledgeId) {
        AgentKnowledgeEntity knowledge = agentKnowledgeRepository.findById(knowledgeId)
                .orElse(null);
        if (knowledge == null) return;

        long total = embeddingJobRepository.countByAgentKnowledgeId(knowledgeId);
        long done = embeddingJobRepository.countByAgentKnowledgeIdAndStatus(knowledgeId, JobStatus.SUCCESS);
        long failed = embeddingJobRepository.countByAgentKnowledgeIdAndStatus(knowledgeId, JobStatus.FAILED);
        long unfinished = total - done - failed;

        if (unfinished > 0) {
            knowledge.setStatus(KnowledgeStatus.EMBEDDING_PENDING);
            knowledge.setErrorMessage(null);
            log.debug("Knowledge {} still has {} unfinished embedding jobs", knowledgeId, unfinished);
        } else if (failed > 0) {
            knowledge.setStatus(KnowledgeStatus.FAILED);
            knowledge.setErrorMessage("Some embedding jobs failed (" + failed + ")");
            log.warn("Knowledge {} marked FAILED ({} failed)", knowledgeId, failed);
        } else {
            knowledge.setStatus(KnowledgeStatus.READY);
            knowledge.setLastProcessedAt(LocalDateTime.now());
            knowledge.setErrorMessage(null);
            log.info("Knowledge {} marked READY ({} chunks embedded)", knowledgeId, total);
        }

        agentKnowledgeRepository.save(knowledge);
    }
}
