package com.minh.admin.embedding.runtime;

import com.minh.admin.configuration.properties.EmbeddingProperties;
import com.minh.admin.embedding.accounting.EmbeddingAccountingFacade;
import com.minh.admin.embedding.accounting.EmbeddingRateLimiter;
import com.minh.admin.embedding.accounting.EmbeddingTierResolver;
import com.minh.admin.embedding.accounting.EmbeddingTierResolver.TierResolution;
import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.admin.embedding.orchestrator.EmbeddingModelOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingModelOrchestrator embeddingModelOrchestrator;
    private final EmbeddingProperties embeddingProps;
    private final EmbeddingTierResolver tierResolver;
    private final EmbeddingRateLimiter rateLimiter;
    private final EmbeddingAccountingFacade tokenTracker;

    private volatile EmbeddingModel rawModel;

    public EmbeddingModel embeddingModel() {
        if (rawModel == null) {
            synchronized (this) {
                if (rawModel == null) {
                    rawModel = embeddingModelOrchestrator.createEmbeddingModel(
                            EmbeddingModelConfig.fromEmbeddingProperties(embeddingProps));
                }
            }
        }
        return rawModel;
    }

    public float[] embed(UUID agentId, String text, String correlationId) {
        TierResolution resolution = tierResolver.resolve(agentId);
        float[] result = rateLimiter.apply(agentId, resolution.tier(), resolution.config(),
                () -> embeddingModel().embed(text));
        tokenTracker.record(agentId, embeddingProps.getModel(), text, correlationId);
        return result;
    }

    public List<float[]> embedBatch(UUID agentId, List<String> texts, String correlationId) {
        TierResolution resolution = tierResolver.resolve(agentId);
        List<float[]> result = rateLimiter.apply(agentId, resolution.tier(), resolution.config(),
                () -> embeddingModel().embed(texts));
        tokenTracker.record(agentId, embeddingProps.getModel(), texts, correlationId);
        return result;
    }
}
