import React, { useEffect, useState } from 'react'
import { NavLink, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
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
  const loc = useLocation()

  const authed = Boolean(getToken())
  const isAdmin = me?.role === 'ADMIN'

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

  if (loc.pathname === '/auth' && !authed) {
    return (
      <div className="loginPage">
        <div className="loginContainer">
          <div className="loginBrand">
            <div className="logoRow">
              <div className="logoIcon">H</div>
              <h1>Hotel Online</h1>
            </div>
            <div className="sub">Online booking • Check-in • Monthly billing</div>
          </div>
          <div className="loginCard">
            <AuthPage
              onAuthed={(profile) => {
                setMe(profile)
                nav(profile.role === 'ADMIN' ? '/admin' : '/rooms')
              }}
            />
          </div>
        </div>
      </div>
    )
  }

  // If token exists but profile not loaded yet, keep current UI shell but avoid role redirects
  if (authed && !me && loc.pathname !== '/auth') {
    // allow staying; sidebar will show "token but not loaded" message
  }

  // Guard: user must not access admin routes
  if (!isAdmin && loc.pathname.startsWith('/admin')) {
    nav('/rooms')
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="sidebarHeader">
          <div className="logoMark">H</div>
          <div>
            <div className="brandTitle">Hotel Online</div>
            <div className="brandSub">Booking • Check-in • Billing</div>
          </div>
        </div>

        <div className="nav">
          {isAdmin ? (
            <>
              <NavLink to="/admin" className={({ isActive }) => (isActive ? 'active' : undefined)}>
                <span>Admin Dashboard</span> <span className="pill">admin</span>
              </NavLink>
              <NavLink to="/admin/checkin" className={({ isActive }) => (isActive ? 'active' : undefined)}>
                <span>Nhận phòng</span> <span className="pill">staff</span>
              </NavLink>
              <NavLink to="/admin/billing" className={({ isActive }) => (isActive ? 'active' : undefined)}>
                <span>Hóa đơn tháng</span> <span className="pill">pay</span>
              </NavLink>
            </>
          ) : (
            <>
              <NavLink to="/rooms" className={({ isActive }) => (isActive ? 'active' : undefined)}>
                <span>Phòng</span> <span className="pill">online</span>
              </NavLink>
              <NavLink to="/my-bookings" className={({ isActive }) => (isActive ? 'active' : undefined)}>
                <span>Booking của tôi</span> <span className="pill">user</span>
              </NavLink>
              <NavLink to="/billing" className={({ isActive }) => (isActive ? 'active' : undefined)}>
                <span>Hóa đơn tháng</span> <span className="pill">pay</span>
              </NavLink>
            </>
          )}
          <NavLink to="/auth" className={({ isActive }) => (isActive ? 'active' : undefined)}>
            <span>Tài khoản</span> <span className="pill">auth</span>
          </NavLink>
        </div>

        <div className="sidebarFooter">
          {me ? (
            <div className="card">
              <div className="cardBody" style={{ padding: 14 }}>
                <div style={{ fontWeight: 720 }}>{me.fullName}</div>
                <div style={{ color: 'var(--text-muted)', marginTop: 4, fontSize: 12 }}>{me.phone}</div>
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
            <div style={{ color: 'var(--text-muted)', fontSize: 13 }}>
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

      <div className="mainArea">
        <header className="topHeader">
          <div className="pageTitle">Demo hệ thống đặt phòng online</div>
          <div className="spacer" />
          <div className="headerActions">
            <span style={{ color: 'rgba(255,255,255,0.75)', fontSize: 12 }}>Gateway:</span>
            <span style={{ color: '#fff', fontWeight: 600, fontSize: 12 }}>:8080/api</span>
          </div>
        </header>

        <main className="main">
          <div className="pageHeader">
            <h1>Hotel Online Booking</h1>
            <p>Khách đặt online → Admin nhận phòng → Hóa đơn tháng → Thanh toán (callback placeholder)</p>
          </div>

          <Routes>
            <Route
              path="/auth"
              element={
                <div className="card">
                  <div className="cardBody">
                    <AuthPage
                      onAuthed={(profile) => {
                        setMe(profile)
                        nav('/rooms')
                      }}
                    />
                  </div>
                </div>
              }
            />
            {/* User site */}
            <Route path="/rooms" element={<RoomsPage />} />
            <Route path="/my-bookings" element={<MyBookingsPage />} />
            <Route path="/billing" element={<BillingPage />} />

            {/* Admin site */}
            <Route
              path="/admin"
              element={
                <div className="card">
                  <div className="cardHeader">
                    <div style={{ fontWeight: 720 }}>Admin Dashboard</div>
                  </div>
                  <div className="cardBody" style={{ color: 'var(--text-muted)' }}>
                    Chọn chức năng ở menu bên trái: Nhận phòng, Hóa đơn tháng.
                  </div>
                </div>
              }
            />
            <Route path="/admin/checkin" element={<AdminCheckinPage />} />
            <Route path="/admin/billing" element={<BillingPage />} />

            <Route path="*" element={isAdmin ? <AdminCheckinPage /> : <RoomsPage />} />
          </Routes>
        </main>
      </div>
    </div>
  )
}

