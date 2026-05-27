export function cn(...classes: (string | undefined | null | false)[]) {
  return classes.filter(Boolean).join(' ')
}

export function truncate(str: string, max = 60) {
  return str.length > max ? str.slice(0, max) + '...' : str
}

export function extractErrorMessage(error: unknown): string {
  if (error instanceof Error) return error.message
  if (typeof error === 'object' && error !== null) {
    const e = error as Record<string, unknown>
    if (e.response) {
      const resp = e.response as Record<string, unknown>
      if (resp.data) {
        const data = resp.data as Record<string, unknown>
        if (typeof data.message === 'string') return data.message
      }
    }
  }
  return 'An unexpected error occurred'
}
