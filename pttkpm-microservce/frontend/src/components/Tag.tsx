import React from 'react'

export function Tag(props: { kind: 'ok' | 'warn' | 'bad'; children: React.ReactNode }) {
  return <span className={`tag ${props.kind}`}>{props.children}</span>
}

