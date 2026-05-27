package com.minh.admin.embedding.handlers;

import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.enumeration.ProviderType;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
public class UnsupportedEmbeddingModelHandler implements EmbeddingModelHandler {

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.BEDROCK || providerType == ProviderType.ANTHROPIC;
    }

    @Override
    public EmbeddingModel createEmbeddingModel(EmbeddingModelConfig config) {
        throw new UnsupportedOperationException(
                config.getProviderType() + " embedding is not yet supported.");
    }
}
