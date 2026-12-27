import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type Page, type RoomType } from '../api'
import { money, Pager, State, useLoad } from '../ui'

export default function Rooms() {
  const [name, setName] = useState('')
  const [minCapacity, setMinCapacity] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [page, setPage] = useState(0)

  const query = new URLSearchParams({ active: 'true', page: String(page), size: '6' })
  if (name) query.set('name', name)
  if (minCapacity) query.set('minCapacity', minCapacity)
  if (maxPrice) query.set('maxPrice', maxPrice)
  const { data, error, loading } = useLoad(() => api<Page<RoomType>>(`/room-types?${query}`), query.toString())

  const change = (set: (v: string) => void) => (e: { target: { value: string } }) => { set(e.target.value); setPage(0) }

  return (
    <>
      <h1>Room types</h1>
      <div className="row">
        <input placeholder="Name" value={name} onChange={change(setName)} />
        <input type="number" min="1" placeholder="Min guests" value={minCapacity} onChange={change(setMinCapacity)} />
        <input type="number" min="0" placeholder="Max price" value={maxPrice} onChange={change(setMaxPrice)} />
      </div>
      <State loading={loading} error={error} empty={data?.content.length === 0 && 'No room types match.'} />
      {!loading && !error && data && (
        <>
          <div className="grid">
            {data.content.map((type) => (
              <div className="card" key={type.id}>
                <h2>{type.name}</h2>
                <p>{money(type.nightlyPrice)} per night, up to {type.capacity} guests</p>
                <p className="muted">{type.amenities.join(', ')}</p>
                <Link to={`/rooms/${type.id}`}>Check dates and book</Link>
              </div>
            ))}
          </div>
          <Pager page={page} size={6} total={data.totalElements} onPage={setPage} />
        </>
      )}
    </>
  )
}