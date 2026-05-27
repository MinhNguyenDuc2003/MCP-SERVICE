CREATE SCHEMA IF NOT EXISTS mcp_project;

CREATE TABLE IF NOT EXISTS mcp_project.user_info (
    id               BIGSERIAL    PRIMARY KEY,
    username         VARCHAR(64)  NOT NULL UNIQUE,
    email            VARCHAR(255),
    password_hash    VARCHAR(255) NOT NULL,
    full_name        VARCHAR(255),
    cic              VARCHAR(255) UNIQUE,
    status           BOOLEAN      NOT NULL DEFAULT TRUE,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    version          BIGINT       NOT NULL DEFAULT 0,
    created_by       VARCHAR(36)  DEFAULT '',
    updated_by       VARCHAR(36)  DEFAULT '',
    created_datetime TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mcp_project.roles (
    id               BIGSERIAL    PRIMARY KEY,
    code             VARCHAR(64)  NOT NULL UNIQUE,
    name             VARCHAR(255) NOT NULL,
    description      TEXT,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    version          BIGINT       NOT NULL DEFAULT 0,
    created_by       VARCHAR(36)  DEFAULT '',
    updated_by       VARCHAR(36)  DEFAULT '',
    created_datetime TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mcp_project.permissions (
    id               BIGSERIAL    PRIMARY KEY,
    code             VARCHAR(128) NOT NULL UNIQUE,
    name             VARCHAR(255) NOT NULL,
    description      TEXT,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    version          BIGINT       NOT NULL DEFAULT 0,
    created_by       VARCHAR(36)  DEFAULT '',
    updated_by       VARCHAR(36)  DEFAULT '',
    created_datetime TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mcp_project.user_role (
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT    NOT NULL,
    role_id          BIGINT    NOT NULL,
    active           BOOLEAN   NOT NULL DEFAULT TRUE,
    version          BIGINT    NOT NULL DEFAULT 0,
    created_by       VARCHAR(36) DEFAULT '',
    updated_by       VARCHAR(36) DEFAULT '',
    created_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mcp_project.role_permission (
    id               BIGSERIAL PRIMARY KEY,
    role_id          BIGINT    NOT NULL,
    permission_id    BIGINT    NOT NULL,
    active           BOOLEAN   NOT NULL DEFAULT TRUE,
    version          BIGINT    NOT NULL DEFAULT 0,
    created_by       VARCHAR(36) DEFAULT '',
    updated_by       VARCHAR(36) DEFAULT '',
    created_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mcp_project.user_permission (
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT    NOT NULL,
    permission_id    BIGINT    NOT NULL,
    active           BOOLEAN   NOT NULL DEFAULT TRUE,
    version          BIGINT    NOT NULL DEFAULT 0,
    created_by       VARCHAR(36) DEFAULT '',
    updated_by       VARCHAR(36) DEFAULT '',
    created_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
