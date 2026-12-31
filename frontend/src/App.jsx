import { useState } from 'react'
import { BrowserRouter, Routes, Route, Navigate, useNavigate } from 'react-router-dom'
import { api } from './api'

function Login() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  async function login(e) {
    e.preventDefault()
    setLoading(true)
    setError('')
    try {
      const data = await api('/api/auth/login', 'POST', { username, password })
      localStorage.setItem('token', data.token)
      localStorage.setItem('role', data.role)
      navigate('/')
    } catch (err) {
      setError(err.message)
    }
    setLoading(false)
  }

  const input = 'w-full rounded-lg border border-slate-300 p-3'
  return (
      <div className="min-h-screen flex items-center justify-center bg-slate-100">
        <form onSubmit={login} className="w-80 space-y-4 rounded-xl bg-white p-8 shadow">
          <h1 className="text-2xl font-bold text-slate-800">Library Login</h1>
          <input className={input} placeholder="Username" value={username}
                 onChange={e => setUsername(e.target.value)} required />
          <input className={input} type="password" placeholder="Password" value={password}
                 onChange={e => setPassword(e.target.value)} required />
          {error && <p className="text-sm text-red-600">{error}</p>}
          <button disabled={loading} className="w-full rounded-lg bg-indigo-600 p-3 text-white">
            {loading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>
      </div>
  )
}

function Home() {
  const navigate = useNavigate()
  if (!localStorage.getItem('token')) return <Navigate to="/login" />

  function logout() {
    localStorage.clear()
    navigate('/login')
  }

  return (
      <div className="p-8">
        <h1 className="text-2xl font-bold">Welcome, {localStorage.getItem('role')}</h1>
        <button onClick={logout} className="mt-4 rounded-lg bg-slate-800 px-4 py-2 text-white">Logout</button>
      </div>
  )
}

export default function App() {
  return (
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<Home />} />
        </Routes>
      </BrowserRouter>
  )
}