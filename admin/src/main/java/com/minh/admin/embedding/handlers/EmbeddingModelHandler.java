package com.minh.admin.embedding.handlers;

import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.enumeration.ProviderType;
import org.springframework.ai.embedding.EmbeddingModel;

public interface EmbeddingModelHandler {
    boolean supports(ProviderType providerType);
    EmbeddingModel createEmbeddingModel(EmbeddingModelConfig config);
}
