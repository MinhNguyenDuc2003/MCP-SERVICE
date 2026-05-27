package com.minh.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minh.admin.component.KnowledgeNameGenerator;
import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.mapper.AgentKnowledgeMapper;
import com.minh.admin.data.mapper.KnowledgeChunkMapper;
import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.repository.KnowledgeChunkRepository;
import com.minh.admin.data.vo.AgentKnowledgeVo;
import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.admin.dto.request.AgentKnowledgeRequestDto;
import com.minh.admin.ingestion.orchestrator.IngestionLifecycleService;
import com.minh.admin.model.filter.AgentKnowledgeFilter;
import com.minh.admin.service.AgentKnowledgeService;
import com.minh.admin.storage.core.ObjectStorage;
import com.minh.admin.storage.facade.SecureObjectStorage;
import com.minh.admin.storage.facade.StoredFileMetadata;
import com.minh.constants.CoreMessageCode;
import com.minh.enumeration.KnowledgeSourceType;
import com.minh.enumeration.KnowledgeStatus;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AgentKnowledgeServiceImpl extends BaseService implements AgentKnowledgeService {

    private final AgentRepository agentRepository;
    private final AgentKnowledgeRepository knowledgeRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final AgentKnowledgeMapper knowledgeMapper;
    private final KnowledgeChunkMapper chunkMapper;
    private final ObjectStorage objectStorage;
    private final SecureObjectStorage secureObjectStorage;
    private final KnowledgeNameGenerator knowledgeNameGenerator;
    private final IngestionLifecycleService ingestionLifecycleService;
    private final ObjectMapper objectMapper;

    // ---- AgentKnowledgeService interface methods ----

    @Override
    public Page<AgentKnowledgeVo> getPaging(AgentKnowledgeFilter filter) {
        return knowledgeRepository
                .getPaging(filter.getPageable(), filter.getAgentId(), filter.getSearch())
                .map(e -> {
                    AgentKnowledgeVo vo = knowledgeMapper.entityToVo(e);
                    vo.setChunkCount(chunkRepository.countByKnowledgeId(e.getId()));
                    return vo;
                });
    }

    @Override
    public AgentKnowledgeVo getOne(UUID agentId, UUID knowledgeId) {
        AgentKnowledgeEntity entity = knowledgeRepository
                .findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));
        AgentKnowledgeVo vo = knowledgeMapper.entityToVo(entity);
        vo.setChunkCount(chunkRepository.countByKnowledgeId(knowledgeId));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentKnowledgeVo importFile(UUID agentId, MultipartFile file, String name, Map<String, Object> metadata) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));

        String originalFileName = file.getOriginalFilename();
        String knowledgeName = knowledgeNameGenerator.generateForFile(agentId,
                name != null ? name : originalFileName);
        String storageKey = generateStorageKey(agentId);

        StoredFileMetadata stored;
        try {
            stored = secureObjectStorage.store(storageKey, file);
        } catch (IOException e) {
            log.error("Failed to store file for knowledge: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store file to storage: " + e.getMessage(), e);
        }

        AgentKnowledgeEntity entity = new AgentKnowledgeEntity();
        entity.setAgentId(agentId);
        entity.setName(knowledgeName);
        entity.setSourceType(KnowledgeSourceType.FILE);
        entity.setOriginalFileName(originalFileName);
        entity.setStorageKey(storageKey);
        entity.setChecksumSha256(stored.checksumSha256());
        entity.setFileSizeBytes(stored.fileSizeBytes());
        entity.setMetadata(serializeMetadata(metadata));
        entity.setStatus(KnowledgeStatus.PENDING);

        AgentKnowledgeEntity saved = knowledgeRepository.save(entity);
        scheduleIngestionAfterCommit(agentId, saved.getId());
        return knowledgeMapper.entityToVo(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentKnowledgeVo importUrl(UUID agentId, String url, String name) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        if (knowledgeRepository.existsByAgentIdAndSourceUriAndDeletedAtIsNull(agentId, url)) {
            throw new BusinessException(CoreMessageCode.KNOWLEDGE_SOURCE_URI_DUPLICATE);
        }
        AgentKnowledgeEntity entity = new AgentKnowledgeEntity();
        entity.setAgentId(agentId);
        entity.setName(name != null ? name : url);
        entity.setSourceType(KnowledgeSourceType.WEB_URL);
        entity.setSourceUri(url);
        entity.setStatus(KnowledgeStatus.PENDING);
        AgentKnowledgeEntity saved = knowledgeRepository.save(entity);
        scheduleIngestionAfterCommit(agentId, saved.getId());
        return knowledgeMapper.entityToVo(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentKnowledgeVo importInline(UUID agentId, String content, String name) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        AgentKnowledgeEntity entity = new AgentKnowledgeEntity();
        entity.setAgentId(agentId);
        entity.setName(name != null ? name : "inline-" + System.currentTimeMillis());
        entity.setSourceType(KnowledgeSourceType.INLINE);
        entity.setSourceUri(null);
        entity.setStatus(KnowledgeStatus.PENDING);
        AgentKnowledgeEntity saved = knowledgeRepository.save(entity);
        scheduleIngestionAfterCommit(agentId, saved.getId());
        return knowledgeMapper.entityToVo(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(UUID agentId, UUID knowledgeId) {
        AgentKnowledgeEntity entity = knowledgeRepository
                .findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActive(false);
        knowledgeRepository.save(entity);
        if (entity.getStorageKey() != null) {
            try {
                objectStorage.delete(entity.getStorageKey());
            } catch (IOException e) {
                log.warn("Failed to delete storage key {}: {}", entity.getStorageKey(), e.getMessage());
            }
        }
    }

    @Override
    public Page<KnowledgeChunkVo> getChunks(UUID agentId, UUID knowledgeId, AgentKnowledgeFilter filter) {
        knowledgeRepository.findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));
        return chunkRepository.findAllByKnowledgeId(knowledgeId, filter.getPageable())
                .map(chunkMapper::entityToVo);
    }

    // ---- Methods ported from AgentKnowledgeService.kt ----

    @Transactional(readOnly = true)
    public List<AgentKnowledgeVo> getByAgent(UUID agentId) {
        return knowledgeMapper.entitiesToVos(
                knowledgeRepository.findAllByAgentIdAndDeletedAtIsNull(agentId));
    }

    @Transactional(readOnly = true)
    public AgentKnowledgeVo getOneForAgent(UUID agentId, UUID knowledgeId) {
        AgentKnowledgeEntity entity = knowledgeRepository
                .findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));
        return knowledgeMapper.entityToVo(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public AgentKnowledgeVo create(UUID agentId, AgentKnowledgeRequestDto request) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));

        String name = knowledgeNameGenerator.generate(agentId, request);

        AgentKnowledgeEntity entity = new AgentKnowledgeEntity();
        entity.setAgentId(agentId);
        entity.setName(name);
        entity.setSourceType(request.getSourceType());
        entity.setSourceUri(request.getSourceUri());
        entity.setMetadata(serializeMetadata(request.getMetadata()));
        entity.setStatus(KnowledgeStatus.PENDING);

        AgentKnowledgeEntity saved = knowledgeRepository.save(entity);
        scheduleIngestionAfterCommit(agentId, saved.getId());
        return knowledgeMapper.entityToVo(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public AgentKnowledgeVo createFileKnowledge(UUID agentId, String originalFileName,
                                                  Map<String, Object> metadata, MultipartFile file) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));

        String name = knowledgeNameGenerator.generateForFile(agentId, originalFileName);
        String storageKey = generateStorageKey(agentId);

        StoredFileMetadata stored;
        try {
            stored = secureObjectStorage.store(storageKey, file);
        } catch (IOException e) {
            log.error("Failed to store file knowledge: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store file to storage: " + e.getMessage(), e);
        }

        AgentKnowledgeEntity entity = new AgentKnowledgeEntity();
        entity.setAgentId(agentId);
        entity.setName(name);
        entity.setSourceType(KnowledgeSourceType.FILE);
        entity.setOriginalFileName(originalFileName);
        entity.setStorageKey(storageKey);
        entity.setChecksumSha256(stored.checksumSha256());
        entity.setFileSizeBytes(stored.fileSizeBytes());
        entity.setMetadata(serializeMetadata(metadata));
        entity.setStatus(KnowledgeStatus.PENDING);

        AgentKnowledgeEntity saved = knowledgeRepository.save(entity);
        scheduleIngestionAfterCommit(agentId, saved.getId());
        return knowledgeMapper.entityToVo(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public AgentKnowledgeVo update(UUID agentId, UUID knowledgeId, AgentKnowledgeRequestDto request) {
        AgentKnowledgeEntity existing = knowledgeRepository
                .findByIdAndAgentIdAndDeletedAtIsNull(knowledgeId, agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.KNOWLEDGE_NOT_FOUND));

        String newMetadataJson = serializeMetadata(request.getMetadata());
        boolean sourceChanged = existing.getSourceType() != request.getSourceType()
                || !Objects.equals(existing.getSourceUri(), request.getSourceUri())
                || !Objects.equals(existing.getMetadata(), newMetadataJson);

        existing.setSourceType(request.getSourceType());
        existing.setSourceUri(request.getSourceUri());
        existing.setMetadata(newMetadataJson);

        if (sourceChanged) {
            existing.setStatus(KnowledgeStatus.PENDING);
            existing.setErrorMessage(null);
            existing.setLastProcessedAt(null);
        }

        AgentKnowledgeEntity saved = knowledgeRepository.save(existing);

        if (sourceChanged) {
            scheduleIngestionAfterCommit(agentId, saved.getId());
        }

        return knowledgeMapper.entityToVo(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void softDelete(UUID agentId, UUID knowledgeId) {
        delete(agentId, knowledgeId);
    }

    // ---- Private helpers ----

    private String generateStorageKey(UUID agentId) {
        return "agents/" + agentId + "/knowledge/" + UUID.randomUUID() + "/original";
    }

    private void scheduleIngestionAfterCommit(UUID agentId, UUID knowledgeId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                ingestionLifecycleService.triggerIngestionAsync(agentId, knowledgeId);
            }
        });
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            log.warn("Failed to serialize metadata: {}", e.getMessage());
            return null;
        }
    }
}
