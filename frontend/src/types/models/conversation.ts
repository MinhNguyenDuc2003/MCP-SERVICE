export type MessageType = 'QUESTION' | 'ANSWER'
export type MessageReaction = 'LIKE' | 'DISLIKE' | null

export interface Conversation {
  id: string
  title?: string
  agentId?: string
  createdDate?: string
  lastModifiedDate?: string
}

export interface ChatMessage {
  id: string
  conversationId: string
  type: MessageType
  content: string
  reaction?: MessageReaction
  createdDate?: string
}
