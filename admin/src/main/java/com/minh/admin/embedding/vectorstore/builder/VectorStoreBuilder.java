package com.minh.admin.embedding.vectorstore.builder;

import com.minh.admin.embedding.vectorstore.VectorStoreType;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;

public interface VectorStoreBuilder {
    boolean supports(VectorStoreType type);
    VectorStore build(EmbeddingModel embeddingModel);
}
