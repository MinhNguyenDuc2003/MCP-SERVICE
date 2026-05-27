package com.minh.admin.service.impl;

import com.minh.admin.chunking.DocumentChunker;
import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.service.KnowledgeChunkService;
import com.minh.admin.storage.core.ObjectStorage;
import com.minh.enumeration.KnowledgeSourceType;
import com.minh.enumeration.KnowledgeStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeImportServiceImpl implements com.minh.admin.service.KnowledgeImportService {

    private final AgentKnowledgeRepository knowledgeRepository;
    private final DocumentChunker documentChunker;
    private final KnowledgeChunkService knowledgeChunkService;
    private final ObjectStorage objectStorage;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int performImport(UUID agentId, UUID knowledgeId) {
        AgentKnowledgeEntity knowledge = knowledgeRepository
                .findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Knowledge not found: " + knowledgeId + " for agent: " + agentId));

        if (knowledge.getSourceType() != KnowledgeSourceType.FILE) {
            throw new IllegalArgumentException("performImport only supports FILE knowledge, got: "
                    + knowledge.getSourceType());
        }

        String storageKey = knowledge.getStorageKey();
        if (storageKey == null || storageKey.isBlank()) {
            throw new IllegalStateException("Knowledge " + knowledgeId + " has no storage key");
        }

        if (!objectStorage.exists(storageKey)) {
            throw new IllegalStateException("Stored file not found for knowledge " + knowledgeId);
        }

        log.info("Importing FILE for agent={}, knowledge={}, name={}, storageKey={}",
                agentId, knowledgeId, knowledge.getName(), storageKey);

        List<Document> chunks;
        try (InputStream input = objectStorage.load(storageKey)) {
            chunks = documentChunker.chunk(input, knowledge.getOriginalFileName(),
                    knowledge.getFileSizeBytes(), null);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file from storage for knowledge " + knowledgeId, e);
        }

        if (chunks.isEmpty()) {
            throw new IllegalStateException(
                    "File contains no readable text: " + knowledge.getOriginalFileName());
        }

        int order = knowledgeChunkService.getNextChunkOrderForKnowledge(agentId, knowledgeId);

        for (Document doc : chunks) {
            Map<String, Object> enrichedMetadata = new HashMap<>(doc.getMetadata());
            enrichedMetadata.put("knowledgeName", knowledge.getName());
            enrichedMetadata.put("originalFileName", knowledge.getOriginalFileName());
            enrichedMetadata.put("importTimestamp", System.currentTimeMillis());

            knowledgeChunkService.createChunkAndEnqueueEmbedding(
                    agentId, knowledgeId,
                    doc.getText() != null ? doc.getText() : "",
                    enrichedMetadata,
                    order++
            );
        }

        knowledge.setStatus(KnowledgeStatus.EMBEDDING_PENDING);
        knowledge.setErrorMessage(null);
        knowledgeRepository.save(knowledge);

        log.info("Finished FILE import: agent={}, knowledge={}, chunksCreated={}",
                agentId, knowledgeId, chunks.size());

        return chunks.size();
    }
}
