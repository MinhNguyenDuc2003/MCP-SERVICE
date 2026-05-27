import axios from 'axios'

import { ENVIRONMENT } from '@/constants/environment'

const APIService = axios.create({
  baseURL: ENVIRONMENT.API_ENDPOINT,
  timeout: 60_000,
  headers: { 'Content-Type': 'application/json' },
})

APIService.interceptors.request.use((config) => {
  const token = localStorage.getItem('access_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

APIService.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('access_token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  },
)

export default APIService
