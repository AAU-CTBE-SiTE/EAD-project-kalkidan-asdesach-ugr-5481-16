import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Link, Route, Routes, useNavigate } from 'react-router-dom'
import { AuthProvider, Protected, useAuth } from './auth'
import Admin from './pages/Admin'
import Assistant from './pages/Assistant'
import Desk from './pages/Desk'
import Book from './pages/Book'
import BookingPage from './pages/BookingPage'
import Bookings from './pages/Bookings'
import Login from './pages/Login'
import Rooms from './pages/Rooms'
import Search from './pages/Search'
import './styles.css'

function Nav() {
  const { session, logout } = useAuth()
  const navigate = useNavigate()
  return (
    <nav>
      <Link to="/">Rooms</Link>
      <Link to="/search">Search</Link>
      {session && <Link to="/bookings">{session.user.role === 'GUEST' ? 'My bookings' : 'Bookings'}</Link>}
      {session && <Link to="/assistant">Assistant</Link>}
      {session && session.user.role !== 'GUEST' && <Link to="/desk">Desk</Link>}
      {session?.user.role === 'ADMIN' && <Link to="/admin">Admin</Link>}
      <span className="spacer" />
      {session ? (
        <>
          <span>{session.user.fullName} ({session.user.role})</span>
          <button onClick={() => { logout(); navigate('/') }}>Sign out</button>
        </>
      ) : <Link to="/login">Sign in</Link>}
    </nav>
  )
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <Nav />
        <main>
          <Routes>
            <Route path="/" element={<Rooms />} />
            <Route path="/login" element={<Login key="login" />} />
            <Route path="/register" element={<Login key="register" register />} />
            <Route path="/search" element={<Protected><Search /></Protected>} />
            <Route path="/rooms/:id" element={<Protected><Book /></Protected>} />
            <Route path="/bookings" element={<Protected><Bookings /></Protected>} />
            <Route path="/bookings/:id" element={<Protected><BookingPage /></Protected>} />
            <Route path="/assistant" element={<Protected><Assistant /></Protected>} />
            <Route path="/desk" element={<Protected roles={['RECEPTIONIST', 'ADMIN']}><Desk /></Protected>} />
            <Route path="/admin" element={<Protected roles={['ADMIN']}><Admin /></Protected>} />
            <Route path="*" element={<p>Page not found.</p>} />
          </Routes>
        </main>
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>,
)