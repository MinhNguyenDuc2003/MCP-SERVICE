package com.minh.admin.configuration;

import com.minh.admin.configuration.properties.EmbeddingProperties;
import com.minh.admin.embedding.runtime.EmbeddingService;
import com.minh.admin.embedding.vectorstore.VectorStoreType;
import com.minh.admin.embedding.vectorstore.builder.VectorStoreBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class VectorStoreConfig {

    private final List<VectorStoreBuilder> builders;
    private final EmbeddingProperties embeddingProps;
    private final EmbeddingService embeddingService;

    @Bean
    public VectorStore vectorStore() {
        VectorStoreType type = embeddingProps.getVectorStore().getType();
        return builders.stream()
                .filter(b -> b.supports(type))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No VectorStoreBuilder for type: " + type))
                .build(embeddingService.embeddingModel());
    }
}
