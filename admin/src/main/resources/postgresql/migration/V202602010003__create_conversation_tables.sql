-- Conversation table
CREATE TABLE IF NOT EXISTS mcp_project.conversation (
    id               UUID      NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    title            TEXT,
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    version             INTEGER      NOT NULL DEFAULT 0,
    created_by          VARCHAR(36),
    updated_by          VARCHAR(36),
    created_datetime    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_conversation_created_by ON mcp_project.conversation (created_by);

-- ChatMessage table
CREATE TABLE IF NOT EXISTS mcp_project.chat_message (
    id               UUID        NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    conversation_id  UUID        NOT NULL REFERENCES mcp_project.conversation (id) ON DELETE CASCADE,
    type             VARCHAR(20) NOT NULL,
    content          TEXT        NOT NULL,
    reaction         VARCHAR(20) NOT NULL DEFAULT 'NONE',
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    version             INTEGER      NOT NULL DEFAULT 0,
    created_by          VARCHAR(36),
    updated_by          VARCHAR(36),
    created_datetime    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_chat_message_conversation ON mcp_project.chat_message (conversation_id);

-- ChatMessageMedia table
CREATE TABLE IF NOT EXISTS mcp_project.chat_message_media (
    id               UUID          NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    chat_message_id  UUID          NOT NULL REFERENCES mcp_project.chat_message (id) ON DELETE CASCADE,
    file_name        VARCHAR(255)  NOT NULL,
    file_size        BIGINT        NOT NULL,
    content_type     VARCHAR(255)  NOT NULL,
    data             BYTEA         NOT NULL
);

-- ConversationShare table
CREATE TABLE IF NOT EXISTS mcp_project.conversation_share (
    id                   UUID          NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    conversation_id      UUID          NOT NULL REFERENCES mcp_project.conversation (id) ON DELETE CASCADE,
    share_token          VARCHAR(255)  NOT NULL UNIQUE,
    is_expired           BOOLEAN       NOT NULL DEFAULT FALSE,
    expires_at           TIMESTAMP,
    shared_message_ids   JSONB,
    created_datetime     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_conversation_share_token ON mcp_project.conversation_share (share_token);
