const BASE = import.meta.env.VITE_API_BASE_URL

export async function api(path, method = 'GET', body) {
    const token = localStorage.getItem('token')
    const headers = { 'Content-Type': 'application/json' }
    if (token) headers.Authorization = `Bearer ${token}`

    const res = await fetch(BASE + path, { method, headers, body: body && JSON.stringify(body) })
    if (res.status === 401 && token) {
        localStorage.clear()
        window.location.href = '/login'
    }
    const text = await res.text()
    const data = text ? JSON.parse(text) : null
    if (!res.ok) throw new Error(data?.detail || 'Something went wrong')
    return data
}