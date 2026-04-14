import React from 'react'

export function Toast(props: { kind: 'error' | 'success' | 'info'; message: string }) {
  const klass =
    props.kind === 'error' ? 'toast error' : props.kind === 'success' ? 'toast success' : 'toast'
  return <div className={klass}>{props.message}</div>
}

