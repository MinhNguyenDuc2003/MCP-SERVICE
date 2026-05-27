package com.minh.admin.ingestion.orchestrator;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.ingestion.handlers.*;
import com.minh.enumeration.KnowledgeSourceType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IngestionOrchestrator {

    private final FileIngestionHandler fileHandler;
    private final WebUrlIngestionHandler webUrlHandler;
    private final SitemapIngestionHandler sitemapHandler;
    private final InlineIngestionHandler inlineHandler;
    private final DatabaseIngestionHandler databaseHandler;
    private final ApiIngestionHandler apiHandler;

    public void process(AgentKnowledgeEntity knowledge) {
        KnowledgeSourceType type = knowledge.getSourceType();
        switch (type) {
            case FILE -> fileHandler.ingest(knowledge);
            case WEB_URL -> webUrlHandler.ingest(knowledge);
            case SITEMAP -> sitemapHandler.ingest(knowledge);
            case INLINE -> inlineHandler.ingest(knowledge);
            case DATABASE -> databaseHandler.ingest(knowledge);
            case API -> apiHandler.ingest(knowledge);
        }
    }
}
