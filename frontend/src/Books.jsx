import { useEffect, useState } from 'react'
import { api } from './api'

export default function Books({ staff }) {
    const [q, setQ] = useState('')
    const [page, setPage] = useState(0)
    const [data, setData] = useState(null)
    const [copies, setCopies] = useState({})
    const [message, setMessage] = useState('')

    function load() {
        api(`/api/books?q=${encodeURIComponent(q)}&page=${page}&size=6`)
            .then(setData).catch(e => setMessage(e.message))
    }
    useEffect(load, [q, page])

    async function run(action, success) {
        try { await action(); setMessage(success) }
        catch (e) { setMessage(e.message) }
    }

    async function showCopies(bookId) {
        const list = await api(`/api/books/${bookId}/copies`)
        setCopies(c => ({ ...c, [bookId]: list }))
    }

    function addBook(e) {
        e.preventDefault()
        const form = e.target
        run(async () => {
            await api('/api/books', 'POST', Object.fromEntries(new FormData(form)))
            form.reset()
            load()
        }, 'Book added')
    }

    const input = 'rounded-lg border border-slate-300 bg-white p-2'
    const button = 'rounded-lg bg-indigo-600 px-3 py-1 text-white disabled:opacity-40'

    return (
        <div className="space-y-4">
            <h1 className="text-2xl font-bold">Books</h1>
            <input className={input + ' w-full'} placeholder="Search by title or author"
                   value={q} onChange={e => { setQ(e.target.value); setPage(0) }} />
            {message && <p className="rounded-lg bg-indigo-50 p-2 text-indigo-800">{message}</p>}

            {staff && (
                <form onSubmit={addBook} className="flex flex-wrap gap-2">
                    <input className={input} name="title" placeholder="Title" required />
                    <input className={input} name="author" placeholder="Author" required />
                    <input className={input} name="category" placeholder="Category" />
                    <button className={button}>Add book</button>
                </form>
            )}

            {!data && <p>Loading...</p>}
            {data?.content.length === 0 && <p>No books found.</p>}

            <div className="grid gap-4 md:grid-cols-3">
                {data?.content.map(book => (
                    <div key={book.id} className="space-y-2 rounded-xl bg-white p-4 shadow">
                        <h2 className="font-semibold">{book.title}</h2>
                        <p className="text-sm text-slate-500">{book.author} · {book.category}</p>
                        <button className={button} onClick={() => run(() => showCopies(book.id), '')}>View copies</button>
                        {staff && (
                            <button className="ml-2 text-indigo-600" onClick={() => run(async () => {
                                await api(`/api/books/${book.id}/copies`, 'POST')
                                await showCopies(book.id)
                            }, 'Copy added')}>+ Copy</button>
                        )}
                        {copies[book.id]?.length === 0 && <p className="text-sm">No copies yet.</p>}
                        {copies[book.id]?.map(copy => (
                            <div key={copy.id} className="flex justify-between text-sm">
                                <span>Copy #{copy.id} · {copy.status}</span>
                                {copy.status === 'AVAILABLE' && (
                                    <button className="text-indigo-600" onClick={() => run(async () => {
                                        await api('/api/loans', 'POST', { copyId: copy.id })
                                        await showCopies(book.id)
                                    }, 'Book reserved')}>Reserve</button>
                                )}
                            </div>
                        ))}
                    </div>
                ))}
            </div>

            <div className="flex gap-3">
                <button className={button} disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
                <button className={button} disabled={!data || page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
            </div>
        </div>
    )
}