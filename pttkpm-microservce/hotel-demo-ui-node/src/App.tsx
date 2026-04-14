import { useEffect, useMemo, useRef, useState } from 'react'

type ToastType = 'success' | 'error' | 'info'

type ToastState = {
  type: ToastType
  title: string
  message?: string
} | null

type RoomAssetCategory = 'FURNITURE' | 'ELECTRONICS' | 'OTHER'
type RoomAssetCondition = 'GOOD' | 'NEEDS_REPAIR' | 'DAMAGED'

type RoomAsset = {
  id: number
  roomId: number
  name: string
  category: RoomAssetCategory
  quantity: number
  assetCondition: RoomAssetCondition
  notes?: string | null
}

type InitializeDefaultsResponse = {
  roomId: number
  createdCount: number
  assets: RoomAsset[]
}

type DepositPaymentMethod = 'OFFLINE' | 'ONLINE'

type RoomStatus = 'AVAILABLE' | 'OCCUPIED' | 'MAINTENANCE' | string

type Room = {
  id: number
  roomNumber: string
  status: RoomStatus
  currentCustomerId?: number | null
  contractId?: number | null
}

type BookingStatus = 'CONFIRMED' | 'CHECKED_IN' | string
type Booking = {
  id: number
  customerId: number
  roomId: number
  checkOutDate: string
  depositAmount: number
  rentPrice: number
  status: BookingStatus
  contractId?: number | null
  invoiceId?: number | null
}

type Customer = {
  id: number
  fullName: string
  phone: string
}

function formatError(e: unknown) {
  if (!e) return 'Unknown error'
  if (typeof e === 'string') return e
  if (e instanceof Error) return e.message
  try {
    return JSON.stringify(e)
  } catch {
    return String(e)
  }
}

async function httpJson<T>(url: string, opts?: { method?: string; body?: unknown; headers?: Record<string, string> }) {
  const res = await fetch(url, {
    method: opts?.method ?? 'GET',
    headers: {
      'Content-Type': 'application/json',
      ...(opts?.headers ?? {}),
    },
    body: opts?.body === undefined ? undefined : JSON.stringify(opts.body),
  })

  const text = await res.text()
  let data: unknown
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = text
  }

  if (!res.ok) {
    const maybe = data as any
    const msg =
      (maybe && typeof maybe === 'object' && 'message' in maybe && String(maybe.message)) ||
      (typeof data === 'string' && data) ||
      `HTTP ${res.status} ${res.statusText}`
    const err = new Error(msg)
    ;(err as any).status = res.status
    ;(err as any).data = data
    throw err
  }

  return data as T
}

function Toast({ toast, onClose }: { toast: ToastState; onClose: () => void }) {
  if (!toast) return null
  const bg =
    toast.type === 'success'
      ? 'rgba(34,197,94,.18)'
      : toast.type === 'error'
        ? 'rgba(239,68,68,.18)'
        : 'rgba(59,130,246,.18)'
  const border =
    toast.type === 'success'
      ? 'rgba(34,197,94,.45)'
      : toast.type === 'error'
        ? 'rgba(239,68,68,.45)'
        : 'rgba(59,130,246,.45)'

  return (
    <div className="position-fixed bottom-0 end-0 p-3" style={{ zIndex: 1050, maxWidth: 520 }}>
      <div className="card" style={{ background: bg, borderColor: border }}>
        <div className="card-body d-flex gap-3 align-items-start">
          <div className="flex-grow-1">
            <div className="fw-semibold">{toast.title}</div>
            {toast.message ? (
              <div className="small mt-1" style={{ opacity: 0.95 }}>
                {toast.message}
              </div>
            ) : null}
          </div>
          <button className="btn btn-sm btn-outline-light" onClick={onClose} type="button">
            Đóng
          </button>
        </div>
      </div>
    </div>
  )
}

