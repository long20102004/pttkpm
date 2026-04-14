import React, { useEffect, useState } from 'react'
import { NavLink, Route, Routes, useNavigate } from 'react-router-dom'
import { apiGet } from './lib/api'
import { clearToken, getToken } from './lib/storage'
import type { Customer } from './lib/types'
import { AuthPage } from './pages/AuthPage'
import { RoomsPage } from './pages/RoomsPage'
import { MyBookingsPage } from './pages/MyBookingsPage'
import { AdminCheckinPage } from './pages/AdminCheckinPage'
import { BillingPage } from './pages/BillingPage'

export function App() {
  const [me, setMe] = useState<Customer | null>(null)
  const [meError, setMeError] = useState<string | null>(null)
  const nav = useNavigate()

  const authed = Boolean(getToken())

  async function loadMe() {
    setMeError(null)
    try {
      const profile = await apiGet<Customer>('/auth/me')
      setMe(profile)
    } catch (e: any) {
      setMe(null)
      setMeError(e?.message ?? String(e))
    }
  }

  useEffect(() => {
    if (getToken()) void loadMe()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function logout() {
    clearToken()
    setMe(null)
    nav('/auth')
  }

  return (
    <div className="appShell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brandMark" />
          <div>
            <div className="brandTitle">Hotel Online</div>
            <div className="brandSub">Booking • Check-in • Monthly billing</div>
          </div>
        </div>

        <div className="nav">
          <NavLink to="/rooms" className={({ isActive }) => (isActive ? 'active' : undefined)}>
            <span>Phòng</span> <span className="pill">online</span>
          </NavLink>
          <NavLink to="/my-bookings" className={({ isActive }) => (isActive ? 'active' : undefined)}>
            <span>Booking của tôi</span> <span className="pill">customer</span>
          </NavLink>
          <NavLink to="/billing" className={({ isActive }) => (isActive ? 'active' : undefined)}>
            <span>Hóa đơn tháng</span> <span className="pill">pay</span>
          </NavLink>
          <NavLink to="/admin-checkin" className={({ isActive }) => (isActive ? 'active' : undefined)}>
            <span>Admin • Nhận phòng</span> <span className="pill">staff</span>
          </NavLink>
          <NavLink to="/auth" className={({ isActive }) => (isActive ? 'active' : undefined)}>
            <span>Tài khoản</span> <span className="pill">auth</span>
          </NavLink>
        </div>

        <div style={{ marginTop: 16 }}>
          {me ? (
            <div className="card" style={{ borderRadius: 16 }}>
              <div className="cardBody">
                <div style={{ fontWeight: 720 }}>{me.fullName}</div>
                <div style={{ color: 'var(--muted)', marginTop: 4, fontSize: 12 }}>{me.phone}</div>
                <div className="btnRow" style={{ marginTop: 12 }}>
                  <button className="btn" onClick={() => void loadMe()}>
                    Refresh me
                  </button>
                  <button className="btn btnDanger" onClick={logout}>
                    Logout
                  </button>
                </div>
              </div>
            </div>
          ) : (
            <div style={{ marginTop: 12, color: 'var(--muted)', fontSize: 13 }}>
              {authed ? (
                <div>
                  Token có nhưng chưa load được profile.
                  {meError ? <div style={{ marginTop: 8, wordBreak: 'break-word' }}>{meError}</div> : null}
                </div>
              ) : (
                <div>Chưa đăng nhập.</div>
              )}
            </div>
          )}
        </div>
      </aside>

      <main className="content">
        <div className="topbar">
          <div>
            <div className="title">Demo hệ thống đặt phòng online</div>
            <div className="subtitle">UI mới, bám sát flow nghiệp vụ: khách đặt online → check-in → hóa đơn tháng → thanh toán callback.</div>
          </div>
        </div>

        <Routes>
          <Route
            path="/auth"
            element={
              <AuthPage
                onAuthed={(profile) => {
                  setMe(profile)
                  nav('/rooms')
                }}
              />
            }
          />
          <Route path="/rooms" element={<RoomsPage />} />
          <Route path="/my-bookings" element={<MyBookingsPage />} />
          <Route path="/admin-checkin" element={<AdminCheckinPage />} />
          <Route path="/billing" element={<BillingPage />} />
          <Route path="*" element={<RoomsPage />} />
        </Routes>
      </main>
    </div>
  )
}

