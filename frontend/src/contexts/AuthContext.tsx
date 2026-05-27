import { createContext, useContext, useState } from 'react'

import type { UserProfile } from '@/types/models/auth'

export interface AuthContextType {
  isAuthenticated: boolean
  user: UserProfile | null
  login: (user: UserProfile) => void
  logout: () => void
}

export const AuthContext = createContext<AuthContextType>({} as AuthContextType)

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const stored = localStorage.getItem('user')
  const [user, setUser] = useState<UserProfile | null>(stored ? JSON.parse(stored) : null)

  const login = (u: UserProfile) => {
    setUser(u)
    localStorage.setItem('user', JSON.stringify(u))
    localStorage.setItem('access_token', u.accessToken)
  }

  const logout = () => {
    setUser(null)
    localStorage.removeItem('user')
    localStorage.removeItem('access_token')
  }

  return (
    <AuthContext.Provider value={{ isAuthenticated: !!user, user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
