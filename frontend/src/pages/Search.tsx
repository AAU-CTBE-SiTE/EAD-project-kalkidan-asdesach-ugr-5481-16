import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { api, type Availability, type Page, type RoomType } from '../api'
import { hotelDate, money, State } from '../ui'

export default function Search() {
  const [checkIn, setCheckIn] = useState(hotelDate(1))
  const [checkOut, setCheckOut] = useState(hotelDate(2))
  const [guests, setGuests] = useState(1)
  const [results, setResults] = useState<Availability[] | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function search(event: FormEvent) {
    event.preventDefault()
    setLoading(true)
    setError('')
    setResults(null)
    try {
      const types = await api<Page<RoomType>>(`/room-types?active=true&size=50&minCapacity=${guests}`)
      const all = await Promise.all(types.content.map((t) =>
        api<Availability>(`/availability?roomTypeId=${t.id}&checkIn=${checkIn}&checkOut=${checkOut}`)))
      setResults(all.filter((a) => a.availableRooms > 0))
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <h1>Find a free room</h1>
      <form className="row" onSubmit={search}>
        <label>Check-in<input type="date" required min={hotelDate(0)} value={checkIn} onChange={(e) => { setCheckIn(e.target.value); setResults(null) }} /></label>
        <label>Check-out<input type="date" required min={checkIn} value={checkOut} onChange={(e) => { setCheckOut(e.target.value); setResults(null) }} /></label>
        <label>Guests<input type="number" required min="1" value={guests} onChange={(e) => { setGuests(Number(e.target.value)); setResults(null) }} /></label>
        <button disabled={loading}>Search</button>
      </form>
      <State loading={loading} error={error} empty={results?.length === 0 && 'No rooms are free. Try other dates.'} />
      <div className="grid">
        {results?.map((r) => (
          <div className="card" key={r.roomTypeId}>
            <h2>{r.roomTypeName}</h2>
            <p>{r.availableRooms} free</p>
            <p><strong>{money(r.totalPrice)}</strong> for {r.nights} night(s)</p>
            <Link to={`/rooms/${r.roomTypeId}?checkIn=${checkIn}&checkOut=${checkOut}&guests=${guests}`}>Choose</Link>
          </div>
        ))}
      </div>
    </>
  )
}