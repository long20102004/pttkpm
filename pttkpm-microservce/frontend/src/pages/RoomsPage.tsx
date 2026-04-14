import React, { useEffect, useMemo, useState } from 'react'
import { apiGet, apiPost } from '../lib/api'
import type { Booking, Room } from '../lib/types'
import { Toast } from '../components/Toast'
import { Tag } from '../components/Tag'

export function RoomsPage() {
  const [rooms, setRooms] = useState<Room[]>([])
  const [status, setStatus] = useState<string>('AVAILABLE')
  const [busy, setBusy] = useState(false)
  const [toast, setToast] = useState<{ kind: 'error' | 'success' | 'info'; message: string } | null>(null)

  const [roomId, setRoomId] = useState<number | ''>('')
  const [checkOutDate, setCheckOutDate] = useState<string>(() => new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10))
  const [depositAmount, setDepositAmount] = useState<number>(1000000)
  const [rentPrice, setRentPrice] = useState<number>(5000000)

  const selectedRoom = useMemo(() => rooms.find((r) => r.id === roomId) ?? null, [rooms, roomId])

  async function load() {
    setToast(null)
    setBusy(true)
    try {
      const qs = status ? `?status=${encodeURIComponent(status)}` : ''
      const data = await apiGet<Room[]>(`/rooms${qs}`)
      setRooms(data)
      if (data.length && roomId === '') setRoomId(data[0].id)
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  async function bookOnline() {
    setToast(null)
    setBusy(true)
    try {
      if (!roomId) throw new Error('Chọn phòng trước')
      const booking = await apiPost<Booking>('/bookings/online', {
        roomId,
        checkOutDate,
        depositAmount,
        rentPrice,
      })
      setToast({ kind: 'success', message: `Đặt phòng thành công. Booking #${booking.id}` })
      await load()
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  useEffect(() => {
    void load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status])

  return (
    <div className="grid2">
      <div className="card">
        <div className="cardHeader">
          <div style={{ fontWeight: 720 }}>Danh sách phòng</div>
          <div className="btnRow">
            <select value={status} onChange={(e) => setStatus(e.target.value)} disabled={busy}>
              <option value="AVAILABLE">AVAILABLE</option>
              <option value="OCCUPIED">OCCUPIED</option>
              <option value="">ALL</option>
            </select>
            <button className="btn" onClick={load} disabled={busy}>
              Refresh
            </button>
          </div>
        </div>
        <div className="cardBody">
          <table className="table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Room</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {rooms.map((r) => (
                <tr key={r.id} onClick={() => setRoomId(r.id)} style={{ cursor: 'pointer' }}>
                  <td>
                    <strong>{r.id}</strong>
                  </td>
                  <td>{r.roomNumber}</td>
                  <td>
                    {String(r.status).toUpperCase() === 'AVAILABLE' ? (
                      <Tag kind="ok">AVAILABLE</Tag>
                    ) : (
                      <Tag kind="warn">{r.status}</Tag>
                    )}
                  </td>
                </tr>
              ))}
              {rooms.length === 0 ? (
                <tr>
                  <td colSpan={3} style={{ color: 'var(--muted)' }}>
                    Không có dữ liệu.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
          {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
        </div>
      </div>

      <div className="card">
        <div className="cardHeader">
          <div>
            <div style={{ fontWeight: 720 }}>Đặt phòng online</div>
            <div style={{ color: 'var(--muted)', fontSize: 12, marginTop: 4 }}>
              Chọn phòng AVAILABLE rồi tạo booking online (gắn theo tài khoản hiện tại).
            </div>
          </div>
        </div>
        <div className="cardBody">
          <div className="row">
            <div>
              <label>Phòng</label>
              <select value={roomId} onChange={(e) => setRoomId(Number(e.target.value))} disabled={busy}>
                {rooms.map((r) => (
                  <option key={r.id} value={r.id}>
                    #{r.id} — {r.roomNumber} ({r.status})
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label>Ngày trả phòng (checkOutDate)</label>
              <input type="date" value={checkOutDate} onChange={(e) => setCheckOutDate(e.target.value)} disabled={busy} />
            </div>
          </div>
          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Đặt cọc (depositAmount)</label>
              <input
                type="number"
                value={depositAmount}
                onChange={(e) => setDepositAmount(Number(e.target.value))}
                disabled={busy}
              />
            </div>
            <div>
              <label>Giá thuê / tháng (rentPrice)</label>
              <input type="number" value={rentPrice} onChange={(e) => setRentPrice(Number(e.target.value))} disabled={busy} />
            </div>
          </div>

          {selectedRoom ? (
            <div style={{ marginTop: 12, color: 'var(--muted)', fontSize: 13 }}>
              Đang chọn: <strong style={{ color: 'var(--text)' }}>{selectedRoom.roomNumber}</strong> — {selectedRoom.status}
            </div>
          ) : null}

          <div className="btnRow" style={{ marginTop: 14 }}>
            <button className="btn btnPrimary" onClick={bookOnline} disabled={busy}>
              Tạo booking online
            </button>
          </div>
          {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
        </div>
      </div>
    </div>
  )
}

