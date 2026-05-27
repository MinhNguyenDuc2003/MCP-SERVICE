-- SystemSetting singleton table
CREATE TABLE IF NOT EXISTS mcp_project.system_setting (
    id                          UUID         NOT NULL PRIMARY KEY,
    site_name                   VARCHAR(255) NOT NULL DEFAULT 'NTG JVM Agent Chat UI',
    maximum_user                INTEGER      NOT NULL DEFAULT 1000,
    session_timeout             INTEGER      NOT NULL DEFAULT 3600,
    maximum_size_file_upload    INTEGER      NOT NULL DEFAULT 10,
    allowed_file_types          VARCHAR(255) NOT NULL DEFAULT 'jpg, jpeg, png, pdf, doc, docx, txt',
    maintenance_mode            BOOLEAN      NOT NULL DEFAULT FALSE,
    user_registration           BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verification          BOOLEAN      NOT NULL DEFAULT FALSE,
    version                     INTEGER      NOT NULL DEFAULT 0,
    created_by                  VARCHAR(36),
    updated_by                  VARCHAR(36),
    created_datetime            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_datetime            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_system_setting_singleton CHECK (id = '67078936-185a-43f7-b36c-03b3e7aff4f0'::uuid)
);

INSERT INTO mcp_project.system_setting (id, site_name, maximum_user)
VALUES ('67078936-185a-43f7-b36c-03b3e7aff4f0', 'NTG JVM Agent Chat UI', 1000)
ON CONFLICT (id) DO NOTHING;
