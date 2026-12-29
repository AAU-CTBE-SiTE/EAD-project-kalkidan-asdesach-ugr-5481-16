import { useState, type FormEvent } from 'react'
import { api, type Page, type RoomType } from '../api'
import { ROOM_STATUSES } from '../roomStatus'
import { money, Pager, State, useLoad } from '../ui'

interface Amenity { id: number; name: string }
interface Room {
  id: number; roomNumber: string; floor: number; operationalStatus: string
  roomTypeId?: number; roomTypeName?: string
}

function useSave() {
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  async function save(action: () => Promise<void>) {
    setBusy(true)
    setMessage('')
    try {
      await action()
      setMessage('Saved.')
    } catch (e) {
      setMessage((e as Error).message)
    } finally {
      setBusy(false)
    }
  }
  return { message, busy, save }
}

function Amenities({ items, onSaved }: { items: Amenity[]; onSaved: () => void }) {
  const [name, setName] = useState('')
  const { message, busy, save } = useSave()
  function submit(event: FormEvent) {
    event.preventDefault()
    save(async () => { await api('/amenities', { name }); setName(''); onSaved() })
  }
  return (
    <section className="card">
      <h2>Amenities</h2>
      <p>{items.map((a) => a.name).join(', ') || 'None yet.'}</p>
      <form className="row" onSubmit={submit}>
        <input required placeholder="New amenity" value={name} onChange={(e) => setName(e.target.value)} />
        <button disabled={busy}>Add</button>
      </form>
      {message && <p>{message}</p>}
    </section>
  )
}

const emptyType = { id: 0, name: '', capacity: 2, nightlyPrice: 1000, active: true, amenityIds: [] as number[] }

function RoomTypes({ amenities }: { amenities: Amenity[] }) {
  const [page, setPage] = useState(0)
  const { data, error, loading, reload } = useLoad(() => api<Page<RoomType>>(`/room-types?page=${page}&size=10`), String(page))
  const [form, setForm] = useState(emptyType)
  const { message, busy, save } = useSave()

  function edit(t: RoomType) {
    const amenityIds = amenities.filter((a) => t.amenities.includes(a.name)).map((a) => a.id)
    setForm({ id: t.id, name: t.name, capacity: t.capacity, nightlyPrice: t.nightlyPrice, active: t.active, amenityIds })
  }
  function toggle(id: number) {
    const ids = form.amenityIds.includes(id) ? form.amenityIds.filter((x) => x !== id) : [...form.amenityIds, id]
    setForm({ ...form, amenityIds: ids })
  }
  function submit(event: FormEvent) {
    event.preventDefault()
    const { id, ...body } = form
    save(async () => {
      await api(id ? `/room-types/${id}` : '/room-types', body, id ? 'PUT' : 'POST')
      setForm(emptyType)
      reload()
    })
  }
  return (
    <section className="card">
      <h2>Room types</h2>
      <State loading={loading} error={error} empty={data?.content.length === 0 && 'No room types yet.'} />
      {!loading && data && (
        <>
          <table>
            <tbody>
              {data.content.map((t) => (
                <tr key={t.id}>
                  <td>{t.name}</td><td>{money(t.nightlyPrice)}</td><td>{t.capacity} guests</td>
                  <td>{t.active ? 'Active' : 'Inactive'}</td>
                  <td><button onClick={() => edit(t)}>Edit</button></td>
                </tr>
              ))}
            </tbody>
          </table>
          <Pager page={page} size={10} total={data.totalElements} onPage={setPage} />
        </>
      )}
      <h3>{form.id ? 'Edit room type' : 'New room type'}</h3>
      <form onSubmit={submit}>
        <label>Name<input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label>
        <label>Capacity<input type="number" required min="1" value={form.capacity} onChange={(e) => setForm({ ...form, capacity: Number(e.target.value) })} /></label>
        <label>Price per night (ETB)<input type="number" required min="1" step="0.01" value={form.nightlyPrice} onChange={(e) => setForm({ ...form, nightlyPrice: Number(e.target.value) })} /></label>
        <div className="row">
          <label className="check"><input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} />Active</label>
          {amenities.map((a) => (
            <label className="check" key={a.id}><input type="checkbox" checked={form.amenityIds.includes(a.id)} onChange={() => toggle(a.id)} />{a.name}</label>
          ))}
        </div>
        <button disabled={busy}>Save</button>
        {form.id !== 0 && <button type="button" onClick={() => setForm(emptyType)}>New instead</button>}
        {message && <p>{message}</p>}
      </form>
    </section>
  )
}

