-- ================================================================
-- ROLES
-- ================================================================
INSERT INTO mcp_project.roles (code, name, description) VALUES
    ('ADMIN', 'Administrator', 'Full system access'),
    ('USER',  'User',          'Standard user access')
ON CONFLICT (code) DO NOTHING;

-- ================================================================
-- PERMISSIONS
-- ================================================================
INSERT INTO mcp_project.permissions (code, name, description) VALUES
    -- User management
    ('USER_VIEW',             'View Users',              'View user list and profiles'),
    ('USER_CREATE',           'Create User',             'Create new users'),
    ('USER_UPDATE',           'Update User',             'Update user information'),
    ('USER_DELETE',           'Delete User',             'Deactivate or delete users'),
    -- Role / permission management
    ('ROLE_VIEW',             'View Roles',              'View roles and assigned permissions'),
    ('ROLE_CREATE',           'Create Role',             'Create new roles'),
    ('ROLE_UPDATE',           'Update Role',             'Update role and permission assignments'),
    -- Agent management
    ('AGENT_VIEW',            'View Agents',             'View agent list and details'),
    ('AGENT_CREATE',          'Create Agent',            'Create new agents'),
    ('AGENT_UPDATE',          'Update Agent',            'Update agent configuration'),
    ('AGENT_DELETE',          'Delete Agent',            'Delete agents'),
    -- Tool management
    ('TOOL_VIEW',             'View Tools',              'View tool list and details'),
    ('TOOL_CREATE',           'Create Tool',             'Create new tools'),
    ('TOOL_UPDATE',           'Update Tool',             'Update tool configuration'),
    ('TOOL_DELETE',           'Delete Tool',             'Delete tools'),
    -- Knowledge management
    ('KNOWLEDGE_VIEW',        'View Knowledge',          'View knowledge bases and chunks'),
    ('KNOWLEDGE_CREATE',      'Create Knowledge',        'Import and create knowledge bases'),
    ('KNOWLEDGE_UPDATE',      'Update Knowledge',        'Update knowledge base content'),
    ('KNOWLEDGE_DELETE',      'Delete Knowledge',        'Delete knowledge bases'),
    -- Conversation
    ('CONVERSATION_VIEW',     'View Conversations',      'View conversation history'),
    ('CONVERSATION_CREATE',   'Create Conversation',     'Start new conversations'),
    ('CONVERSATION_DELETE',   'Delete Conversation',     'Delete conversations'),
    -- System settings
    ('SYSTEM_SETTING_VIEW',   'View System Settings',    'View system configuration'),
    ('SYSTEM_SETTING_UPDATE', 'Update System Settings',  'Modify system configuration'),
    -- Usage
    ('USAGE_VIEW',            'View Usage',              'View token and resource usage statistics')
ON CONFLICT (code) DO NOTHING;

-- ================================================================
-- ROLE → PERMISSION ASSIGNMENTS
-- ================================================================

-- ADMIN gets every permission
INSERT INTO mcp_project.role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM mcp_project.roles r
CROSS JOIN mcp_project.permissions p
WHERE r.code = 'ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM mcp_project.role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

-- USER gets read + conversation + usage permissions
INSERT INTO mcp_project.role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM mcp_project.roles r
JOIN mcp_project.permissions p ON p.code IN (
    'AGENT_VIEW', 'TOOL_VIEW',
    'KNOWLEDGE_VIEW',
    'CONVERSATION_VIEW', 'CONVERSATION_CREATE', 'CONVERSATION_DELETE',
    'USAGE_VIEW'
)
WHERE r.code = 'USER'
AND NOT EXISTS (
    SELECT 1 FROM mcp_project.role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

-- ================================================================
-- DEFAULT USERS  (passwords hashed with HashUtil: MD5(salt + plain))
-- admin  → admin123
-- user   → user123
-- ================================================================
INSERT INTO mcp_project.user_info (username, email, password_hash, full_name, status, active) VALUES
    ('admin', 'admin@mcp.local', '1475d190ce3979cbcd80e29c4dc0229b', 'Administrator', TRUE, TRUE),
    ('user',  'user@mcp.local',  'c45f7761b1eb0e9ebc3f948e53059c0d', 'Regular User',  TRUE, TRUE)
ON CONFLICT (username) DO NOTHING;

-- ================================================================
-- USER → ROLE ASSIGNMENTS
-- ================================================================
INSERT INTO mcp_project.user_role (user_id, role_id)
SELECT u.id, r.id
FROM mcp_project.user_info u
JOIN mcp_project.roles r ON r.code = 'ADMIN'
WHERE u.username = 'admin'
AND NOT EXISTS (
    SELECT 1 FROM mcp_project.user_role ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

INSERT INTO mcp_project.user_role (user_id, role_id)
SELECT u.id, r.id
FROM mcp_project.user_info u
JOIN mcp_project.roles r ON r.code = 'USER'
WHERE u.username = 'user'
AND NOT EXISTS (
    SELECT 1 FROM mcp_project.user_role ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- ================================================================
-- Seed default agents
INSERT INTO mcp_project.agent (id, name, description, provider, base_url, model, temperature, max_tokens, top_p)
VALUES
    (gen_random_uuid(), 'Default agent', 'Default OpenAI compatible agent', 'OPENAI',
     'https://models.github.ai/inference', 'gpt-4o', 0.70, 2048, 1.00),
    (gen_random_uuid(), 'Azure OpenAI Agent', 'Azure OpenAI Service agent', 'AZURE_OPENAI',
     NULL, 'gpt-4.1-mini', 0.70, 2048, 1.00),
    (gen_random_uuid(), 'Ollama Agent', 'Local Ollama LLM agent', 'OLLAMA',
     'http://localhost:11434', 'llama3.1', 0.70, 2048, 1.00)
ON CONFLICT DO NOTHING;

-- Seed embedding tier configs
INSERT INTO mcp_project.embedding_tier_config
    (tier_name, max_calls_per_interval, interval_seconds, max_retries, base_backoff_ms, max_backoff_ms)
VALUES
    ('free',       1,   10, 3, 2000,  20000),
    ('paid',       30,   1, 2,  500,   5000),
    ('enterprise', 200,  1, 1,  200,   2000)
ON CONFLICT (tier_name) DO NOTHING;
