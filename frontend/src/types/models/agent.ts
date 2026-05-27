export type ProviderType = 'OPENAI' | 'ANTHROPIC' | 'GEMINI' | 'OPENAI_COMPATIBLE'
export type KnowledgeStatus = 'PENDING' | 'PROCESSING' | 'READY' | 'FAILED'
export type KnowledgeSourceType = 'FILE' | 'WEB_URL' | 'INLINE_TEXT'

export interface Agent {
  id: string
  name: string
  description?: string
  avatar?: string
  provider: ProviderType
  baseUrl?: string
  apiKey?: string
  chatCompletionsPath?: string
  model: string
  temperature?: number
  maxTokens?: number
  topP?: number
  frequencyPenalty?: number
  presencePenalty?: number
  active: boolean
  deleted?: boolean
  createdDate?: string
  lastModifiedDate?: string
}

export interface AgentTool {
  id: string
  agentId: string
  toolId: string
  active: boolean
  tool?: Tool
}

export interface Tool {
  id: string
  name: string
  description?: string
  type?: string
  baseUrl?: string
  active: boolean
  connectionConfig?: string
  definition?: string
}

export interface ToolWithAssignmentStatus extends Tool {
  assigned: boolean
  agentToolId?: string
  agentToolActive?: boolean
}

export interface AgentKnowledge {
  id: string
  agentId: string
  name: string
  sourceType: KnowledgeSourceType
  sourceUri?: string
  status: KnowledgeStatus
  chunkCount?: number
  createdDate?: string
}

export interface KnowledgeChunk {
  id: string
  knowledgeId: string
  chunkOrder: number
  content: string
  metadata?: Record<string, unknown>
}
