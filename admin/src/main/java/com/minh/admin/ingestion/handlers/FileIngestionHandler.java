package com.minh.admin.ingestion.handlers;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.ingestion.orchestrator.IngestionHandler;
import com.minh.admin.service.KnowledgeImportService;
import com.minh.enumeration.KnowledgeSourceType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FileIngestionHandler implements IngestionHandler {

    private final KnowledgeImportService knowledgeImportService;

    @Override
    public boolean supports(KnowledgeSourceType type) {
        return type == KnowledgeSourceType.FILE;
    }

    @Override
    public void ingest(AgentKnowledgeEntity entity) {
        knowledgeImportService.performImport(entity.getAgentId(), entity.getId());
    }
}
