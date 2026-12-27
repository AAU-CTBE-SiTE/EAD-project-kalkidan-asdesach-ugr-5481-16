import { createContext, useContext, useState, type ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import { api, type Role, type Session } from './api'

interface Auth {
  session: Session | null
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}
const AuthContext = createContext<Auth | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(() => {
    const saved = sessionStorage.getItem('session')
    return saved ? (JSON.parse(saved) as Session) : null
  })
  async function login(email: string, password: string) {
    const result = await api<Session>('/auth/login', { email, password })
    sessionStorage.setItem('session', JSON.stringify(result))
    setSession(result)
  }
  function logout() {
    sessionStorage.removeItem('session')
    setSession(null)
  }
  return <AuthContext.Provider value={{ session, login, logout }}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const auth = useContext(AuthContext)
  if (!auth) throw new Error('AuthProvider is missing')
  return auth
}

export function Protected({ children, roles }: { children: ReactNode; roles?: Role[] }) {
  const { session } = useAuth()
  const location = useLocation()
  if (!session) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  if (roles && !roles.includes(session.user.role)) return <p className="error">You are not allowed to see this page.</p>
  return <>{children}</>
}