import { API } from '@/constants/api'
import APIService from '@/lib/axios'

export interface SystemSetting {
  id?: string
  key: string
  value: string
  description?: string
}

export const getSystemSetting = () =>
  APIService.get<never, SystemSetting>(API.SETTINGS.GET)

export const updateSystemSetting = (data: Partial<SystemSetting>) =>
  APIService.put<never, SystemSetting>(API.SETTINGS.UPDATE, data)
