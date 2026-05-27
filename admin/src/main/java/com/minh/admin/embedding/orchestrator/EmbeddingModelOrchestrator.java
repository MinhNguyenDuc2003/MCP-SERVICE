package com.minh.admin.embedding.orchestrator;

import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.admin.embedding.handlers.EmbeddingModelHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingModelOrchestrator {

    private final List<EmbeddingModelHandler> handlers;

    public EmbeddingModel createEmbeddingModel(EmbeddingModelConfig config) {
        log.info("EmbeddingModelConfig → providerType={}, model={}", config.getProviderType(), config.getModel());

        EmbeddingModelHandler handler = handlers.stream()
                .filter(h -> h.supports(config.getProviderType()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No embedding handler for provider: " + config.getProviderType()));

        log.info("Selected handler = {}", handler.getClass().getSimpleName());
        return handler.createEmbeddingModel(config);
    }
}
