import { getToken } from './storage'

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080/api'

export type ApiError = {
  status: number
  message: string
}

async function parseError(res: Response): Promise<ApiError> {
  const text = await res.text().catch(() => '')
  return { status: res.status, message: text || res.statusText }
}

export async function apiGet<T>(path: string): Promise<T> {
  const token = getToken()
  const res = await fetch(`${API_BASE}${path}`, {
    headers: token ? { 'X-Auth-Token': token } : undefined,
  })
  if (!res.ok) throw await parseError(res)
  return (await res.json()) as T
}

export async function apiPost<T>(path: string, body: unknown): Promise<T> {
  const token = getToken()
  const res = await fetch(`${API_BASE}${path}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { 'X-Auth-Token': token } : {}),
    },
    body: JSON.stringify(body),
  })
  if (!res.ok) throw await parseError(res)
  return (await res.json()) as T
}

