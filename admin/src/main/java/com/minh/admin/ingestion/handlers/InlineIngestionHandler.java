package com.minh.admin.ingestion.handlers;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.ingestion.orchestrator.IngestionHandler;
import com.minh.enumeration.KnowledgeSourceType;
import org.springframework.stereotype.Service;

@Service
public class InlineIngestionHandler implements IngestionHandler {

    @Override
    public boolean supports(KnowledgeSourceType type) {
        return type == KnowledgeSourceType.INLINE;
    }

    @Override
    public void ingest(AgentKnowledgeEntity entity) {
        // TODO: implement inline text ingestion
    }
}
