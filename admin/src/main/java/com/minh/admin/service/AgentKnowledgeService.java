package com.minh.admin.service;

import com.minh.admin.data.vo.AgentKnowledgeVo;
import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.admin.model.filter.AgentKnowledgeFilter;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

public interface AgentKnowledgeService {

    Page<AgentKnowledgeVo> getPaging(AgentKnowledgeFilter filter);

    AgentKnowledgeVo getOne(UUID agentId, UUID knowledgeId);

    AgentKnowledgeVo importFile(UUID agentId, MultipartFile file, String name, Map<String, Object> metadata);

    AgentKnowledgeVo importUrl(UUID agentId, String url, String name);

    AgentKnowledgeVo importInline(UUID agentId, String content, String name);

    void delete(UUID agentId, UUID knowledgeId);

    Page<KnowledgeChunkVo> getChunks(UUID agentId, UUID knowledgeId, AgentKnowledgeFilter filter);
}
