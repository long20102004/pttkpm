import React, { useMemo, useState } from 'react'
import { apiGet, apiPost } from '../lib/api'
import { clearToken, setToken } from '../lib/storage'
import type { AuthResponse, Customer } from '../lib/types'
import { Toast } from '../components/Toast'

type Mode = 'login' | 'register'

export function AuthPage(props: { onAuthed: (me: Customer) => void }) {
  const [mode, setMode] = useState<Mode>('login')
  const [fullName, setFullName] = useState('')
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [toast, setToast] = useState<{ kind: 'error' | 'success' | 'info'; message: string } | null>(null)

  const title = useMemo(() => (mode === 'login' ? 'Đăng nhập' : 'Đăng ký'), [mode])

  async function submit() {
    setToast(null)
    setBusy(true)
    try {
      clearToken()
      const path = mode === 'login' ? '/auth/login' : '/auth/register'
      const payload =
        mode === 'login'
          ? { phone, password }
          : { fullName, phone, password }
      const auth = await apiPost<AuthResponse>(path, payload)
      setToken(auth.token)
      const me = await apiGet<Customer>('/auth/me')
      props.onAuthed(me)
      setToast({ kind: 'success', message: 'Đăng nhập thành công.' })
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="card">
      <div className="cardHeader">
        <div>
          <div style={{ fontWeight: 720 }}>{title}</div>
          <div style={{ color: 'var(--muted)', fontSize: 12, marginTop: 4 }}>
            Demo flow đặt phòng online + nhận phòng + hóa đơn tháng + thanh toán.
          </div>
        </div>
        <div className="btnRow">
          <button
            className={`btn ${mode === 'login' ? 'btnPrimary' : 'btnGhost'}`}
            onClick={() => setMode('login')}
            disabled={busy}
          >
            Login
          </button>
          <button
            className={`btn ${mode === 'register' ? 'btnPrimary' : 'btnGhost'}`}
            onClick={() => setMode('register')}
            disabled={busy}
          >
            Register
          </button>
        </div>
      </div>
      <div className="cardBody">
        <div className="row">
          {mode === 'register' ? (
            <div>
              <label>Họ tên</label>
              <input value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Nguyễn Văn A" />
            </div>
          ) : (
            <div />
          )}
          <div>
            <label>Số điện thoại</label>
            <input value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="090..." />
          </div>
        </div>
        <div style={{ marginTop: 12 }}>
          <label>Mật khẩu</label>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="••••••" />
        </div>
        <div className="btnRow" style={{ marginTop: 14 }}>
          <button className="btn btnPrimary" onClick={submit} disabled={busy}>
            {busy ? 'Đang xử lý…' : title}
          </button>
        </div>
        {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
      </div>
    </div>
  )
}

