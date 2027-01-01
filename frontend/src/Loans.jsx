import { useEffect, useState } from 'react'
import { api } from './api'

export default function Loans({ staff }) {
    const [status, setStatus] = useState('')
    const [page, setPage] = useState(0)
    const [data, setData] = useState(null)
    const [error, setError] = useState('')

    function load() {
        const filter = status ? `&status=${status}` : ''
        const path = staff ? `/api/loans?page=${page}&size=8${filter}` : `/api/loans/mine?page=${page}&size=8`
        api(path).then(setData).catch(e => setError(e.message))
    }
    useEffect(load, [status, page])

    async function change(id, action) {
        setError('')
        try { await api(`/api/loans/${id}/${action}`, 'PUT'); load() }
        catch (e) { setError(e.message) }
    }

    const button = 'rounded-lg bg-indigo-600 px-3 py-1 text-white disabled:opacity-40'

    return (
        <div className="space-y-4">
            <h1 className="text-2xl font-bold">{staff ? 'All loans' : 'My loans'}</h1>
            {staff && (
                <select className="rounded-lg border bg-white p-2" value={status}
                        onChange={e => { setStatus(e.target.value); setPage(0) }}>
                    <option value="">All</option>
                    <option>RESERVED</option>
                    <option>BORROWED</option>
                    <option>RETURNED</option>
                </select>
            )}
            {error && <p className="text-red-600">{error}</p>}
            {!data && <p>Loading...</p>}
            {data?.content.length === 0 && <p>No loans yet.</p>}

            {data?.content.map(l => (
                <div key={l.id} className="flex items-center justify-between rounded-xl bg-white p-4 shadow">
                    <div>
                        <p className="font-semibold">Loan #{l.id} · Copy #{l.copyId} · {l.username}</p>
                        <p className="text-sm text-slate-500">
                            {l.overdue ? 'OVERDUE' : l.status}
                            {l.dueDate && ` · due ${l.dueDate}`}
                            {l.fine > 0 && ` · fine ${l.fine} birr ${l.finePaid ? '(paid)' : ''}`}
                        </p>
                    </div>
                    {staff && l.status === 'RESERVED' && <button className={button} onClick={() => change(l.id, 'borrow')}>Hand out</button>}
                    {staff && l.status === 'BORROWED' && <button className={button} onClick={() => change(l.id, 'return')}>Return</button>}
                    {staff && l.fine > 0 && !l.finePaid && <button className={button} onClick={() => change(l.id, 'pay')}>Mark paid</button>}
                </div>
            ))}

            <div className="flex gap-3">
                <button className={button} disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
                <button className={button} disabled={!data || page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
            </div>
        </div>
    )
}