-- AgentKnowledge table
CREATE TABLE IF NOT EXISTS mcp_project.agent_knowledge (
    id                  UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    agent_id            UUID         NOT NULL REFERENCES mcp_project.agent (id) ON DELETE CASCADE,
    name                VARCHAR(120) NOT NULL,
    source_type         VARCHAR(30)  NOT NULL,
    source_uri          TEXT,
    original_file_name  TEXT,
    storage_key         TEXT,
    checksum_sha256     CHAR(64),
    file_size_bytes     BIGINT,
    metadata            JSONB,
    status              VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    last_processed_at   TIMESTAMP,
    error_message       TEXT,
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    version             INTEGER      NOT NULL DEFAULT 0,
    created_by          VARCHAR(36),
    updated_by          VARCHAR(36),
    created_datetime    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at          TIMESTAMP,
    CONSTRAINT uq_agent_knowledge_storage_key UNIQUE (storage_key)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_agent_knowledge_source_uri
    ON mcp_project.agent_knowledge (agent_id, source_uri)
    WHERE deleted_at IS NULL AND source_uri IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_agent_knowledge_checksum
    ON mcp_project.agent_knowledge (agent_id, checksum_sha256)
    WHERE deleted_at IS NULL AND checksum_sha256 IS NOT NULL;

-- KnowledgeChunk table
CREATE TABLE IF NOT EXISTS mcp_project.knowledge_chunk (
    id            UUID    NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    knowledge_id  UUID    NOT NULL REFERENCES mcp_project.agent_knowledge (id) ON DELETE CASCADE,
    chunk_order   INTEGER NOT NULL,
    content       TEXT    NOT NULL,
    metadata      JSONB,
    CONSTRAINT uq_chunk_order UNIQUE (knowledge_id, chunk_order)
);

-- IngestionJob table
CREATE TABLE IF NOT EXISTS mcp_project.ingestion_job (
    id                   UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    agent_id             UUID         NOT NULL REFERENCES mcp_project.agent (id),
    agent_knowledge_id   UUID         NOT NULL REFERENCES mcp_project.agent_knowledge (id) ON DELETE CASCADE,
    status               VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    attempts             SMALLINT     NOT NULL DEFAULT 0,
    max_attempts         SMALLINT     NOT NULL DEFAULT 3,
    error_message        TEXT,
    started_at           TIMESTAMP,
    finished_at          TIMESTAMP,
    created_datetime     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- EmbeddingJob table
CREATE TABLE IF NOT EXISTS mcp_project.embedding_job (
    id                   UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    agent_id             UUID         NOT NULL REFERENCES mcp_project.agent (id),
    agent_knowledge_id   UUID         NOT NULL REFERENCES mcp_project.agent_knowledge (id) ON DELETE CASCADE,
    chunk_id             UUID         NOT NULL REFERENCES mcp_project.knowledge_chunk (id) ON DELETE CASCADE,
    status               VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    attempts             SMALLINT     NOT NULL DEFAULT 0,
    max_attempts         SMALLINT     NOT NULL DEFAULT 3,
    error_message        TEXT,
    started_at           TIMESTAMP,
    finished_at          TIMESTAMP,
    next_attempt_at      TIMESTAMP,
    created_datetime     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- EmbeddingTierConfig table
CREATE TABLE IF NOT EXISTS mcp_project.embedding_tier_config (
    id                      SERIAL       PRIMARY KEY,
    tier_name               VARCHAR(50)  NOT NULL UNIQUE,
    max_calls_per_interval  INTEGER      NOT NULL,
    interval_seconds        INTEGER      NOT NULL,
    max_retries             INTEGER      NOT NULL,
    base_backoff_ms         INTEGER      NOT NULL,
    max_backoff_ms          INTEGER      NOT NULL
);
