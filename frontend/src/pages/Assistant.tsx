import { useState, type FormEvent } from 'react'
import { api } from '../api'
import { money } from '../ui'

interface Data {
  id?: number; reference?: string; name?: string; roomTypeName?: string; nightlyPrice?: number
  totalPrice?: number; capacity?: number; availableRooms?: number; status?: string
  checkIn?: string; checkOut?: string
}
interface Card { type: 'roomType' | 'availability' | 'booking'; data: Data }
interface Reply { answer: string; cards: Card[]; toolsUsed: string[] }

function CardView({ type, data }: Card) {
  return (
    <div className="card">
      <strong>{data.reference ?? data.name ?? data.roomTypeName}</strong>
      {type === 'roomType' && <p>{money(data.nightlyPrice ?? 0)} per night, up to {data.capacity} guests</p>}
      {type === 'availability' && <p>{data.availableRooms} free, total {money(data.totalPrice ?? 0)}</p>}
      {type === 'booking' && <p>{data.roomTypeName}, {data.checkIn} to {data.checkOut}, {data.status}</p>}
    </div>
  )
}

export default function Assistant() {
  const [question, setQuestion] = useState('')
  const [asked, setAsked] = useState('')
  const [reply, setReply] = useState<Reply | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function ask(event: FormEvent) {
    event.preventDefault()
    setAsked(question)
    setReply(null)
    setError('')
    setLoading(true)
    try {
      setReply(await api<Reply>('/ai/chat', { message: question }))
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <h1>Assistant</h1>
      <p className="muted">It can only read data. Check the cards for exact values.</p>
      <form className="row" onSubmit={ask}>
        <input className="wide" required maxLength={500} placeholder="Which room types do you have?" value={question} onChange={(e) => setQuestion(e.target.value)} />
        <button disabled={loading}>Ask</button>
      </form>
      {!asked && <p className="muted">Ask about rooms, prices or your bookings.</p>}
      {asked && <p><strong>You:</strong> {asked}</p>}
      {loading && <p className="muted">Thinking. This can take a few minutes...</p>}
      {error && <p className="error">{error}</p>}
      {reply && (
        <>
          <p>{reply.answer}</p>
          <div className="grid">{reply.cards.map((c, i) => <CardView key={i} {...c} />)}</div>
          <p className="muted">Data looked up: {reply.toolsUsed.join(', ') || 'none'}</p>
        </>
      )}
    </>
  )
}