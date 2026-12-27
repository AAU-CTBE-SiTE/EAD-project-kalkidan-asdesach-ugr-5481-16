import { useState } from 'react'
import { useParams } from 'react-router-dom'
import { api, type BookingDetail } from '../api'
import { money, State, useLoad } from '../ui'

export default function BookingPage() {
  const { id } = useParams()
  const { data, error, loading, reload } = useLoad(() => api<BookingDetail>(`/bookings/${id}`), id ?? '')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  async function cancel() {
    if (!window.confirm('Cancel this booking?')) return
    setBusy(true)
    setMessage('')
    try {
      await api(`/bookings/${id}/cancel`, undefined, 'POST')
      reload()
    } catch (e) {
      setMessage((e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  if (loading || error || !data) return <State loading={loading} error={error} />
  const b = data.booking
  return (
    <div className="card narrow">
      <h1>{b.reference}</h1>
      <p><strong>{b.status}</strong></p>
      <p>{b.roomTypeName}, room {b.roomNumber}</p>
      <p>{b.checkIn} to {b.checkOut}, {b.guests} guest(s)</p>
      <p>{money(b.totalPrice)} (pay at the hotel)</p>
      <h2>History</h2>
      <ul>{data.history.map((h) => <li key={h.changedAt}>{h.status}, {new Date(h.changedAt).toLocaleString()}</li>)}</ul>
      {message && <p className="error">{message}</p>}
      {(b.status === 'PENDING' || b.status === 'CONFIRMED') && <button disabled={busy} onClick={cancel}>Cancel booking</button>}
    </div>
  )
}