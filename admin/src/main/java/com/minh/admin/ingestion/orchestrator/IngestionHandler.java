package com.minh.admin.ingestion.orchestrator;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.enumeration.KnowledgeSourceType;

public interface IngestionHandler {
    boolean supports(KnowledgeSourceType type);
    void ingest(AgentKnowledgeEntity entity);
}
