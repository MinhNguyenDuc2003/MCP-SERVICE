-- Agent table
CREATE TABLE IF NOT EXISTS mcp_project.agent (
    id               UUID                     NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name             VARCHAR(100)             NOT NULL,
    description      TEXT,
    avatar           TEXT,
    provider         VARCHAR(30)              NOT NULL,
    base_url         VARCHAR(150),
    api_key          VARCHAR(200),
    chat_completions_path VARCHAR(50),
    model            VARCHAR(100)             NOT NULL,
    temperature      NUMERIC(3, 2)            NOT NULL DEFAULT 0.70,
    max_tokens       INTEGER                  NOT NULL DEFAULT 2048,
    top_p            NUMERIC(3, 2)            NOT NULL DEFAULT 1.00,
    frequency_penalty NUMERIC(3, 2)           NOT NULL DEFAULT 0.00,
    presence_penalty  NUMERIC(3, 2)           NOT NULL DEFAULT 0.00,
    settings         JSONB,
    active           BOOLEAN                  NOT NULL DEFAULT TRUE,
    agent_version          INTEGER                  NOT NULL DEFAULT 0,
    version          INTEGER                  NOT NULL DEFAULT 0,
    created_by       VARCHAR(36),
    updated_by       VARCHAR(36),
    created_datetime TIMESTAMP                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at       TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_agent_name_active
    ON mcp_project.agent (LOWER(name))
    WHERE deleted_at IS NULL;

-- Tool table
CREATE TABLE IF NOT EXISTS mcp_project.tool (
    id               UUID                     NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name             VARCHAR(100)             NOT NULL,
    type             VARCHAR(50)              NOT NULL DEFAULT 'MCP',
    description      TEXT,
    definition       JSONB,
    base_url         VARCHAR(200),
    connection_config JSONB,
    active           BOOLEAN                  NOT NULL DEFAULT TRUE,
    version          INTEGER                  NOT NULL DEFAULT 0,
    created_by       VARCHAR(36),
    updated_by       VARCHAR(36),
    created_datetime TIMESTAMP                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at       TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_tool_name_active
    ON mcp_project.tool (LOWER(name))
    WHERE deleted_at IS NULL;

-- AgentTool junction table
CREATE TABLE IF NOT EXISTS mcp_project.agent_tool (
    id               UUID                     NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    agent_id         UUID                     NOT NULL REFERENCES mcp_project.agent (id) ON DELETE CASCADE,
    tool_id          UUID                     NOT NULL REFERENCES mcp_project.tool (id) ON DELETE CASCADE,
    config           JSONB,
    active           BOOLEAN                  NOT NULL DEFAULT TRUE,
    version          INTEGER                  NOT NULL DEFAULT 0,
    created_by       VARCHAR(36),
    updated_by       VARCHAR(36),
    created_datetime TIMESTAMP                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_agent_tool UNIQUE (agent_id, tool_id)
);
