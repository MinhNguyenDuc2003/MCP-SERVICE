package com.minh.admin.embedding.vectorstore;

public interface VectorStoreBackend {
    VectorStoreType getType();
    void initialize();
    void verifyDimension(int expected);
}
