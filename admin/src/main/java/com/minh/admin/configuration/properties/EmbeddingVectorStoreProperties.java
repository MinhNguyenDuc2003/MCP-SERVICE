package com.minh.admin.configuration.properties;

import com.minh.admin.embedding.vectorstore.VectorStoreType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmbeddingVectorStoreProperties {
    private VectorStoreType type = VectorStoreType.PGVECTOR;
}
