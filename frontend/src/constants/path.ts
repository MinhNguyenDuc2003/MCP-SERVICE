export const PATH = {
  LOGIN: '/login',
  HOME: '/',
  AGENTS: '/agents',
  AGENT_DETAIL: (id: string) => `/agents/${id}`,
  TOOLS: '/tools',
  CONVERSATIONS: '/conversations',
  CONVERSATION_DETAIL: (id: string) => `/conversations/${id}`,
  SETTINGS: '/settings',
  USAGE: '/usage',
} as const