function CheckinModule({
  apiBase,
  pushToast,
}: {
  apiBase: string
  pushToast: (t: Exclude<ToastState, null>) => void
}) {
  const [fullName, setFullName] = useState('')
  const [phone, setPhone] = useState('')
  const [checkInDate, setCheckInDate] = useState(new Date().toISOString().slice(0, 10))
  const [loading, setLoading] = useState(false)
  const [customer, setCustomer] = useState<Customer | null>(null)
  const [bookings, setBookings] = useState<Booking[]>([])
  const [selectedBookingId, setSelectedBookingId] = useState<number | null>(null)
  const [checkinResponse, setCheckinResponse] = useState<any>(null)
  const [depositMethod, setDepositMethod] = useState<DepositPaymentMethod>('OFFLINE')
  const [showContractPreview, setShowContractPreview] = useState(false)

  const [selectedRoom, setSelectedRoom] = useState<Room | null>(null)
  const [roomLoading, setRoomLoading] = useState(false)

  const selectedBooking = useMemo(
    () => (selectedBookingId ? bookings.find((b) => b.id === selectedBookingId) ?? null : null),
    [bookings, selectedBookingId],
  )

  const bookingAlreadyCheckedIn = selectedBooking ? String(selectedBooking.status) === 'CHECKED_IN' : false

  async function loadRoomById(roomId: number) {
    if (!roomId) return
    setRoomLoading(true)
    try {
      const r = await httpJson<Room>(`${apiBase}/rooms/${roomId}`)
      setSelectedRoom(r)
    } catch {
      setSelectedRoom(null)
    } finally {
      setRoomLoading(false)
    }
  }

  useEffect(() => {
    if (selectedBooking?.roomId) void loadRoomById(selectedBooking.roomId)

  }, [selectedBookingId])

  async function searchCustomerAndBookings() {
    const p = phone.trim()
    if (!p) {
      pushToast({ type: 'error', title: 'Thiếu số điện thoại' })
      return
    }
    setLoading(true)
    setCustomer(null)
    setBookings([])
    setSelectedBookingId(null)
    setCheckinResponse(null)
    setShowContractPreview(false)
    try {
      const c = await httpJson<Customer>(`${apiBase}/customers/by-phone?phone=${encodeURIComponent(p)}`)
      setCustomer(c)
      const list = await httpJson<Booking[]>(`${apiBase}/bookings?customerId=${c.id}`)
      setBookings(Array.isArray(list) ? list : [])
    } catch (e) {
      const err: any = e
      if (err?.status === 404) {
        pushToast({ type: 'info', title: 'Chưa có khách hàng', message: 'Bạn có thể tạo khách hàng và booking.' })
      } else {
        pushToast({ type: 'error', title: 'Tìm khách thất bại', message: formatError(e) })
      }
    } finally {
      setLoading(false)
    }
  }

  const [createBookingForm, setCreateBookingForm] = useState(() => ({
    checkOutDate: new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10),
    depositAmount: 0,
    rentPrice: 0,
  }))

  const [showBookingModal, setShowBookingModal] = useState(false)

  const [roomPickMode, setRoomPickMode] = useState<'number' | 'id'>('number')
  const [roomPickQuery, setRoomPickQuery] = useState('')
  const [pickedRoom, setPickedRoom] = useState<Room | null>(null)

  async function searchRoomForBooking() {
    const q = roomPickQuery.trim()
    if (!q) return
    setRoomLoading(true)
    setPickedRoom(null)
    try {
      const r =
        roomPickMode === 'id'
          ? await httpJson<Room>(`${apiBase}/rooms/${encodeURIComponent(q)}`)
          : await httpJson<Room>(`${apiBase}/rooms/by-number/${encodeURIComponent(q)}`)
      setPickedRoom(r)
    } catch (e) {
      pushToast({ type: 'error', title: 'Không tìm thấy phòng', message: formatError(e) })
    } finally {
      setRoomLoading(false)
    }
  }

  async function createBooking() {
    if (!customer) {
      pushToast({ type: 'error', title: 'Chưa có khách hàng' })
      return
    }
    if (!pickedRoom) {
      pushToast({ type: 'error', title: 'Chưa chọn phòng' })
      return
    }
    if (String(pickedRoom.status) === 'OCCUPIED') {
      pushToast({ type: 'error', title: 'Phòng đang có người' })
      return
    }
    if (!createBookingForm.checkOutDate) {
      pushToast({ type: 'error', title: 'Thiếu ngày trả phòng' })
      return
    }
    setLoading(true)
    try {
      const b = await httpJson<Booking>(`${apiBase}/bookings`, {
        method: 'POST',
        body: {
          customerId: customer.id,
          roomId: pickedRoom.id,
          checkOutDate: createBookingForm.checkOutDate,
          depositAmount: Number(createBookingForm.depositAmount),
          rentPrice: Number(createBookingForm.rentPrice),
        },
      })
      pushToast({ type: 'success', title: 'Đã tạo booking' })
      const next = [b, ...bookings]
      setBookings(next)
      setSelectedBookingId(b.id)
    } catch (e) {
      pushToast({ type: 'error', title: 'Tạo booking thất bại', message: formatError(e) })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    setCheckinResponse(null)
    setShowContractPreview(false)

  }, [selectedBookingId])

  async function submitCheckin() {
    if (!selectedBookingId || !selectedBooking) {
      pushToast({ type: 'error', title: 'Chưa chọn booking' })
      return
    }
    if (!checkInDate) {
      pushToast({ type: 'error', title: 'Thiếu ngày nhận phòng' })
      return
    }
    if (bookingAlreadyCheckedIn) {
      pushToast({ type: 'error', title: 'Booking đã check-in' })
      return
    }
    setLoading(true)
    setCheckinResponse(null)
    try {
      const resp = await httpJson<any>(`${apiBase}/bookings/${selectedBookingId}/checkin-full`, {
        method: 'POST',
        body: { checkInDate, depositPaymentMethod: depositMethod, depositAmount: Number(createBookingForm.depositAmount) },
      })
      setCheckinResponse(resp)
      setShowContractPreview(true)
      pushToast({ type: 'success', title: 'Đã lưu hợp đồng và nhận phòng' })
    } catch (e) {
      pushToast({ type: 'error', title: 'Nhận phòng thất bại', message: formatError(e) })
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="card">
      <div className="card-body">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
          <div>
            <div className="h5 mb-0">Module: Nhận phòng</div>
          </div>
        </div>

        <div className="card mb-3">
          <div className="card-body">
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
              <div>
                <div className="fw-semibold">Phòng</div>
                <div className="small small-muted">
                  {selectedRoom ? (
                    <>
                      <span className="code">#{selectedRoom.id}</span> ({selectedRoom.roomNumber}) • Trạng thái:{' '}
                      <span className="code">{String(selectedRoom.status)}</span>
                    </>
                  ) : roomLoading ? (
                    'Đang tải...'
                  ) : selectedBooking ? (
                    <>
                      roomId=<span className="code">{selectedBooking.roomId}</span>
                    </>
                  ) : (
                    'Chưa có phòng.'
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="card mb-3">
          <div className="card-body">
            <div className="fw-semibold mb-2">Thông tin khách hàng</div>
            <div className="row g-3 align-items-end">
              <div className="col-md-4">
                <label className="form-label">Họ tên</label>
                <input className="form-control" value={fullName} onChange={(e) => setFullName(e.target.value)} />
              </div>
              <div className="col-md-4">
                <label className="form-label">Số điện thoại</label>
                <input className="form-control code" value={phone} onChange={(e) => setPhone(e.target.value)} />
              </div>
              <div className="col-md-4 d-flex gap-2">
                <button className="btn btn-outline-light w-50" type="button" onClick={() => void searchCustomerAndBookings()} disabled={loading}>
                  Tìm khách
                </button>
              </div>
            </div>
            {customer ? (
              <div className="small small-muted mt-2">
                customerId=<span className="code">{customer.id}</span> • {customer.fullName} • <span className="code">{customer.phone}</span>
              </div>
            ) : (
              <div className="small small-muted mt-2">Chưa chọn khách hàng.</div>
            )}
          </div>
        </div>

        {customer ? (
          <div className="card mb-3">
            <div className="card-body">
              <div className="fw-semibold mb-2">Booking của khách</div>
              {bookings.length === 0 ? (
                <div className="small small-muted">Chưa có booking.</div>
              ) : (
                <div className="table-responsive">
                  <table className="table table-sm align-middle mb-0">
                    <thead>
                      <tr>
                        <th className="code">ID</th>
                        <th className="code">roomId</th>
                        <th className="code">checkOut</th>
                        <th className="code">deposit</th>
                        <th className="code">rentPrice</th>
                        <th className="code">status</th>
                        <th style={{ width: 120 }} />
                      </tr>
                    </thead>
                    <tbody>
                      {bookings.map((b) => (
                        <tr key={b.id}>
                          <td className="code">{b.id}</td>
                          <td className="code">{b.roomId}</td>
                          <td className="code">{b.checkOutDate}</td>
                          <td className="code">{b.depositAmount}</td>
                          <td className="code">{b.rentPrice}</td>
                          <td className="code">{String(b.status)}</td>
                          <td className="text-end">
                            <button className="btn btn-sm btn-outline-light" type="button" onClick={() => setSelectedBookingId(b.id)}>
                              Chọn
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        ) : null}

        {customer ? (
          <div className="d-flex justify-content-end mb-3">
            <button className="btn btn-primary" type="button" onClick={() => setShowBookingModal(true)}>
              Đặt phòng
            </button>
          </div>
        ) : null}

        {showBookingModal ? (
          <div
            className="position-fixed top-0 start-0 w-100 h-100"
            style={{ background: 'rgba(0,0,0,.55)', zIndex: 1050 }}
            onClick={() => setShowBookingModal(false)}
          >
            <div className="container h-100 d-flex align-items-center justify-content-center" onClick={(e) => e.stopPropagation()}>
              <div className="card" style={{ width: 'min(900px, 96vw)' }}>
                <div className="card-body">
                  <div className="d-flex justify-content-between align-items-center mb-2">
                    <div className="fw-semibold">Đặt phòng</div>
                    <button className="btn btn-sm btn-outline-light" type="button" onClick={() => setShowBookingModal(false)}>
                      Đóng
                    </button>
                  </div>

                  <div className="row g-3 align-items-end mb-3">
                    <div className="col-md-4">
                      <label className="form-label">{roomPickMode === 'number' ? 'Số phòng' : 'Room ID'}</label>
                      <input className="form-control code" value={roomPickQuery} onChange={(e) => setRoomPickQuery(e.target.value)} />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label">Tìm theo</label>
                      <select className="form-select code" value={roomPickMode} onChange={(e) => setRoomPickMode(e.target.value as 'number' | 'id')}>
                        <option value="number">Số phòng</option>
                        <option value="id">Room ID</option>
                      </select>
                    </div>
                    <div className="col-md-4">
                      <button className="btn btn-outline-light w-100" type="button" onClick={() => void searchRoomForBooking()} disabled={loading || roomLoading}>
                        {roomLoading ? 'Đang tìm...' : 'Tìm phòng'}
                      </button>
                    </div>
                    <div className="col-md-12">
                      {pickedRoom ? (
                        <div className="small small-muted">
                          Phòng đã chọn: <span className="code">{pickedRoom.roomNumber}</span> • Trạng thái: <span className="code">{String(pickedRoom.status)}</span>
                        </div>
                      ) : (
                        <div className="small small-muted">Chưa chọn phòng.</div>
                      )}
                    </div>
                    {pickedRoom && String(pickedRoom.status) === 'OCCUPIED' ? (
                      <div className="col-md-12">
                        <div
                          className="alert alert-warning mb-0"
                          role="alert"
                          style={{ background: 'rgba(245,158,11,.12)', borderColor: 'rgba(245,158,11,.25)', color: '#fde68a' }}
                        >
                          Phòng đang <span className="code">OCCUPIED</span> nên không thể đặt phòng.
                        </div>
                      </div>
                    ) : null}
                  </div>

                  <div className="row g-3 align-items-end">
                    <div className="col-md-4">
                      <label className="form-label">Ngày trả phòng</label>
                      <input
                        className="form-control code"
                        type="date"
                        value={createBookingForm.checkOutDate}
                        onChange={(e) => setCreateBookingForm((f) => ({ ...f, checkOutDate: e.target.value }))}
                      />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label">Tiền cọc</label>
                      <input
                        className="form-control code"
                        value={createBookingForm.depositAmount}
                        onChange={(e) => setCreateBookingForm((f) => ({ ...f, depositAmount: Number(e.target.value) }))}
                        inputMode="numeric"
                      />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label">Giá tiền / tháng</label>
                      <input
                        className="form-control code"
                        value={createBookingForm.rentPrice}
                        onChange={(e) => setCreateBookingForm((f) => ({ ...f, rentPrice: Number(e.target.value) }))}
                        inputMode="numeric"
                      />
                    </div>
                    <div className="col-md-2">
                      <button
                        className="btn btn-success w-100"
                        type="button"
                        onClick={async () => {
                          await createBooking()
                          setShowBookingModal(false)
                        }}
                        disabled={loading || !customer || !pickedRoom || String(pickedRoom.status) === 'OCCUPIED'}
                      >
                        Xác nhận
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        ) : null}

        {selectedBooking ? (
          <div className="card">
            <div className="card-body">
              <div className="fw-semibold mb-2">Nhận phòng</div>

              <hr style={{ borderColor: 'rgba(148,163,184,0.22)' }} />

              <div className="row g-3">
                <div className="col-md-3">
                  <label className="form-label">Ngày check-in</label>
                  <input className="form-control code" type="date" value={checkInDate} onChange={(e) => setCheckInDate(e.target.value)} disabled={loading} />
                </div>
                <div className="col-md-3">
                  <label className="form-label">Ngày check-out</label>
                  <input className="form-control code" value={selectedBooking.checkOutDate} readOnly />
                </div>
                <div className="col-md-2">
                  <label className="form-label">Số phòng</label>
                  <input className="form-control code" value={selectedRoom?.roomNumber ?? ''} readOnly />
                </div>
                <div className="col-md-4">
                  <label className="form-label">Số tiền cọc</label>
                  <input
                    className="form-control code"
                    value={createBookingForm.depositAmount}
                    onChange={(e) => setCreateBookingForm((f) => ({ ...f, depositAmount: Number(e.target.value) }))}
                    inputMode="numeric"
                    disabled={loading}
                  />
                </div>
                <div className="col-md-3">
                  <label className="form-label">Thanh toán</label>
                  <select className="form-select code" value={depositMethod} onChange={(e) => setDepositMethod(e.target.value as DepositPaymentMethod)} disabled={loading}>
                    <option value="OFFLINE">OFFLINE</option>
                    <option value="ONLINE">ONLINE</option>
                  </select>
                </div>
                {depositMethod === 'ONLINE' ? (
                  <div className="col-md-12">
                    <div className="card">
                      <div className="card-body d-flex flex-wrap gap-3 align-items-center">
                        <div style={{ width: 180, height: 180, background: '#fff', borderRadius: 8, overflow: 'hidden' }}>
                          <img
                            alt="QR"
                            style={{ width: 180, height: 180 }}
                            src={`https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=${encodeURIComponent(
                              `DEPOSIT:${customer?.phone ?? ''}:${createBookingForm.depositAmount}:${selectedBooking.id}`,
                            )}`}
                          />
                        </div>
                        <div className="small small-muted">
                          Quét QR để thanh toán cọc. Sau khi chuyển khoản xong, bấm <span className="fw-semibold">Xác nhận</span>.
                        </div>
                      </div>
                    </div>
                  </div>
                ) : null}

                <div className="col-md-12 d-flex justify-content-center mt-2">
                  <button
                    className="btn btn-success px-5"
                    type="button"
                    onClick={() => setShowContractPreview(true)}
                    disabled={loading || !selectedBookingId || bookingAlreadyCheckedIn}
                  >
                    Xác nhận
                  </button>
                </div>
              </div>

              {!bookingAlreadyCheckedIn ? null : (
                <div className="alert alert-warning mt-3 mb-0" role="alert" style={{ background: 'rgba(245,158,11,.12)', borderColor: 'rgba(245,158,11,.25)', color: '#fde68a' }}>
                  Booking đã CHECKED_IN.
                </div>
              )}
            </div>
          </div>
        ) : null}

        {showContractPreview || checkinResponse ? (
          <div className="card mt-3">
            <div className="card-body" style={{ color: '#e5e7eb' }}>
              <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                <div className="fw-semibold">Hợp đồng</div>
                <div className="d-flex gap-2">
                  {checkinResponse?.contract ? (
                    <button
                      className="btn btn-outline-light"
                      type="button"
                      onClick={() => {
                        const c = checkinResponse?.contract
                        if (!c) return
                        const html = `
                      <html>
                        <head><title>Hợp đồng</title><meta charset="utf-8"/></head>
                        <body>
                          <h2>Hợp đồng thuê phòng</h2>
                          <p>Khách hàng: ${customer?.fullName ?? ''} (${customer?.phone ?? ''})</p>
                          <p>Phòng: ${selectedRoom?.roomNumber ?? ''}</p>
                          <p>Thời hạn: ${c.startDate} - ${c.endDate}</p>
                          <p>Tiền cọc: ${c.depositAmount}</p>
                          <p>Giá tiền / tháng: ${c.totalAmount}</p>
                          <hr/>
                          <p>Bên A (Chủ trọ) ký: ____________________</p>
                          <p>Bên B (Khách) ký: ______________________</p>
                          <script>window.print();</script>
                        </body>
                      </html>
                    `
                        const w = window.open('', '_blank')
                        if (!w) return
                        w.document.open()
                        w.document.write(html)
                        w.document.close()
                      }}
                    >
                      In hợp đồng
                    </button>
                  ) : null}
                </div>
              </div>

              <div className="row g-3">
                <div className="col-md-4">
                  <div className="small" style={{ color: 'rgba(229,231,235,.78)' }}>
                    Khách hàng
                  </div>
                  <div className="fw-semibold">{customer?.fullName ?? ''}</div>
                  <div className="code">{customer?.phone ?? ''}</div>
                </div>
                <div className="col-md-4">
                  <div className="small" style={{ color: 'rgba(229,231,235,.78)' }}>
                    Phòng
                  </div>
                  <div className="fw-semibold">{selectedRoom?.roomNumber ?? ''}</div>
                </div>
                <div className="col-md-4">
                  <div className="small" style={{ color: 'rgba(229,231,235,.78)' }}>
                    Thời hạn
                  </div>
                  <div className="code">
                    {(checkinResponse?.contract?.startDate ?? (checkInDate || ''))} →{' '}
                    {checkinResponse?.contract?.endDate ?? selectedBooking?.checkOutDate ?? ''}
                  </div>
                </div>
                <div className="col-md-4">
                  <div className="small" style={{ color: 'rgba(229,231,235,.78)' }}>
                    Tiền cọc
                  </div>
                  <div className="code">{checkinResponse?.contract?.depositAmount ?? (Number(createBookingForm.depositAmount) || 0)}</div>
                </div>
                <div className="col-md-4">
                  <div className="small" style={{ color: 'rgba(229,231,235,.78)' }}>
                    Giá tiền / tháng
                  </div>
                  <div className="code">{checkinResponse?.contract?.totalAmount ?? (selectedBooking ? selectedBooking.rentPrice : 0)}</div>
                </div>
                <div className="col-md-4">
                  <div className="small" style={{ color: 'rgba(229,231,235,.78)' }}>
                    Thanh toán
                  </div>
                  <div className="code">{depositMethod}</div>
                </div>
              </div>

              {!checkinResponse ? (
                <div className="d-flex justify-content-center mt-3">
                  <button
                    className="btn btn-success px-5"
                    type="button"
                    onClick={() => void submitCheckin()}
                    disabled={loading || !selectedBookingId || bookingAlreadyCheckedIn}
                  >
                    Xác nhận (lưu hợp đồng)
                  </button>
                </div>
              ) : null}
            </div>
          </div>
        ) : null}
      </div>
    </div>
  )
}

const ASSET_CATEGORIES: RoomAssetCategory[] = ['FURNITURE', 'ELECTRONICS', 'OTHER']
const ASSET_CONDITIONS: RoomAssetCondition[] = ['GOOD', 'NEEDS_REPAIR', 'DAMAGED']

function RoomAssetsModule({
  apiBase,
  pushToast,
  room,
}: {
  apiBase: string
  pushToast: (t: Exclude<ToastState, null>) => void
  room: Room
}) {
  const [roomId, setRoomId] = useState(String(room.id))
  const [loading, setLoading] = useState(false)
  const [assets, setAssets] = useState<RoomAsset[]>([])
  const [selected, setSelected] = useState<RoomAsset | null>(null)
  const [mode, setMode] = useState<'none' | 'create' | 'edit'>('none')

  const emptyForm = useMemo(
    () => ({
      name: '',
      category: 'OTHER' as RoomAssetCategory,
      quantity: 1,
      assetCondition: 'GOOD' as RoomAssetCondition,
      notes: '',
    }),
    [],
  )

  const [form, setForm] = useState(emptyForm)

  function parseRoomId() {
    const id = Number.parseInt(roomId, 10)
    return Number.isFinite(id) && id > 0 ? id : null
  }

  async function refresh() {
    const id = parseRoomId()
    if (!id) {
      pushToast({ type: 'error', title: 'RoomId không hợp lệ' })
      return
    }
    setLoading(true)
    try {
      const data = await httpJson<RoomAsset[]>(`${apiBase}/rooms/${id}/assets`)
      setAssets(Array.isArray(data) ? data : [])
    } catch (e) {
      pushToast({ type: 'error', title: 'Không tải được tài sản', message: formatError(e) })
      setAssets([])
    } finally {
      setLoading(false)
    }
  }

  async function initDefaults() {
    const id = parseRoomId()
    if (!id) {
      pushToast({ type: 'error', title: 'RoomId không hợp lệ' })
      return
    }
    setLoading(true)
    try {
      const data = await httpJson<InitializeDefaultsResponse>(`${apiBase}/rooms/${id}/assets/initialize-defaults`, { method: 'POST' })
      pushToast({ type: 'success', title: 'Khởi tạo tài sản mặc định', message: `createdCount=${data?.createdCount ?? '?'}` })
      await refresh()
    } catch (e) {
      pushToast({ type: 'error', title: 'Khởi tạo mặc định thất bại', message: formatError(e) })
    } finally {
      setLoading(false)
    }
  }

  function openCreate() {
    setMode('create')
    setSelected(null)
    setForm(emptyForm)
  }

  function openEdit(asset: RoomAsset) {
    setMode('edit')
    setSelected(asset)
    setForm({
      name: asset.name ?? '',
      category: asset.category ?? 'OTHER',
      quantity: asset.quantity ?? 1,
      assetCondition: asset.assetCondition ?? 'GOOD',
      notes: asset.notes ?? '',
    })
  }

  function closeForm() {
    setMode('none')
    setSelected(null)
    setForm(emptyForm)
  }

  async function save() {
    const id = parseRoomId()
    if (!id) {
      pushToast({ type: 'error', title: 'RoomId không hợp lệ' })
      return
    }
    if (!form.name.trim()) {
      pushToast({ type: 'error', title: 'Thiếu tên tài sản' })
      return
    }
    const qty = Number.parseInt(String(form.quantity), 10)
    if (!Number.isFinite(qty) || qty <= 0) {
      pushToast({ type: 'error', title: 'Số lượng không hợp lệ' })
      return
    }

    setLoading(true)
    try {
      if (mode === 'create') {
        await httpJson(`${apiBase}/rooms/${id}/assets`, { method: 'POST', body: { ...form, quantity: qty } })
        pushToast({ type: 'success', title: 'Đã thêm tài sản' })
      } else if (mode === 'edit' && selected?.id) {
        await httpJson(`${apiBase}/room-assets/${selected.id}`, { method: 'PUT', body: { ...form, quantity: qty } })
        pushToast({ type: 'success', title: 'Đã cập nhật tài sản' })
      }
      closeForm()
      await refresh()
    } catch (e) {
      pushToast({ type: 'error', title: 'Lưu thất bại', message: formatError(e) })
    } finally {
      setLoading(false)
    }
  }

  async function remove(asset: RoomAsset) {
    const ok = window.confirm(`Xóa tài sản #${asset.id} (${asset.name})?`)
    if (!ok) return
    setLoading(true)
    try {
      await httpJson(`${apiBase}/room-assets/${asset.id}`, { method: 'DELETE' })
      pushToast({ type: 'success', title: 'Đã xóa tài sản' })
      await refresh()
    } catch (e) {
      pushToast({ type: 'error', title: 'Xóa thất bại', message: formatError(e) })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void refresh()

  }, [])

  return (
    <div className="card">
      <div className="card-body">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
          <div>
            <div className="h5 mb-0">Module: Quản lý tài sản phòng</div>
          </div>
        </div>

        <div className="card mb-3">
          <div className="card-body">
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
              <div>
                <div className="fw-semibold">
                  Phòng đã chọn: <span className="code">#{room.id}</span> ({room.roomNumber})
                </div>
                <div className="small small-muted">
                  Trạng thái: <span className="code">{String(room.status)}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row g-3 mt-1 align-items-end">
          <div className="col-md-3">
            <label className="form-label">Room ID</label>
            <input className="form-control code" value={roomId} onChange={(e) => setRoomId(e.target.value)} inputMode="numeric" />
          </div>
          <div className="col-md-9 d-flex flex-wrap gap-2">
            <button className="btn btn-outline-light" onClick={initDefaults} disabled={loading} type="button">
              Khởi tạo mặc định
            </button>
            <button className="btn btn-primary" onClick={openCreate} disabled={loading} type="button">
              Thêm tài sản
            </button>
          </div>
        </div>

        {mode !== 'none' ? (
          <div className="card mt-3">
            <div className="card-body">
              <div className="d-flex justify-content-between align-items-center">
                <div className="fw-semibold">{mode === 'create' ? 'Thêm tài sản' : `Sửa tài sản #${selected?.id ?? ''}`}</div>
                <button className="btn btn-sm btn-outline-light" onClick={closeForm} type="button">
                  Đóng
                </button>
              </div>

              <div className="row g-3 mt-1">
                <div className="col-md-4">
                  <label className="form-label">Tên</label>
                  <input className="form-control" value={form.name} onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))} />
                </div>
                <div className="col-md-3">
                  <label className="form-label">Loại</label>
                  <select
                    className="form-select code"
                    value={form.category}
                    onChange={(e) => setForm((f) => ({ ...f, category: e.target.value as RoomAssetCategory }))}
                  >
                    {ASSET_CATEGORIES.map((c) => (
                      <option key={c} value={c}>
                        {c}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="col-md-2">
                  <label className="form-label">Số lượng</label>
                  <input
                    className="form-control code"
                    value={form.quantity}
                    onChange={(e) => setForm((f) => ({ ...f, quantity: Number(e.target.value) }))}
                    inputMode="numeric"
                  />
                </div>
                <div className="col-md-3">
                  <label className="form-label">Tình trạng</label>
                  <select
                    className="form-select code"
                    value={form.assetCondition}
                    onChange={(e) => setForm((f) => ({ ...f, assetCondition: e.target.value as RoomAssetCondition }))}
                  >
                    {ASSET_CONDITIONS.map((c) => (
                      <option key={c} value={c}>
                        {c}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="col-md-12">
                  <label className="form-label">Ghi chú</label>
                  <input
                    className="form-control"
                    value={form.notes}
                    onChange={(e) => setForm((f) => ({ ...f, notes: e.target.value }))}
                    placeholder="(optional)"
                  />
                </div>
                <div className="col-md-12 d-flex gap-2">
                  <button className="btn btn-primary" onClick={save} disabled={loading} type="button">
                    {loading ? 'Đang lưu...' : 'Lưu'}
                  </button>
                  <button className="btn btn-outline-light" onClick={closeForm} disabled={loading} type="button">
                    Hủy
                  </button>
                </div>
              </div>
            </div>
          </div>
        ) : null}

        <div className="mt-3">
          <div className="d-flex justify-content-between align-items-center mb-2">
            <div className="fw-semibold">Danh sách tài sản</div>
            <div className="small small-muted">{assets.length} item(s)</div>
          </div>

          <div className="table-responsive">
            <table className="table table-sm align-middle">
              <thead>
                <tr>
                  <th className="code">ID</th>
                  <th>Tên</th>
                  <th className="code">Category</th>
                  <th className="code">Qty</th>
                  <th className="code">Condition</th>
                  <th>Notes</th>
                  <th style={{ width: 180 }} />
                </tr>
              </thead>
              <tbody>
                {assets.length === 0 ? (
                  <tr>
                    <td colSpan={7} className="small small-muted">
                      Chưa có dữ liệu. Thử “Khởi tạo mặc định” hoặc “Thêm tài sản”.
                    </td>
                  </tr>
                ) : (
                  assets.map((a) => (
                    <tr key={a.id}>
                      <td className="code">{a.id}</td>
                      <td>{a.name}</td>
                      <td className="code">{a.category}</td>
                      <td className="code">{a.quantity}</td>
                      <td className="code">{a.assetCondition}</td>
                      <td>{a.notes ? a.notes : <span className="small small-muted">(none)</span>}</td>
                      <td className="text-end">
                        <div className="btn-group btn-group-sm">
                          <button className="btn btn-outline-light" onClick={() => openEdit(a)} type="button">
                            Sửa
                          </button>
                          <button className="btn btn-outline-danger" onClick={() => void remove(a)} type="button">
                            Xóa
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  )
}

type ModuleKey = 'checkin' | 'assets'
type ViewKey = 'home' | 'roomSearch' | 'module'

function SiteManagerHome({ onSelect }: { onSelect: (m: ModuleKey) => void }) {
  return (
    <div className="card">
      <div className="card-body">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
          <div>
            <div className="h5 mb-0">Site manager</div>
          </div>
        </div>

        <div className="row g-3 mt-2">
          <div className="col-md-6">
            <div className="card h-100">
              <div className="card-body d-flex flex-column">
                <div className="fw-semibold mb-1">Nhận phòng</div>
                <button className="btn btn-primary mt-auto" type="button" onClick={() => onSelect('checkin')}>
                  Vào module Nhận phòng
                </button>
              </div>
            </div>
          </div>
          <div className="col-md-6">
            <div className="card h-100">
              <div className="card-body d-flex flex-column">
                <div className="fw-semibold mb-1">Quản lý tài sản phòng</div>
                <button className="btn btn-primary mt-auto" type="button" onClick={() => onSelect('assets')}>
                  Vào module Tài sản phòng
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

function RoomSearch({
  apiBase,
  pushToast,
  onBack,
  onSelected,
}: {
  apiBase: string
  pushToast: (t: Exclude<ToastState, null>) => void
  onBack: () => void
  onSelected: (room: Room) => void
}) {
  const [query, setQuery] = useState('')
  const [mode, setMode] = useState<'number' | 'id'>('number')
  const [loading, setLoading] = useState(false)
  const [room, setRoom] = useState<Room | null>(null)
  const [notFound, setNotFound] = useState<{ q: string; mode: 'number' | 'id' } | null>(null)

  async function search() {
    const q = query.trim()
    if (!q) return
    setLoading(true)
    setRoom(null)
    setNotFound(null)
    try {
      const data =
        mode === 'id'
          ? await httpJson<Room>(`${apiBase}/rooms/${encodeURIComponent(q)}`)
          : await httpJson<Room>(`${apiBase}/rooms/by-number/${encodeURIComponent(q)}`)
      setRoom(data)
    } catch (e) {
      pushToast({ type: 'error', title: 'Không tìm thấy phòng', message: formatError(e) })
      setRoom(null)
      const err: any = e
      if (err?.status === 404) {
        setNotFound({ q, mode })
      }
    } finally {
      setLoading(false)
    }
  }

  async function createRoomFromQuery() {
    const q = query.trim()
    if (!q) return
    setLoading(true)
    try {
      const created = await httpJson<Room>(`${apiBase}/rooms`, { method: 'POST', body: { roomNumber: q } })
      setRoom(created)
      setNotFound(null)
      pushToast({ type: 'success', title: 'Đã tạo phòng' })
    } catch (e) {
      pushToast({ type: 'error', title: 'Tạo phòng thất bại', message: formatError(e) })
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="card">
      <div className="card-body">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
          <div>
            <div className="h5 mb-0">Search phòng</div>
          </div>
          <button className="btn btn-outline-light" type="button" onClick={onBack}>
            Quay lại
          </button>
        </div>

        <div className="row g-3 mt-1 align-items-end">
          <div className="col-md-4">
            <label className="form-label">{mode === 'number' ? 'Số phòng' : 'Room ID'}</label>
            <input className="form-control code" value={query} onChange={(e) => setQuery(e.target.value)} />
          </div>
          <div className="col-md-4">
            <label className="form-label">Tìm theo</label>
            <select className="form-select code" value={mode} onChange={(e) => setMode(e.target.value as 'number' | 'id')}>
              <option value="number">Số phòng</option>
              <option value="id">Room ID</option>
            </select>
          </div>
          <div className="col-md-4">
            <button className="btn btn-primary w-100" type="button" onClick={search} disabled={loading}>
              {loading ? 'Đang tìm...' : 'Tìm phòng'}
            </button>
          </div>
        </div>

        <div className="mt-3">
          <div className="fw-semibold mb-2">Kết quả</div>
          {!room ? (
            <div className="small small-muted">Chưa có dữ liệu.</div>
          ) : (
            <div className="card">
              <div className="card-body">
                <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
                  <div>
                    <div className="fw-semibold">
                      <span className="code">#{room.id}</span> — {room.roomNumber}
                    </div>
                    <div className="small small-muted">
                      Trạng thái: <span className="code">{String(room.status)}</span>
                    </div>
                  </div>
                  <button className="btn btn-success" type="button" onClick={() => onSelected(room)}>
                    Chọn phòng này
                  </button>
                </div>
              </div>
            </div>
          )}

          {!room && notFound?.mode === 'number' ? (
            <div className="mt-3">
              <div className="card">
                <div className="card-body d-flex flex-wrap justify-content-between align-items-center gap-2">
                  <div className="small small-muted">
                    Không có phòng số <span className="code">{notFound.q}</span>.
                  </div>
                  <button className="btn btn-success" type="button" onClick={() => void createRoomFromQuery()} disabled={loading}>
                    Tạo phòng
                  </button>
                </div>
              </div>
            </div>
          ) : null}
        </div>
      </div>
    </div>
  )
}

export default function App() {
  const [view, setView] = useState<ViewKey>('home')
  const [moduleKey, setModuleKey] = useState<ModuleKey>('checkin')
  const [selectedRoom, setSelectedRoom] = useState<Room | null>(null)
  const [toast, setToast] = useState<ToastState>(null)
  const toastTimer = useRef<number | null>(null)

  const envApiBase = (import.meta.env.VITE_API_BASE as string | undefined) ?? 'http://localhost:30080/api'
  const [apiBase] = useState(() => window.localStorage.getItem('apiBase') ?? envApiBase)

  function pushToast(next: Exclude<ToastState, null>) {
    setToast(next)
    if (toastTimer.current) window.clearTimeout(toastTimer.current)
    toastTimer.current = window.setTimeout(() => setToast(null), 4500)
  }

  useEffect(() => {
    return () => {
      if (toastTimer.current) window.clearTimeout(toastTimer.current)
    }
  }, [])

  return (
    <div className="app-shell">
      <div className="container py-4">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
          <div>
            <div className="h4 mb-0">Hệ thống quản lý phòng trọ (Demo UI)</div>
          </div>
        </div>

        <div className="mb-3" />

        {view === 'home' ? (
          <SiteManagerHome
            onSelect={(m) => {
              setModuleKey(m)
              setSelectedRoom(null)
              if (m === 'checkin') {
                setView('module')
              } else {
                setView('roomSearch')
              }
            }}
          />
        ) : view === 'roomSearch' ? (
          <RoomSearch
            apiBase={apiBase}
            pushToast={pushToast}
            onBack={() => setView('home')}
            onSelected={(room) => {
              setSelectedRoom(room)
              setView('module')
            }}
          />
        ) : moduleKey === 'checkin' ? (
          <div>
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
              <div className="small small-muted">
                Module: <span className="badge badge-soft rounded-pill">Nhận phòng</span>
              </div>
              <div className="d-flex gap-2">
                <button className="btn btn-outline-light btn-sm" type="button" onClick={() => setView('home')}>
                  Về site manager
                </button>
              </div>
            </div>

            <CheckinModule apiBase={apiBase} pushToast={pushToast} />
          </div>
        ) : selectedRoom ? (
          <div>
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
              <div className="small small-muted">
                Module: <span className="badge badge-soft rounded-pill">Tài sản phòng</span>
              </div>
              <div className="d-flex gap-2">
                <button className="btn btn-outline-light btn-sm" type="button" onClick={() => setView('roomSearch')}>
                  Đổi phòng
                </button>
                <button className="btn btn-outline-light btn-sm" type="button" onClick={() => setView('home')}>
                  Về site manager
                </button>
              </div>
            </div>

            <RoomAssetsModule apiBase={apiBase} pushToast={pushToast} room={selectedRoom} />
          </div>
        ) : (
          <div className="card">
            <div className="card-body">
              <div className="fw-semibold">Chưa chọn phòng</div>
              <div className="small small-muted mb-2">Quay lại màn Search phòng để chọn phòng.</div>
              <button className="btn btn-primary" type="button" onClick={() => setView('roomSearch')}>
                Đi tới Search phòng
              </button>
            </div>
          </div>
        )}
      </div>

      <Toast toast={toast} onClose={() => setToast(null)} />
    </div>
  )
}

