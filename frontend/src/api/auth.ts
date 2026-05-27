import APIService from '@/lib/axios'
import type { LoginRequest, LoginResponse } from '@/types/api/auth'
import { API } from '@/constants/api'

export const login = (data: LoginRequest) =>
  APIService.post<never, LoginResponse>(API.AUTH.LOGIN, data)

export const introspect = (accessToken: string) =>
  APIService.post<never, LoginResponse>(API.AUTH.INTROSPECT, { accessToken })
