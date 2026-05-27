package com.minh.admin.ingestion.handlers;

import com.minh.admin.chunking.DocumentChunker;
import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.ingestion.orchestrator.IngestionHandler;
import com.minh.admin.ingestion.utils.ContentExtractor;
import com.minh.admin.ingestion.utils.WebPageFetcher;
import com.minh.admin.service.KnowledgeChunkService;
import com.minh.enumeration.KnowledgeSourceType;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WebUrlIngestionHandler implements IngestionHandler {

    private final WebPageFetcher webPageFetcher;
    private final DocumentChunker documentChunker;
    private final KnowledgeChunkService knowledgeChunkService;

    @Override
    public boolean supports(KnowledgeSourceType type) {
        return type == KnowledgeSourceType.WEB_URL;
    }

    @Override
    public void ingest(AgentKnowledgeEntity entity) {
        String url = entity.getSourceUri();
        if (url == null || url.isBlank())
            throw new IllegalStateException("WEB_URL knowledge missing source_uri");

        String html = webPageFetcher.fetch(url);
        String text = ContentExtractor.extractMainContent(html);

        Map<String, Object> baseMetadata = new HashMap<>();
        baseMetadata.put("sourceType", "WEB_URL");
        baseMetadata.put("url", url);

        List<Document> chunks = documentChunker.chunkText(text, baseMetadata);

        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            Map<String, Object> meta = new HashMap<>(baseMetadata);
            meta.putAll(chunk.getMetadata());
            knowledgeChunkService.createChunkAndEnqueueEmbedding(
                    entity.getAgentId(), entity.getId(),
                    chunk.getText() != null ? chunk.getText() : "",
                    meta, i + 1);
        }
    }
}
