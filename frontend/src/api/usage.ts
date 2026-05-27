import { API } from '@/constants/api'
import APIService from '@/lib/axios'
import type { TokenUsageSummary } from '@/types/models/usage'

export interface UsageSummaryFilter {
  agentId?: string
  userId?: string
  fromDate?: string
  toDate?: string
}

export const getUsageSummary = (filter: UsageSummaryFilter) =>
  APIService.get<never, TokenUsageSummary[]>(API.USAGE.SUMMARY, { params: filter })

export const getUsageFreshness = () =>
  APIService.get<never, string>(API.USAGE.FRESHNESS)
