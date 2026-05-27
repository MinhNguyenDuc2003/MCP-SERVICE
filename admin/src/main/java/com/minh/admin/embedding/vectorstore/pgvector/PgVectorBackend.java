package com.minh.admin.embedding.vectorstore.pgvector;

import com.minh.admin.configuration.properties.EmbeddingProperties;
import com.minh.admin.embedding.vectorstore.VectorStoreBackend;
import com.minh.admin.embedding.vectorstore.VectorStoreType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "embedding.vector-store", name = "type",
        havingValue = "PGVECTOR", matchIfMissing = true)
public class PgVectorBackend implements VectorStoreBackend {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingProperties embeddingProps;

    public PgVectorBackend(@Qualifier("vectorJdbcTemplate") JdbcTemplate jdbcTemplate,
                           EmbeddingProperties embeddingProps) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingProps = embeddingProps;
    }

    @Override
    public VectorStoreType getType() {
        return VectorStoreType.PGVECTOR;
    }

    @Override
    public void initialize() {
        log.info("Initializing pgvector backend");
        ensureExtension();
        ensureTable();
        ensureIndex();
    }

    @Override
    public void verifyDimension(int expected) {
        int actual = readVectorDimension();
        if (actual == 0) {
            log.info("pgvector table '{}' is empty/uninitialized. Configured dimension is {}. Proceeding.",
                    PgVectorSchema.TABLE_NAME, expected);
        } else if (actual != expected) {
            throw new IllegalStateException(String.format(
                    "Vector store dimension mismatch: table=%s, configured=%d, database=%d. " +
                    "Bump VECTOR_TABLE_VERSION and restart.",
                    PgVectorSchema.TABLE_NAME, expected, actual));
        } else {
            log.info("pgvector table '{}' dimension verified: {}", PgVectorSchema.TABLE_NAME, actual);
        }
    }

    private void ensureExtension() {
        jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS vector");
    }

    private void ensureTable() {
        jdbcTemplate.execute(String.format("""
            CREATE TABLE IF NOT EXISTS %s (
                id UUID PRIMARY KEY,
                content TEXT,
                %s VECTOR(%d),
                metadata JSONB
            )
            """, PgVectorSchema.TABLE_NAME, PgVectorSchema.EMBEDDING_COLUMN,
                embeddingProps.getDimension()));
    }

    private void ensureIndex() {
        jdbcTemplate.execute(String.format("""
            CREATE INDEX IF NOT EXISTS idx_%s_embedding
            ON %s USING ivfflat (%s vector_cosine_ops)
            """, PgVectorSchema.TABLE_NAME, PgVectorSchema.TABLE_NAME,
                PgVectorSchema.EMBEDDING_COLUMN));
    }

    private int readVectorDimension() {
        Integer result = jdbcTemplate.queryForObject("""
            SELECT COALESCE(atttypmod, 0)
            FROM pg_attribute
            WHERE attrelid = '%s'::regclass
              AND attname = '%s'
              AND atttypmod > 0
            """.formatted(PgVectorSchema.TABLE_NAME, PgVectorSchema.EMBEDDING_COLUMN),
                Integer.class);
        return result != null ? result : 0;
    }
}
