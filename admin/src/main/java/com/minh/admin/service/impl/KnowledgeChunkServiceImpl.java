package com.minh.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.admin.data.entity.KnowledgeChunkEntity;
import com.minh.admin.data.mapper.KnowledgeChunkMapper;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.data.repository.EmbeddingJobRepository;
import com.minh.admin.data.repository.KnowledgeChunkRepository;
import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.admin.dto.response.KnowledgeChunkResponseDto;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeChunkServiceImpl implements com.minh.admin.service.KnowledgeChunkService {

    private final KnowledgeChunkRepository chunkRepository;
    private final EmbeddingJobRepository embeddingJobRepository;
    private final AgentKnowledgeRepository knowledgeRepository;
    private final KnowledgeChunkMapper chunkMapper;
    private final ObjectMapper objectMapper;
    private final VectorStore vectorStore;

    @Override
    @Transactional
    public KnowledgeChunkEntity createChunkAndEnqueueEmbedding(UUID agentId, UUID knowledgeId,
                                                               String content, Map<String, Object> metadata,
                                                               int chunkOrder) {
        KnowledgeChunkEntity chunk = new KnowledgeChunkEntity();
        chunk.setKnowledgeId(knowledgeId);
        chunk.setChunkOrder(chunkOrder);
        chunk.setContent(content);
        chunk.setMetadata(serializeMetadata(metadata));

        chunk = chunkRepository.save(chunk);

        enqueueEmbeddingJob(agentId, knowledgeId, chunk.getId());

        return chunk;
    }

    @Override
    @Transactional
    public KnowledgeChunkVo updateChunk(UUID agentId, UUID knowledgeId, UUID chunkId,
                                        String newContent, Map<String, Object> newMetadata) {
        KnowledgeChunkEntity chunk = chunkRepository.findById(chunkId)
                .orElseThrow(() -> new EntityNotFoundException("Chunk not found: " + chunkId));

        if (!knowledgeId.equals(chunk.getKnowledgeId())) {
            throw new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND);
        }
        knowledgeRepository.findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));

        chunk.setContent(newContent);
        chunk.setMetadata(serializeMetadata(newMetadata));
        KnowledgeChunkEntity saved = chunkRepository.save(chunk);

        enqueueEmbeddingJob(agentId, knowledgeId, saved.getId());

        return chunkMapper.entityToVo(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KnowledgeChunkVo> getByKnowledge(UUID agentId, UUID knowledgeId) {
        knowledgeRepository.findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));
        return chunkMapper.entitiesToVos(
                chunkRepository.findAllByKnowledgeIdOrderByChunkOrderAsc(knowledgeId));
    }

    @Override
    @Transactional(readOnly = true)
    public long countByKnowledge(UUID agentId, UUID knowledgeId) {
        knowledgeRepository.findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));
        return chunkRepository.countByKnowledgeId(knowledgeId);
    }

    @Override
    @Transactional(readOnly = true)
    public int getNextChunkOrderForKnowledge(UUID agentId, UUID knowledgeId) {
        Integer max = chunkRepository.findMaxChunkOrderByKnowledgeId(knowledgeId);
        return (max != null ? max : 0) + 1;
    }

    @Override
    @Transactional
    public void deleteAllChunks(UUID agentId, UUID knowledgeId) {
        List<EmbeddingJobEntity> jobs = embeddingJobRepository.findAllByAgentKnowledgeId(knowledgeId);
        if (!jobs.isEmpty()) {
            embeddingJobRepository.deleteAll(jobs);
        }
        chunkRepository.deleteAllByKnowledgeId(knowledgeId);
        log.debug("Deleted all chunks and embedding jobs for knowledge {}", knowledgeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KnowledgeChunkResponseDto> searchSimilarChunks(UUID agentId, UUID knowledgeId, String query, int topK) {
        knowledgeRepository.findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));

        Set<String> activeKnowledgeIds = knowledgeRepository.findAllActiveKnowledgeIdsByAgentId(agentId)
                .stream().map(UUID::toString).collect(Collectors.toSet());

        if (activeKnowledgeIds.isEmpty()) return List.of();

        List<org.springframework.ai.document.Document> results = vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(topK * 3).build()
        );

        return results.stream()
                .filter(doc -> {
                    Object kidMeta = doc.getMetadata().get("knowledgeId");
                    if (kidMeta == null) return false;
                    String kidStr = kidMeta.toString();
                    return activeKnowledgeIds.contains(kidStr) && knowledgeId.toString().equals(kidStr);
                })
                .limit(topK)
                .map(KnowledgeChunkResponseDto::fromDocument)
                .collect(Collectors.toList());
    }

    // ---- Private helpers ----

    private void enqueueEmbeddingJob(UUID agentId, UUID knowledgeId, UUID chunkId) {
        EmbeddingJobEntity job = new EmbeddingJobEntity();
        job.setAgentId(agentId);
        job.setAgentKnowledgeId(knowledgeId);
        job.setChunkId(chunkId);
        embeddingJobRepository.save(job);
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) return "{}";
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            log.warn("Failed to serialize chunk metadata: {}", e.getMessage());
            return "{}";
        }
    }
}
