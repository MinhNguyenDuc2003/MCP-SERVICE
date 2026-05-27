import { API } from '@/constants/api'
import APIService from '@/lib/axios'
import type { PageFilter, PageResponse } from '@/types/api/common'
import type { Tool } from '@/types/models/agent'

export interface RegisterToolRequest {
  baseUrl: string
  endpoint?: string
  transportType: string
  authorization?: {
    type: 'BEARER' | 'API_KEY' | 'BASIC' | 'NONE'
    token?: string
  }
}

export const getToolsPaging = (filter: PageFilter) =>
  APIService.post<never, PageResponse<Tool>>(API.TOOLS.PAGING, filter)

export const getActiveTool = () =>
  APIService.get<never, Tool[]>(API.TOOLS.ACTIVE)

export const getTool = (id: string) =>
  APIService.get<never, Tool>(API.TOOLS.DETAIL(id))

export const createTool = (data: Partial<Tool>) =>
  APIService.post<never, Tool>(API.TOOLS.CREATE, data)

export const updateTool = (id: string, data: Partial<Tool>) =>
  APIService.put<never, Tool>(API.TOOLS.UPDATE(id), data)

export const deleteTool = (id: string) =>
  APIService.delete<never, void>(API.TOOLS.DELETE(id))

export const registerMcpTool = (request: RegisterToolRequest) =>
  APIService.post<never, void>(API.TOOLS.REGISTER, request)
