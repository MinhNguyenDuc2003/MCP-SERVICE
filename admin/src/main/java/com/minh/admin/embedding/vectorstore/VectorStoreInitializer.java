package com.minh.admin.embedding.vectorstore;

import com.minh.admin.configuration.properties.EmbeddingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class VectorStoreInitializer implements SmartInitializingSingleton {

    private final VectorStoreBackend backend;
    private final EmbeddingProperties embeddingProps;

    @Override
    public void afterSingletonsInstantiated() {
        log.info("Initializing vector store backend: {}", backend.getType());
        backend.initialize();
        backend.verifyDimension(embeddingProps.getDimension());
        log.info("Vector store backend '{}' ready", backend.getType());
    }
}
