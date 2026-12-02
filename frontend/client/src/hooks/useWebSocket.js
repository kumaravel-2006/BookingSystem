import { useEffect, useRef } from "react";

import { getToken } from "../utils/jwtUtils";

export function useWebSocket(topic, onMessage) {
  const ws = useRef(null)
  const onMessageRef = useRef(onMessage)

  useEffect(() => {
    onMessageRef.current = onMessage
  }, [onMessage])

  useEffect(() => {
    if (!topic || topic.includes('undefined')) return

    let active = true
    let retryTimer = null

    const connect = () => {
      if (!active) return
      const token = getToken()
      if (!token) return
      const url = `wss://cinepassapi.kumaravel.online/ws?token=${token}`
      ws.current = new WebSocket(url)

      ws.current.onopen = () => {
        ws.current?.send(JSON.stringify({ type: 'SUBSCRIBE', topic }))
      }

      ws.current.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          if (data.topic === topic) onMessageRef.current?.(data.payload)
        } catch {
          // ignore bad messages
        }
      }

      ws.current.onerror = () => {
        if (active) {
          retryTimer = setTimeout(connect, 3000)
        }
      }
    }

    connect()
    return () => {
      active = false
      if (retryTimer) clearTimeout(retryTimer)
      ws.current?.close()
    }
  }, [topic])
}