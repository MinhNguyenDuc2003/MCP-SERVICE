import { API } from '@/constants/api'
import APIService from '@/lib/axios'
import { ENVIRONMENT } from '@/constants/environment'
import type { PageFilter, PageResponse } from '@/types/api/common'
import type { ChatMessage, Conversation } from '@/types/models/conversation'

export const getConversationsPaging = (filter: PageFilter) =>
  APIService.post<never, PageResponse<Conversation>>(API.CONVERSATIONS.PAGING, filter)

export const getConversation = (id: string) =>
  APIService.get<never, Conversation>(API.CONVERSATIONS.DETAIL(id))

export const createConversation = (title?: string) =>
  APIService.post<never, Conversation>(API.CONVERSATIONS.CREATE, { title })

export const updateConversation = (id: string, title: string) =>
  APIService.put<never, Conversation>(API.CONVERSATIONS.UPDATE(id), { title })

export const deleteConversation = (id: string) =>
  APIService.delete<never, void>(API.CONVERSATIONS.DELETE(id))

export const getMessages = (conversationId: string) =>
  APIService.get<never, ChatMessage[]>(API.CONVERSATIONS.MESSAGES(conversationId))

export const sendMessageSSE = (
  conversationId: string,
  agentId: string,
  content: string,
  files?: File[],
): EventSource => {
  const token = localStorage.getItem('access_token')
  const form = new FormData()
  form.append('content', content)
  form.append('agentId', agentId)
  files?.forEach((f) => form.append('files', f))

  // For SSE we need a different approach - post then stream
  const url = `${ENVIRONMENT.API_ENDPOINT}${API.CONVERSATIONS.MESSAGES(conversationId)}`
  // Use fetch with ReadableStream for SSE POST
  void fetch(url, {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
    body: form,
  })

  return new EventSource(url)
}
