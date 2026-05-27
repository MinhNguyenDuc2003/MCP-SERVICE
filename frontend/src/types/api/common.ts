export interface ApiResponse<T> {
  data: T
  message: string
  code: number
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export interface PageFilter {
  page?: number
  size?: number
  search?: string
}
