const BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'

export type Role = 'GUEST' | 'RECEPTIONIST' | 'ADMIN'
export interface User { id: number; email: string; fullName: string; role: Role }
export interface Session { token: string; user: User }
export interface RoomType {
  id: number; name: string; capacity: number; nightlyPrice: number; active: boolean; amenities: string[]
}
export interface Availability {
  roomTypeId: number; roomTypeName: string; nights: number
  nightlyPrice: number; totalPrice: number; availableRooms: number
}
export interface Booking {
  id: number; reference: string; guestName: string; roomNumber: string; roomTypeName: string
  checkIn: string; checkOut: string; guests: number; totalPrice: number; status: string
}
export interface BookingDetail { booking: Booking; history: { status: string; changedAt: string }[] }
export interface Page<T> { content: T[]; totalElements: number }

export async function api<T>(path: string, body?: unknown, method?: string): Promise<T> {
  const saved = sessionStorage.getItem('session')
  const token = saved ? (JSON.parse(saved) as Session).token : null
  const headers: Record<string, string> = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers['Authorization'] = `Bearer ${token}`

  let response: Response
  try {
    response = await fetch(BASE + path, {
      method: method ?? (body === undefined ? 'GET' : 'POST'),
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new Error('Cannot reach the server. Is the backend running?')
  }
  if (response.status === 401 && token) {
    sessionStorage.removeItem('session')
    window.location.assign('/login')
  }
  if (!response.ok) {
    const problem = await response.json().catch(() => null)
    const fields = problem?.errors ? Object.entries(problem.errors).map(([k, v]) => `${k}: ${v}`).join(', ') : ''
    throw new Error(fields || problem?.detail || `Request failed (${response.status})`)
  }
  return (await response.json()) as T
}