package com.minh.admin.embedding.vectorstore.builder;

import com.minh.admin.configuration.properties.EmbeddingProperties;
import com.minh.admin.embedding.vectorstore.VectorStoreType;
import com.minh.admin.embedding.vectorstore.pgvector.PgVectorSchema;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PgVectorStoreBuilder implements VectorStoreBuilder {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingProperties embeddingProps;

    public PgVectorStoreBuilder(@Qualifier("vectorJdbcTemplate") JdbcTemplate jdbcTemplate,
                                EmbeddingProperties embeddingProps) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingProps = embeddingProps;
    }

    @Override
    public boolean supports(VectorStoreType type) {
        return type == VectorStoreType.PGVECTOR;
    }

    @Override
    public VectorStore build(EmbeddingModel embeddingModel) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .schemaName("public")
                .vectorTableName(PgVectorSchema.TABLE_NAME)
                .dimensions(embeddingProps.getDimension())
                .build();
    }
}
