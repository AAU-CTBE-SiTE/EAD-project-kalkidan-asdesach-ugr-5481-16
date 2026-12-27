import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type Booking, type Page } from '../api'
import { useAuth } from '../auth'
import { money, Pager, State, useLoad } from '../ui'

const STATUSES = ['PENDING', 'CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED', 'NO_SHOW']

export default function Bookings() {
  const { session } = useAuth()
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const query = `page=${page}&size=10${status ? `&status=${status}` : ''}`
  const { data, error, loading } = useLoad(() => api<Page<Booking>>(`/bookings?${query}`), query)

  return (
    <>
      <h1>{session?.user.role === 'GUEST' ? 'My bookings' : 'All bookings'}</h1>
      <select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0) }}>
        <option value="">All statuses</option>
        {STATUSES.map((s) => <option key={s}>{s}</option>)}
      </select>
      <State loading={loading} error={error} empty={data?.content.length === 0 && 'No bookings yet.'} />
      {!loading && !error && data && data.content.length > 0 && (
        <>
          <table>
            <thead><tr><th>Reference</th><th>Room</th><th>Dates</th><th>Total</th><th>Status</th></tr></thead>
            <tbody>
              {data.content.map((b) => (
                <tr key={b.id}>
                  <td><Link to={`/bookings/${b.id}`}>{b.reference}</Link></td>
                  <td>{b.roomTypeName} {b.roomNumber}</td>
                  <td>{b.checkIn} to {b.checkOut}</td>
                  <td>{money(b.totalPrice)}</td>
                  <td>{b.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <Pager page={page} size={10} total={data.totalElements} onPage={setPage} />
        </>
      )}
    </>
  )
}