const emptyRoom = { id: 0, roomTypeId: 0, roomNumber: '', floor: 1, operationalStatus: ROOM_STATUSES[0] }

function Rooms() {
  const [page, setPage] = useState(0)
  const { data, error, loading, reload } = useLoad(() => api<Page<Room>>(`/rooms?page=${page}&size=10`), String(page))
  const types = useLoad(() => api<Page<RoomType>>('/room-types?size=100'), 'types')
  const [form, setForm] = useState(emptyRoom)
  const { message, busy, save } = useSave()
  const typeName = (r: Room) => r.roomTypeName ?? types.data?.content.find((t) => t.id === r.roomTypeId)?.name ?? ''

  function submit(event: FormEvent) {
    event.preventDefault()
    const { id, ...body } = form
    save(async () => {
      await api(id ? `/rooms/${id}` : '/rooms', body, id ? 'PUT' : 'POST')
      setForm(emptyRoom)
      reload()
    })
  }
  return (
    <section className="card">
      <h2>Rooms</h2>
      <button type="button" onClick={() => types.reload()}>Refresh room type list</button>
      <State loading={loading} error={error || types.error} empty={data?.content.length === 0 && 'No rooms yet.'} />
      {!loading && data && (
        <>
          <table>
            <tbody>
              {data.content.map((r) => (
                <tr key={r.id}>
                  <td>{r.roomNumber}</td><td>{typeName(r)}</td><td>Floor {r.floor}</td><td>{r.operationalStatus}</td>
                  <td><button onClick={() => setForm({
                    id: r.id, roomNumber: r.roomNumber, floor: r.floor, operationalStatus: r.operationalStatus,
                    roomTypeId: r.roomTypeId ?? types.data?.content.find((t) => t.name === r.roomTypeName)?.id ?? 0,
                  })}>Edit</button></td>
                </tr>
              ))}
            </tbody>
          </table>
          <Pager page={page} size={10} total={data.totalElements} onPage={setPage} />
        </>
      )}
      <h3>{form.id ? 'Edit room' : 'New room'}</h3>
      <form onSubmit={submit}>
        <label>Room type
          <select required value={form.roomTypeId || ''} onChange={(e) => setForm({ ...form, roomTypeId: Number(e.target.value) })}>
            <option value="">Choose...</option>
            {types.data?.content.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
          </select>
        </label>
        <label>Room number<input required value={form.roomNumber} onChange={(e) => setForm({ ...form, roomNumber: e.target.value })} /></label>
        <label>Floor<input type="number" required value={form.floor} onChange={(e) => setForm({ ...form, floor: Number(e.target.value) })} /></label>
        <label>Status
          <select value={form.operationalStatus} onChange={(e) => setForm({ ...form, operationalStatus: e.target.value })}>
            {ROOM_STATUSES.map((s) => <option key={s}>{s}</option>)}
          </select>
        </label>
        <button disabled={busy}>Save</button>
        {form.id !== 0 && <button type="button" onClick={() => setForm(emptyRoom)}>New instead</button>}
        {message && <p>{message}</p>}
      </form>
    </section>
  )
}

export default function Admin() {
  const amenities = useLoad(() => api<Amenity[]>('/amenities'), 'amenities')
  return (
    <>
      <h1>Administration</h1>
      <State loading={!amenities.data && amenities.loading} error={amenities.error} />
      <div className="stack">
        <Amenities items={amenities.data ?? []} onSaved={amenities.reload} />
        <RoomTypes amenities={amenities.data ?? []} />
        <Rooms />
      </div>
    </>
  )
}