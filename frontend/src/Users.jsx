import { useEffect, useState } from 'react'
import { api } from './api'

export default function Users() {
    const [page, setPage] = useState(0)
    const [data, setData] = useState(null)
    const [message, setMessage] = useState('')

    function load() {
        api(`/api/users?page=${page}&size=8&sort=id`)
            .then(setData).catch(e => setMessage(e.message))
    }
    useEffect(load, [page])

    async function changeRole(id, role) {
        try {
            await api(`/api/users/${id}/role`, 'PUT', { role })
            setMessage('Role changed')
            load()
        } catch (e) { setMessage(e.message) }
    }

    const button = 'rounded-lg bg-indigo-600 px-3 py-1 text-white disabled:opacity-40'

    return (
        <div className="space-y-4">
            <h1 className="text-2xl font-bold">Users</h1>
            {message && <p className="rounded-lg bg-indigo-50 p-2 text-indigo-800">{message}</p>}
            {!data && !message && <p>Loading...</p>}

            {data?.content.map(u => (
                <div key={u.id} className="flex items-center justify-between rounded-xl bg-white p-4 shadow">
                    <p className="font-semibold">{u.username}</p>
                    <select className="rounded-lg border bg-white p-2" value={u.role}
                            onChange={e => changeRole(u.id, e.target.value)}>
                        <option>MEMBER</option>
                        <option>LIBRARIAN</option>
                        <option>ADMIN</option>
                    </select>
                </div>
            ))}

            <div className="flex gap-3">
                <button className={button} disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
                <button className={button} disabled={!data || page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
            </div>
        </div>
    )
}