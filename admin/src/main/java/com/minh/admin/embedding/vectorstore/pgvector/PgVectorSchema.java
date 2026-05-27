package com.minh.admin.embedding.vectorstore.pgvector;

public final class PgVectorSchema {
    public static final int VERSION = 1;
    public static final String TABLE_NAME = "vector_store_v" + VERSION;
    public static final String EMBEDDING_COLUMN = "embedding";

    private PgVectorSchema() {}
}
