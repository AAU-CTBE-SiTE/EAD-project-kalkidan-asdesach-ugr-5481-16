import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type Booking, type Page } from '../api'
import { Pager, State, useLoad } from '../ui'

const STATUSES = ['PENDING', 'CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED', 'NO_SHOW']
const ACTIONS: Record<string, [string, string][]> = {
  PENDING: [['confirm', 'Confirm'], ['cancel', 'Cancel']],
  CONFIRMED: [['check-in', 'Check in'], ['no-show', 'No-show'], ['cancel', 'Cancel']],
  CHECKED_IN: [['check-out', 'Check out']],
}

export default function Desk() {
  const [status, setStatus] = useState('PENDING')
  const [page, setPage] = useState(0)
  const query = `status=${status}&page=${page}&size=10`
  const { data, error, loading, reload } = useLoad(() => api<Page<Booking>>(`/bookings?${query}`), query)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  async function act(booking: Booking, action: string, label: string) {
    if (!window.confirm(`${label} ${booking.reference}?`)) return
    setBusy(true)
    setMessage('')
    try {
      await api(`/bookings/${booking.id}/${action}`, undefined, 'POST')
      reload()
    } catch (e) {
      setMessage((e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <h1>Front desk</h1>
      <select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); setMessage('') }}>
        {STATUSES.map((s) => <option key={s}>{s}</option>)}
      </select>
      {message && <p className="error">{message}</p>}
      <State loading={loading} error={error} empty={data?.content.length === 0 && 'No bookings with this status.'} />
      {!loading && !error && data && data.content.length > 0 && (
        <>
          <table>
            <thead><tr><th>Reference</th><th>Guest</th><th>Room</th><th>Dates</th><th>Actions</th></tr></thead>
            <tbody>
              {data.content.map((b) => (
                <tr key={b.id}>
                  <td><Link to={`/bookings/${b.id}`}>{b.reference}</Link></td>
                  <td>{b.guestName}</td>
                  <td>{b.roomTypeName} {b.roomNumber}</td>
                  <td>{b.checkIn} to {b.checkOut}</td>
                  <td>
                    {(ACTIONS[b.status] ?? []).map(([action, label]) => (
                      <button key={action} disabled={busy} onClick={() => act(b, action, label)}>{label}</button>
                    ))}
                  </td>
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