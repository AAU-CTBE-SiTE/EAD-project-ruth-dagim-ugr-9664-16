import { useState } from 'react'
import { BrowserRouter, Routes, Route, Navigate, NavLink, useNavigate } from 'react-router-dom'
import { api } from './api'
import Books from './Books'
import Loans from './Loans'
import Users from './Users'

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

// sidebar + the page we are on
function Layout({ page: Page }) {
    const navigate = useNavigate()
    const role = localStorage.getItem('role')
    if (!localStorage.getItem('token')) return <Navigate to="/login" />

    return (
        <div className="flex min-h-screen bg-slate-100">
            <aside className="w-52 space-y-4 bg-slate-800 p-6 text-white">
                <p className="text-xl font-bold">Library</p>
                <NavLink className="block" to="/">Books</NavLink>
                <NavLink className="block" to="/loans">Loans</NavLink>
                {role === 'ADMIN' && <NavLink className="block" to="/users">Users</NavLink>}
                <p className="text-sm text-slate-400">{role}</p>
                <button onClick={() => { localStorage.clear(); navigate('/login') }}>Logout</button>
            </aside>
            <main className="flex-1 p-8">
                <Page staff={role !== 'MEMBER'} />
            </main>
        </div>
    )
}

export default function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<Login />} />
                <Route path="/" element={<Layout key="books" page={Books} />} />
                <Route path="/loans" element={<Layout key="loans" page={Loans} />} />
                <Route path="/users" element={<Layout key="users" page={Users} />} />
            </Routes>
        </BrowserRouter>
    )
}