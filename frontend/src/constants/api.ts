export const API = {
  AUTH: {
    LOGIN: '/auth/login',
    INTROSPECT: '/auth/introspect',
    REFRESH: '/auth/refresh',
  },
  AGENTS: {
    PAGING: '/api/agents/paging',
    ACTIVE: '/api/agents/active',
    DETAIL: (id: string) => `/api/agents/${id}`,
    CREATE: '/api/agents',
    UPDATE: (id: string) => `/api/agents/${id}`,
    DELETE: (id: string) => `/api/agents/${id}`,
    TOOLS: (agentId: string) => `/api/agents/${agentId}/tools`,
    TOOLS_WITH_STATUS: (agentId: string) => `/api/agents/${agentId}/tools/with-status`,
    ASSIGN_TOOL: (agentId: string) => `/api/agents/${agentId}/tools`,
    REMOVE_TOOL: (agentId: string, toolId: string) => `/api/agents/${agentId}/tools/${toolId}`,
    UPDATE_TOOL_STATUS: (agentId: string, toolId: string) =>
      `/api/agents/${agentId}/tools/${toolId}/status`,
    KNOWLEDGE_PAGING: (agentId: string) => `/api/agents/${agentId}/knowledge/paging`,
    KNOWLEDGE_DETAIL: (agentId: string, knowledgeId: string) =>
      `/api/agents/${agentId}/knowledge/${knowledgeId}`,
    KNOWLEDGE_IMPORT_FILE: (agentId: string) => `/api/agents/${agentId}/knowledge/import/file`,
    KNOWLEDGE_IMPORT_FILES: (agentId: string) => `/api/agents/${agentId}/knowledge/import/files`,
    KNOWLEDGE_IMPORT_URL: (agentId: string) => `/api/agents/${agentId}/knowledge/import/url`,
    KNOWLEDGE_IMPORT_INLINE: (agentId: string) =>
      `/api/agents/${agentId}/knowledge/import/inline`,
    KNOWLEDGE_DELETE: (agentId: string, knowledgeId: string) =>
      `/api/agents/${agentId}/knowledge/${knowledgeId}`,
    CHUNKS: (agentId: string, knowledgeId: string) =>
      `/api/agents/${agentId}/knowledge/${knowledgeId}/chunks`,
    CHUNKS_COUNT: (agentId: string, knowledgeId: string) =>
      `/api/agents/${agentId}/knowledge/${knowledgeId}/chunks/count`,
    CHUNKS_SEARCH: (agentId: string, knowledgeId: string) =>
      `/api/agents/${agentId}/knowledge/${knowledgeId}/chunks/search`,
  },
  TOOLS: {
    PAGING: '/api/tools/paging',
    ACTIVE: '/api/tools/active',
    DETAIL: (id: string) => `/api/tools/${id}`,
    CREATE: '/api/tools',
    UPDATE: (id: string) => `/api/tools/${id}`,
    DELETE: (id: string) => `/api/tools/${id}`,
    REGISTER: '/api/tools/register',
  },
  CONVERSATIONS: {
    PAGING: '/api/conversations/paging',
    DETAIL: (id: string) => `/api/conversations/${id}`,
    CREATE: '/api/conversations',
    UPDATE: (id: string) => `/api/conversations/${id}`,
    DELETE: (id: string) => `/api/conversations/${id}`,
    MESSAGES: (conversationId: string) => `/api/conversations/${conversationId}/messages`,
  },
  SETTINGS: {
    GET: '/api/system-settings',
    UPDATE: '/api/system-settings',
  },
  USAGE: {
    PAGING: '/api/usage/paging',
    SUMMARY: '/api/usage/summary',
    FRESHNESS: '/api/usage/freshness',
  },
} as const
