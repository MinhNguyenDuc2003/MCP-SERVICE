package com.minh.admin.service;

import com.minh.admin.data.entity.KnowledgeChunkEntity;
import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.admin.dto.response.KnowledgeChunkResponseDto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface KnowledgeChunkService {

    KnowledgeChunkEntity createChunkAndEnqueueEmbedding(UUID agentId, UUID knowledgeId,
                                                         String content, Map<String, Object> metadata,
                                                         int chunkOrder);

    KnowledgeChunkVo updateChunk(UUID agentId, UUID knowledgeId, UUID chunkId,
                                  String newContent, Map<String, Object> newMetadata);

    List<KnowledgeChunkVo> getByKnowledge(UUID agentId, UUID knowledgeId);

    long countByKnowledge(UUID agentId, UUID knowledgeId);

    int getNextChunkOrderForKnowledge(UUID agentId, UUID knowledgeId);

    List<KnowledgeChunkResponseDto> searchSimilarChunks(UUID agentId, UUID knowledgeId,
                                                         String query, int topK);

    void deleteAllChunks(UUID agentId, UUID knowledgeId);
}
