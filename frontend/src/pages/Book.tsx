import { useState, type FormEvent } from 'react'
import { useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { api, type Availability, type Booking, type RoomType } from '../api'
import { hotelDate, money, State, useLoad } from '../ui'

export default function Book() {
  const { id } = useParams()
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const { data: type, error, loading } = useLoad(() => api<RoomType>(`/room-types/${id}`), id ?? '')
  const [checkIn, setCheckIn] = useState(params.get('checkIn') ?? hotelDate(1))
  const [checkOut, setCheckOut] = useState(params.get('checkOut') ?? hotelDate(2))
  const [guests, setGuests] = useState(Number(params.get('guests') ?? 1))
  const [offer, setOffer] = useState<Availability | null>(null)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  async function run(action: () => Promise<void>) {
    setBusy(true)
    setMessage('')
    try { await action() } catch (e) { setMessage((e as Error).message) } finally { setBusy(false) }
  }
  function check(event: FormEvent) {
    event.preventDefault()
    run(async () => setOffer(await api<Availability>(`/availability?roomTypeId=${id}&checkIn=${checkIn}&checkOut=${checkOut}`)))
  }
  function book() {
    run(async () => {
      const booking = await api<Booking>('/bookings', { roomTypeId: Number(id), checkIn, checkOut, guests })
      navigate(`/bookings/${booking.id}`)
    })
  }

  if (loading || error || !type) return <State loading={loading} error={error} />
  return (
    <form className="card narrow" onSubmit={check}>
      <h1>{type.name}</h1>
      <p>{money(type.nightlyPrice)} per night, up to {type.capacity} guests</p>
      <label>Check-in<input type="date" required min={hotelDate(0)} value={checkIn} onChange={(e) => { setCheckIn(e.target.value); setOffer(null) }} /></label>
      <label>Check-out<input type="date" required min={checkIn} value={checkOut} onChange={(e) => { setCheckOut(e.target.value); setOffer(null) }} /></label>
      <label>Guests<input type="number" required min="1" max={type.capacity} value={guests} onChange={(e) => setGuests(Number(e.target.value))} /></label>
      <button disabled={busy}>{busy ? 'Please wait...' : 'Check availability'}</button>
      {message && <p className="error">{message}</p>}
      {offer && offer.availableRooms === 0 && <p className="muted">No rooms are free for these dates.</p>}
      {offer && offer.availableRooms > 0 && (
        <>
          <p>{offer.availableRooms} free. {offer.nights} night(s): <strong>{money(offer.totalPrice)}</strong> (pay at the hotel)</p>
          <button type="button" disabled={busy} onClick={book}>Book now</button>
        </>
      )}
    </form>
  )
}