import React, { useEffect, useMemo, useState } from 'react'
import { apiGet, apiPost } from '../lib/api'
import type { MonthlyInvoice, Payment } from '../lib/types'
import { Toast } from '../components/Toast'
import { Tag } from '../components/Tag'

function defaultYearMonth() {
  const d = new Date()
  const ym = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
  return ym
}

export function BillingPage() {
  const [busy, setBusy] = useState(false)
  const [toast, setToast] = useState<{ kind: 'error' | 'success' | 'info'; message: string } | null>(null)

  const [contractId, setContractId] = useState<number>(1)
  const [yearMonth, setYearMonth] = useState<string>(defaultYearMonth())
  const [amount, setAmount] = useState<number>(5000000)
  const [invoices, setInvoices] = useState<MonthlyInvoice[]>([])

  const [selectedInvoiceId, setSelectedInvoiceId] = useState<number | ''>('')
  const selectedInvoice = useMemo(
    () => invoices.find((i) => i.id === selectedInvoiceId) ?? null,
    [invoices, selectedInvoiceId],
  )

  const [payAmount, setPayAmount] = useState<number>(1000000)
  const [provider, setProvider] = useState<string>('PLACEHOLDER_PAY')
  const [lastPayment, setLastPayment] = useState<Payment | null>(null)

  async function load() {
    setToast(null)
    setBusy(true)
    try {
      const data = await apiGet<MonthlyInvoice[]>(`/monthly-invoices?contractId=${contractId}`)
      setInvoices(data)
      setSelectedInvoiceId(data?.[0]?.id ?? '')
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  async function createInvoice() {
    setToast(null)
    setBusy(true)
    try {
      const inv = await apiPost<MonthlyInvoice>('/monthly-invoices', { contractId, yearMonth, amount })
      setToast({ kind: 'success', message: `Tạo (hoặc lấy) hóa đơn tháng thành công: #${inv.id}` })
      await load()
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  async function initiatePay() {
    setToast(null)
    setBusy(true)
    try {
      if (!selectedInvoiceId) throw new Error('Chọn hóa đơn trước')
      const p = await apiPost<Payment>('/payments', {
        monthlyInvoiceId: selectedInvoiceId,
        amount: payAmount,
        provider,
      })
      setLastPayment(p)
      setToast({ kind: 'success', message: `Khởi tạo thanh toán #${p.id} (placeholder).` })
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  async function simulateCallback(status: 'SUCCESS' | 'FAILED') {
    if (!lastPayment) return
    setToast(null)
    setBusy(true)
    try {
      const p = await apiPost<Payment>(`/payments/${lastPayment.id}/callback`, {
        status,
        providerTransactionCode: `TX-${Date.now()}`,
        raw: JSON.stringify({ demo: true, status }),
      })
      setLastPayment(p)
      await load()
      setToast({ kind: status === 'SUCCESS' ? 'success' : 'error', message: `Callback giả lập: ${status}` })
    } catch (e: any) {
      setToast({ kind: 'error', message: e?.message ?? String(e) })
    } finally {
      setBusy(false)
    }
  }

  useEffect(() => {
    void load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  return (
    <div className="grid2">
      <div className="card">
        <div className="cardHeader">
          <div>
            <div style={{ fontWeight: 720 }}>Hóa đơn theo tháng</div>
            <div style={{ color: 'var(--muted)', fontSize: 12, marginTop: 4 }}>
              Demo: tạo (hoặc lấy) hóa đơn theo `contractId` và `YYYY-MM`, sau đó list tình trạng và thanh toán.
            </div>
          </div>
          <button className="btn" onClick={load} disabled={busy}>
            Refresh
          </button>
        </div>
        <div className="cardBody">
          <div className="row">
            <div>
              <label>Contract ID</label>
              <input type="number" value={contractId} onChange={(e) => setContractId(Number(e.target.value))} />
            </div>
            <div>
              <label>Year-Month</label>
              <input value={yearMonth} onChange={(e) => setYearMonth(e.target.value)} placeholder="2026-04" />
            </div>
          </div>
          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Số tiền tháng (amount)</label>
              <input type="number" value={amount} onChange={(e) => setAmount(Number(e.target.value))} />
            </div>
            <div className="btnRow" style={{ alignItems: 'end' }}>
              <button className="btn btnPrimary" onClick={createInvoice} disabled={busy}>
                Tạo/Lấy hóa đơn tháng
              </button>
            </div>
          </div>

          <div style={{ marginTop: 12 }}>
            <label>Chọn hóa đơn</label>
            <select value={selectedInvoiceId} onChange={(e) => setSelectedInvoiceId(Number(e.target.value))} disabled={!invoices.length}>
              {invoices.map((i) => (
                <option key={i.id} value={i.id}>
                  #{i.id} — {i.yearMonth} — {i.status} — paid {i.paidAmount}/{i.amount}
                </option>
              ))}
            </select>
          </div>

          <div style={{ marginTop: 14 }}>
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Month</th>
                  <th>Amount</th>
                  <th>Paid</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {invoices.map((i) => (
                  <tr key={i.id}>
                    <td>
                      <strong>#{i.id}</strong>
                    </td>
                    <td>{i.yearMonth}</td>
                    <td>{i.amount}</td>
                    <td>{i.paidAmount}</td>
                    <td>
                      {i.status === 'PAID' ? (
                        <Tag kind="ok">PAID</Tag>
                      ) : i.status === 'PARTIALLY_PAID' ? (
                        <Tag kind="warn">PARTIAL</Tag>
                      ) : (
                        <Tag kind="bad">UNPAID</Tag>
                      )}
                    </td>
                  </tr>
                ))}
                {invoices.length === 0 ? (
                  <tr>
                    <td colSpan={5} style={{ color: 'var(--muted)' }}>
                      Chưa có hóa đơn tháng.
                    </td>
                  </tr>
                ) : null}
              </tbody>
            </table>
          </div>
          {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
        </div>
      </div>

      <div className="card">
        <div className="cardHeader">
          <div>
            <div style={{ fontWeight: 720 }}>Thanh toán (third-party placeholder)</div>
            <div style={{ color: 'var(--muted)', fontSize: 12, marginTop: 4 }}>
              `POST /payments` sẽ trả về `redirectUrl` giả lập. Bạn có thể “simulate callback” để cập nhật trạng thái.
            </div>
          </div>
        </div>
        <div className="cardBody">
          <div style={{ color: 'var(--muted)', fontSize: 13 }}>
            Hóa đơn đang chọn: <strong style={{ color: 'var(--text)' }}>{selectedInvoice ? `#${selectedInvoice.id} (${selectedInvoice.yearMonth})` : '—'}</strong>
          </div>

          <div className="row" style={{ marginTop: 12 }}>
            <div>
              <label>Số tiền thanh toán</label>
              <input type="number" value={payAmount} onChange={(e) => setPayAmount(Number(e.target.value))} />
            </div>
            <div>
              <label>Provider</label>
              <input value={provider} onChange={(e) => setProvider(e.target.value)} />
            </div>
          </div>

          <div className="btnRow" style={{ marginTop: 14 }}>
            <button className="btn btnPrimary" onClick={initiatePay} disabled={busy || !selectedInvoiceId}>
              Khởi tạo thanh toán
            </button>
            <button className="btn" onClick={() => simulateCallback('SUCCESS')} disabled={busy || !lastPayment}>
              Simulate callback SUCCESS
            </button>
            <button className="btn btnDanger" onClick={() => simulateCallback('FAILED')} disabled={busy || !lastPayment}>
              Simulate callback FAILED
            </button>
          </div>

          {lastPayment ? (
            <div className="toast" style={{ marginTop: 12 }}>
              <div>
                Payment <strong>#{lastPayment.id}</strong> — status <strong>{lastPayment.status}</strong>
              </div>
              <div style={{ color: 'var(--muted)', marginTop: 6 }}>
                redirectUrl: <span style={{ wordBreak: 'break-all' }}>{lastPayment.redirectUrl ?? '—'}</span>
              </div>
            </div>
          ) : null}

          {toast ? <Toast kind={toast.kind} message={toast.message} /> : null}
        </div>
      </div>
    </div>
  )
}

