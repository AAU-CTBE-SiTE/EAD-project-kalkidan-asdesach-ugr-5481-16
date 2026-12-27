import { useCallback, useEffect, useState } from 'react'

export function useLoad<T>(load: () => Promise<T>, key: string) {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    let current = true
    setLoading(true)
    setError('')
    load()
      .then((result) => current && setData(result))
      .catch((e: Error) => current && setError(e.message))
      .finally(() => current && setLoading(false))
    return () => { current = false }
  }, [key, version])

  const reload = useCallback(() => setVersion((v) => v + 1), [])
  return { data, error, loading, reload }
}

export function State({ loading, error, empty }: { loading: boolean; error: string; empty?: string | false }) {
  if (loading) return <p className="muted">Loading...</p>
  if (error) return <p className="error">{error}</p>
  if (empty) return <p className="muted">{empty}</p>
  return null
}

export function Pager({ page, size, total, onPage }: { page: number; size: number; total: number; onPage: (p: number) => void }) {
  const pages = Math.max(1, Math.ceil(total / size))
  return (
    <div className="row">
      <button disabled={page === 0} onClick={() => onPage(page - 1)}>Previous</button>
      <span>Page {page + 1} of {pages}</span>
      <button disabled={page + 1 >= pages} onClick={() => onPage(page + 1)}>Next</button>
    </div>
  )
}

export const money = (value: number) => `${value.toLocaleString('en-US')} ETB`

export function hotelDate(daysFromToday: number) {
  const date = new Date(Date.now() + daysFromToday * 86400000)
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Africa/Addis_Ababa' }).format(date)
}