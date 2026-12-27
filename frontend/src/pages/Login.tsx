import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../auth'

export default function Login({ register }: { register?: boolean }) {
  const { login } = useAuth()
  const navigate = useNavigate()
  const from = (useLocation().state as { from?: string } | null)?.from ?? '/'
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      if (register) await api('/auth/register', { email, password, fullName })
      await login(email, password)
      navigate(from, { replace: true })
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <form className="card narrow" onSubmit={submit}>
      <h1>{register ? 'Create account' : 'Sign in'}</h1>
      {register && (
        <label>Full name<input required maxLength={100} value={fullName} onChange={(e) => setFullName(e.target.value)} /></label>
      )}
      <label>Email<input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} /></label>
      <label>Password<input type="password" required minLength={8} value={password} onChange={(e) => setPassword(e.target.value)} /></label>
      {error && <p className="error">{error}</p>}
      <button disabled={busy}>{busy ? 'Please wait...' : register ? 'Register' : 'Sign in'}</button>
      <p>{register ? <Link to="/login">I already have an account</Link> : <Link to="/register">Create an account</Link>}</p>
    </form>
  )
}