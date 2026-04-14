import React, { useState } from 'react'
import { apiGet, apiPost } from '../lib/api'
import type { Booking } from '../lib/types'
import { Toast } from '../components/Toast'

export function AdminCheckinPage() {
  const [busy, setBusy] = useState(false)
  const [toast, setToast] = useState<{ kind: 'error' | 'success' | 'info'; message: string } | null>(null)

  const [phone, setPhone] = useState('')
  const [bookings, setBookings] = useState<Booking[] | null>(null)
  const [selectedBookingId, setSelectedBookingId] = useState<number | ''>('')

  const [fullName, setFullName] = useState('')
  const [roomId, setRoomId] = useState<number>(1)
  const [checkOutDate, setCheckOutDate] = useState<string>(() => new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10))
  const [checkInDate, setCheckInDate] = useState<string>(() => new Date().toISOString().slice(0, 10))
  const [depositAmount, setDepositAmount] = useState<number>(1000000)
  const [rentPrice, setRentPrice] = useState<number>(5000000)
  const [depositPaymentMethod, setDepositPaymentMethod] = useState<'OFFLINE' | 'ONLINE'>('OFFLINE')

  async function findBookings() {
    setToast(null)
    setBusy(true)
    try {
      const data = await apiGet<Booking[]>(`/bookings/search?phone=${encodeURIComponent(phone)}`)
      setBookings(data)
      setSelectedBookingId(data?.[0]?.id ?? '')
      setToast({ kind: 'success', message: `Tìm thấy ${data.length} booking.` })
    } catch (e: any) {
      setBookings(null)
      setSelectedBookingId('')
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  async function checkinExisting() {
    setToast(null)
    setBusy(true)
    try {
      if (!selectedBookingId) throw new Error('Chọn booking trước')
      const resp = await apiPost<any>(`/bookings/${selectedBookingId}/checkin-full`, {
        checkInDate,
        depositPaymentMethod,
      })
      setToast({ kind: 'success', message: `Check-in thành công booking #${resp?.booking?.id ?? selectedBookingId}` })
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  async function createBookingThenCheckin() {
    setToast(null)
    setBusy(true)
    try {
      const resp = await apiPost<any>('/admin/checkins', {
        fullName,
        phone,
        roomId,
        checkOutDate,
        checkInDate,
        depositAmount,
        rentPrice,
        depositPaymentMethod,
      })
      setToast({ kind: 'success', message: `Tạo booking + check-in thành công. Contract #${resp?.contract?.id ?? '—'}` })
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="grid2">
      <div className="card">
        <div className="cardHeader">
          <div>
            <div style={{ fontWeight: 720 }}>Nhận phòng (khách đã có booking)</div>
            <div style={{ color: 'var(--text-muted)', fontSize: 12, marginTop: 4 }}>
              Nhập số điện thoại để tìm booking, sau đó check-in → ký hợp đồng + tạo đặt cọc + tạo invoice.
            </div>
          </div>
        </div>
        <div className="cardBody">
          <div className="row">
            <div>
              <label>Số điện thoại</label>
              <input value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="090..." />
            </div>
            <div>
              <label>Ngày nhận phòng</label>
              <input type="date" value={checkInDate} onChange={(e) => setCheckInDate(e.target.value)} />
            </div>
          </div>
          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Booking</label>
              <select value={selectedBookingId} onChange={(e) => setSelectedBookingId(Number(e.target.value))} disabled={!bookings?.length}>
                {(bookings ?? []).map((b) => (
                  <option key={b.id} value={b.id}>
                    #{b.id} — roomId={b.roomId} — status={b.status}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label>Hình thức đặt cọc</label>
              <select value={depositPaymentMethod} onChange={(e) => setDepositPaymentMethod(e.target.value as any)}>
                <option value="OFFLINE">OFFLINE</option>
                <option value="ONLINE">ONLINE</option>
              </select>
            </div>
          </div>
          <div className="btnRow" style={{ marginTop: 14 }}>
            <button className="btn" onClick={findBookings} disabled={busy}>
              Tìm booking
            </button>
            <button className="btn btnPrimary" onClick={checkinExisting} disabled={busy || !selectedBookingId}>
              Check-in booking đã có
            </button>
          </div>
          {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
        </div>
      </div>

      <div className="card">
        <div className="cardHeader">
          <div>
            <div style={{ fontWeight: 720 }}>Nhận phòng (khách chưa có booking)</div>
            <div style={{ color: 'var(--text-muted)', fontSize: 12, marginTop: 4 }}>
              Admin tạo booking cho khách → check-in ngay (tạo contract/deposit/invoice/occupy room).
            </div>
          </div>
        </div>
        <div className="cardBody">
          <div className="row">
            <div>
              <label>Họ tên</label>
              <input value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Nguyễn Văn A" />
            </div>
            <div>
              <label>Số điện thoại</label>
              <input value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="090..." />
            </div>
          </div>
          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Room ID</label>
              <input type="number" value={roomId} onChange={(e) => setRoomId(Number(e.target.value))} />
            </div>
            <div>
              <label>Ngày trả phòng</label>
              <input type="date" value={checkOutDate} onChange={(e) => setCheckOutDate(e.target.value)} />
            </div>
          </div>
          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Đặt cọc</label>
              <input type="number" value={depositAmount} onChange={(e) => setDepositAmount(Number(e.target.value))} />
            </div>
            <div>
              <label>Giá thuê / tháng</label>
              <input type="number" value={rentPrice} onChange={(e) => setRentPrice(Number(e.target.value))} />
            </div>
          </div>
          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Ngày nhận phòng</label>
              <input type="date" value={checkInDate} onChange={(e) => setCheckInDate(e.target.value)} />
            </div>
            <div>
              <label>Hình thức đặt cọc</label>
              <select value={depositPaymentMethod} onChange={(e) => setDepositPaymentMethod(e.target.value as any)}>
                <option value="OFFLINE">OFFLINE</option>
                <option value="ONLINE">ONLINE</option>
              </select>
            </div>
          </div>

          <div className="btnRow" style={{ marginTop: 14 }}>
            <button className="btn btnPrimary" onClick={createBookingThenCheckin} disabled={busy}>
              Tạo booking + check-in
            </button>
          </div>
          {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
        </div>
      </div>
    </div>
  )
}

