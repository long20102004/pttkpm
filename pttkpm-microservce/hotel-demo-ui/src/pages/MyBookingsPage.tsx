import React, { useEffect, useState } from 'react'
import { apiGet } from '../lib/api'
import type { Booking } from '../lib/types'
import { Toast } from '../components/Toast'
import { Tag } from '../components/Tag'

export function MyBookingsPage() {
  const [busy, setBusy] = useState(false)
  const [toast, setToast] = useState<{ kind: 'error' | 'success' | 'info'; message: string } | null>(null)
  const [bookings, setBookings] = useState<Booking[]>([])

  async function load() {
    setToast(null)
    setBusy(true)
    try {
      const data = await apiGet<Booking[]>('/my/bookings')
      setBookings(data)
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  useEffect(() => {
    void load()
  }, [])

  return (
    <div className="card">
      <div className="cardHeader">
        <div>
          <div style={{ fontWeight: 720 }}>Booking của tôi</div>
          <div style={{ color: 'var(--text-muted)', fontSize: 12, marginTop: 4 }}>
            Sau khi admin nhận phòng, booking sẽ có `contractId` để xem hóa đơn tháng.
          </div>
        </div>
        <button className="btn" onClick={load} disabled={busy}>
          Refresh
        </button>
      </div>
      <div className="cardBody">
        <table className="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Room</th>
              <th>CheckOut</th>
              <th>Status</th>
              <th>Contract</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((b) => (
              <tr key={b.id}>
                <td>
                  <strong>#{b.id}</strong>
                </td>
                <td>{b.roomId}</td>
                <td>{b.checkOutDate}</td>
                <td>
                  {String(b.status).toUpperCase() === 'CHECKED_IN' ? (
                    <Tag kind="ok">CHECKED_IN</Tag>
                  ) : (
                    <Tag kind="warn">{b.status}</Tag>
                  )}
                </td>
                <td>{b.contractId ?? '—'}</td>
              </tr>
            ))}
            {bookings.length === 0 ? (
              <tr>
                <td colSpan={5} style={{ color: 'var(--text-muted)' }}>
                  Chưa có booking.
                </td>
              </tr>
            ) : null}
          </tbody>
        </table>
        {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
      </div>
    </div>
  )
}

