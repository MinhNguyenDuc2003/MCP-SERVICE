-- TokenUsageLog table
CREATE TABLE IF NOT EXISTS mcp_project.token_usage_log (
    id               UUID         NOT NULL PRIMARY KEY,
    user_id          VARCHAR(36),
    agent_id         UUID         NOT NULL REFERENCES mcp_project.agent (id),
    organization_id  UUID,
    provider         VARCHAR(32)  NOT NULL,
    model            VARCHAR(128) NOT NULL,
    operation        VARCHAR(30)  NOT NULL,
    tool_name        VARCHAR(128),
    prompt_tokens    BIGINT       NOT NULL DEFAULT 0,
    completion_tokens BIGINT      NOT NULL DEFAULT 0,
    total_tokens     BIGINT       NOT NULL DEFAULT 0,
    correlation_id   VARCHAR(128),
    conversation_id  UUID,
    message_id       UUID,
    job_id           UUID,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usage_date       DATE         GENERATED ALWAYS AS (created_at::date) STORED,
    CONSTRAINT ck_total_tokens CHECK (total_tokens = prompt_tokens + completion_tokens),
    CONSTRAINT uq_correlation_operation UNIQUE (correlation_id, operation)
);

CREATE INDEX IF NOT EXISTS idx_token_usage_log_user_date ON mcp_project.token_usage_log (user_id, usage_date);
CREATE INDEX IF NOT EXISTS idx_token_usage_log_agent_date ON mcp_project.token_usage_log (agent_id, usage_date);

-- UserTokenQuota table
CREATE TABLE IF NOT EXISTS mcp_project.user_token_quota (
    id          UUID        NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id     VARCHAR(36) NOT NULL UNIQUE,
    daily_limit BIGINT      NOT NULL CHECK (daily_limit > 0)
);

-- TokenUsageDaily pre-aggregated table
CREATE TABLE IF NOT EXISTS mcp_project.token_usage_daily (
    usage_date         DATE         NOT NULL,
    agent_id           UUID         NOT NULL,
    user_id            VARCHAR(36)  NOT NULL DEFAULT '',
    provider           VARCHAR(32)  NOT NULL,
    model              VARCHAR(100) NOT NULL,
    operation          VARCHAR(50)  NOT NULL,
    prompt_tokens      BIGINT       NOT NULL DEFAULT 0,
    completion_tokens  BIGINT       NOT NULL DEFAULT 0,
    total_tokens       BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT ck_daily_total_tokens CHECK (total_tokens = prompt_tokens + completion_tokens),
    CONSTRAINT pk_token_usage_daily PRIMARY KEY (usage_date, agent_id, user_id, provider, operation, model)
);

-- UsageAggregationState singleton table
CREATE TABLE IF NOT EXISTS mcp_project.usage_aggregation_state (
    id                  SMALLINT  NOT NULL PRIMARY KEY,
    last_processed_date DATE      NOT NULL,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_aggregation_state_singleton CHECK (id = 1)
);

INSERT INTO mcp_project.usage_aggregation_state (id, last_processed_date)
VALUES (1, CURRENT_DATE - 1)
ON CONFLICT (id) DO NOTHING;
