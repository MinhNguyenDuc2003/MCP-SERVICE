export interface TokenUsageSummary {
  agentId?: string
  userId?: string
  promptTokens: number
  completionTokens: number
  totalTokens: number
  date?: string
}
