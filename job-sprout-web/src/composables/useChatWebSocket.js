import { ref, watch, onScopeDispose } from 'vue'
import { getMessages } from '@/api/message'

// 与 message 模块 WebSocketConfig、网关 /api/chat/** 路由保持一致
const WS_PATH = '/api/chat/ws'
const MAX_RETRIES = 5
const POLL_INTERVAL = 4000

function resolve(value) {
  if (typeof value === 'function') return value()
  if (value && typeof value === 'object' && 'value' in value) return value.value
  return value
}

function buildWsUrl(sessionId, userId) {
  const configured = import.meta.env.VITE_API_BASE_URL || '/api'
  let base
  try {
    base = new URL(configured)
  } catch {
    base = new URL(configured, window.location.href)
  }
  base.protocol = base.protocol === 'https:' ? 'wss:' : 'ws:'
  const path = base.pathname.replace(/\/+$/, '')
  base.pathname = `${path.endsWith('/api') ? path.slice(0, -4) : path}${WS_PATH}`
  base.search = ''
  base.hash = ''
  base.searchParams.set('sessionId', String(sessionId))
  base.searchParams.set('userId', String(userId ?? ''))
  // 浏览器 WebSocket 无法设置 Authorization 头，token 由网关从 query 校验
  base.searchParams.set('token', localStorage.getItem('token') || '')
  return base.toString()
}

/**
 * 聊天实时通道：WebSocket 优先，失败时降级为每 4 秒轮询 getMessages。
 *
 * @param {Object} options
 * @param {number|Function|import('vue').Ref} options.sessionId 当前会话 id（可传 getter/ref）
 * @param {number|Function|import('vue').Ref} options.userId 当前用户 id
 * @param {Function} options.onNewMessage 收到新消息（VO）时回调
 * @param {Function} options.onTyping 收到 {userId, typing} 时回调
 */
export function useChatWebSocket({ sessionId, userId, onNewMessage, onTyping } = {}) {
  const connected = ref(false)
  const polling = ref(false)

  let socket = null
  let reconnectTimer = null
  let pollTimer = null
  let heartbeatTimer = null
  let typingTimer = null
  let retries = 0
  let pollInFlight = false
  let lastPollId = 0
  let disposed = false

  function clearReconnect() {
    if (reconnectTimer) clearTimeout(reconnectTimer)
    reconnectTimer = null
  }

  function stopHeartbeat() {
    if (heartbeatTimer) clearInterval(heartbeatTimer)
    heartbeatTimer = null
  }

  function stopTypingTimer() {
    if (typingTimer) clearTimeout(typingTimer)
    typingTimer = null
  }

  function stopPolling() {
    if (pollTimer) clearInterval(pollTimer)
    pollTimer = null
    polling.value = false
  }

  function startPolling() {
    if (pollTimer || disposed) return
    polling.value = true
    pollTimer = setInterval(pollNewMessages, POLL_INTERVAL)
  }

  async function pollNewMessages() {
    const sid = resolve(sessionId)
    if (!sid || pollInFlight) return
    pollInFlight = true
    try {
      const res = await getMessages(sid, { pageNum: 1, pageSize: 100 })
      const records = (res && res.data && res.data.records) || []
      const fresh = records
        .filter((m) => Number(m.id) > lastPollId)
        .sort((a, b) => Number(a.id) - Number(b.id))
      fresh.forEach((m) => {
        const id = Number(m.id) || 0
        if (id > lastPollId) lastPollId = id
        if (onNewMessage) onNewMessage(m)
      })
    } catch {
      // 轮询失败保持静默，下一轮继续
    } finally {
      pollInFlight = false
    }
  }

  function send(payload) {
    if (socket && socket.readyState === WebSocket.OPEN) {
      try {
        socket.send(JSON.stringify(payload))
      } catch {
        // 连接半开时忽略，等待重连
      }
    }
  }

  function scheduleReconnect() {
    if (disposed || reconnectTimer || retries >= MAX_RETRIES) return
    const delay = Math.min(1000 * 2 ** retries, 30000)
    retries += 1
    reconnectTimer = setTimeout(() => {
      reconnectTimer = null
      open()
    }, delay)
  }

  function open() {
    const sid = resolve(sessionId)
    if (disposed || !sid) return
    let url
    try {
      url = buildWsUrl(sid, resolve(userId))
      socket = new WebSocket(url)
    } catch {
      socket = null
      startPolling()
      scheduleReconnect()
      return
    }
    socket.onopen = () => {
      retries = 0
      connected.value = true
      stopPolling()
      clearReconnect()
      heartbeatTimer = setInterval(() => send({ type: 'ping' }), 25000)
    }
    socket.onmessage = (event) => {
      let msg
      try {
        msg = JSON.parse(event.data)
      } catch {
        return
      }
      if (msg.type === 'newMessage' && msg.data) {
        if (onNewMessage) onNewMessage(msg.data)
      } else if (msg.type === 'typing') {
        if (onTyping) onTyping(msg)
      }
    }
    socket.onerror = () => {
      // 统一由 onclose 处理重连与降级
    }
    socket.onclose = () => {
      socket = null
      connected.value = false
      stopHeartbeat()
      if (!disposed) {
        startPolling()
        scheduleReconnect()
      }
    }
  }

  function closeSocket() {
    clearReconnect()
    stopHeartbeat()
    stopTypingTimer()
    if (socket) {
      const current = socket
      socket = null
      current.onopen = null
      current.onmessage = null
      current.onerror = null
      current.onclose = null
      if (current.readyState === WebSocket.OPEN || current.readyState === WebSocket.CONNECTING) {
        try {
          current.close()
        } catch {
          // 忽略关闭异常
        }
      }
    }
    connected.value = false
  }

  function switchSession() {
    closeSocket()
    stopPolling()
    lastPollId = 0
    retries = 0
    open()
  }

  function sendTyping(isTyping) {
    const sid = resolve(sessionId)
    if (!sid) return
    send({ type: 'typing', sessionId: sid, userId: resolve(userId), typing: !!isTyping })
  }

  /** 输入时调用：立即上报 typing=true，停止输入 2 秒后上报 false。 */
  function notifyTyping() {
    sendTyping(true)
    stopTypingTimer()
    typingTimer = setTimeout(() => {
      typingTimer = null
      sendTyping(false)
    }, 2000)
  }

  watch(() => resolve(sessionId), (next, prev) => {
    if (next !== prev) switchSession()
  })

  onScopeDispose(() => {
    disposed = true
    closeSocket()
    stopPolling()
  })

  switchSession()

  return { connected, polling, sendTyping, notifyTyping, reconnect: switchSession }
}
