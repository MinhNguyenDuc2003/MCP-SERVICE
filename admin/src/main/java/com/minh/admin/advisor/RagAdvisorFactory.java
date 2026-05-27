package com.minh.admin.advisor;

import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.enumeration.KnowledgeStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RagAdvisorFactory {

    private static final int TOP_K = 5;

    private final VectorStore vectorStore;
    private final AgentKnowledgeRepository agentKnowledgeRepository;

    public CallAdvisor create(UUID agentId) {
        return createRagAdvisorForAgent(agentId);
    }

    private CallAdvisor createRagAdvisorForAgent(UUID agentId) {
        List<String> knowledgeIds = agentKnowledgeRepository
                .findAllByAgentIdAndStatusAndDeletedAtIsNull(agentId, KnowledgeStatus.READY)
                .stream()
                .map(entity -> entity.getId().toString())
                .toList();

        if (knowledgeIds.isEmpty()) {
            return null;
        }

        Filter.Expression filterExpression = new Filter.Expression(
                Filter.ExpressionType.IN,
                new Filter.Key("knowledgeId"),
                new Filter.Value(knowledgeIds)
        );

        VectorStoreDocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(TOP_K)
                .filterExpression(filterExpression)
                .build();

        ContextualQueryAugmenter queryAugmenter = ContextualQueryAugmenter.builder()
                .allowEmptyContext(true)
                .build();

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(documentRetriever)
                .queryAugmenter(queryAugmenter)
                .build();
    }
}
