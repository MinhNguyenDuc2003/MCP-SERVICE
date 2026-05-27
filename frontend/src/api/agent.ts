import { API } from '@/constants/api'
import APIService from '@/lib/axios'
import type { PageFilter, PageResponse } from '@/types/api/common'
import type { Agent, AgentKnowledge, AgentTool, ToolWithAssignmentStatus } from '@/types/models/agent'

export const getAgentsPaging = (filter: PageFilter & { search?: string }) =>
  APIService.post<never, PageResponse<Agent>>(API.AGENTS.PAGING, filter)

export const getActiveAgents = () =>
  APIService.get<never, Agent[]>(API.AGENTS.ACTIVE)

export const getAgent = (id: string) =>
  APIService.get<never, Agent>(API.AGENTS.DETAIL(id))

export const createAgent = (data: Partial<Agent>) =>
  APIService.post<never, Agent>(API.AGENTS.CREATE, data)

export const updateAgent = (id: string, data: Partial<Agent>) =>
  APIService.put<never, Agent>(API.AGENTS.UPDATE(id), data)

export const deleteAgent = (id: string) =>
  APIService.delete<never, void>(API.AGENTS.DELETE(id))

// Tools
export const getAgentTools = (agentId: string) =>
  APIService.get<never, AgentTool[]>(API.AGENTS.TOOLS(agentId))

export const getToolsWithStatus = (agentId: string) =>
  APIService.get<never, ToolWithAssignmentStatus[]>(API.AGENTS.TOOLS_WITH_STATUS(agentId))

export const assignTool = (agentId: string, toolId: string) =>
  APIService.post<never, AgentTool>(API.AGENTS.ASSIGN_TOOL(agentId), { toolId })

export const removeTool = (agentId: string, toolId: string) =>
  APIService.delete<never, void>(API.AGENTS.REMOVE_TOOL(agentId, toolId))

export const updateToolStatus = (agentId: string, toolId: string, active: boolean) =>
  APIService.patch<never, AgentTool>(API.AGENTS.UPDATE_TOOL_STATUS(agentId, toolId), { status: active })

// Knowledge
export const getKnowledgePaging = (agentId: string, filter: PageFilter) =>
  APIService.post<never, PageResponse<AgentKnowledge>>(API.AGENTS.KNOWLEDGE_PAGING(agentId), filter)

export const importFile = (agentId: string, file: File, name?: string, metadata?: Record<string, unknown>) => {
  const form = new FormData()
  form.append('file', file)
  if (name) form.append('name', name)
  if (metadata) form.append('metadata', JSON.stringify(metadata))
  return APIService.post<never, AgentKnowledge>(API.AGENTS.KNOWLEDGE_IMPORT_FILE(agentId), form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

export const importUrl = (agentId: string, url: string, name?: string) =>
  APIService.post<never, AgentKnowledge>(API.AGENTS.KNOWLEDGE_IMPORT_URL(agentId), { url, name })

export const importInline = (agentId: string, content: string, name?: string) =>
  APIService.post<never, AgentKnowledge>(API.AGENTS.KNOWLEDGE_IMPORT_INLINE(agentId), { content, name })

export const deleteKnowledge = (agentId: string, knowledgeId: string) =>
  APIService.delete<never, void>(API.AGENTS.KNOWLEDGE_DELETE(agentId, knowledgeId))
