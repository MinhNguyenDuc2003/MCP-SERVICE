package com.minh.admin.embedding.config;

import com.minh.admin.configuration.properties.EmbeddingProperties;
import com.minh.enumeration.ProviderType;
import lombok.Getter;

@Getter
public class EmbeddingModelConfig {

    private final ProviderType providerType;
    private final String model;

    public EmbeddingModelConfig(ProviderType providerType, String model) {
        this.providerType = providerType;
        this.model = model;
    }

    public static EmbeddingModelConfig fromEmbeddingProperties(EmbeddingProperties props) {
        return new EmbeddingModelConfig(props.getProvider(), props.getModel());
    }
}
