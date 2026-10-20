// 统一时间格式化工具，兼容后端 LocalDateTime 的多种序列化形式：
// 数组 [2026, 10, 19, 12, 0, 0]、ISO 字符串 "2026-10-19T12:00:00"、
// "2026-10-19 12:00:00"、毫秒时间戳数字。

export function toDate(v) {
  if (v === null || v === undefined || v === '') return null
  if (v instanceof Date) return Number.isNaN(v.getTime()) ? null : v
  if (Array.isArray(v)) {
    // [year, month, day, hour, minute, second, nano]
    const [y, m = 1, d = 1, hh = 0, mm = 0, ss = 0] = v
    const dt = new Date(y, m - 1, d, hh, mm, ss)
    return Number.isNaN(dt.getTime()) ? null : dt
  }
  if (typeof v === 'number') {
    const dt = new Date(v < 1e12 ? v * 1000 : v)
    return Number.isNaN(dt.getTime()) ? null : dt
  }
  if (typeof v === 'string') {
    let s = v.trim()
    if (/^\d+$/.test(s)) {
      const n = Number(s)
      const dt = new Date(n < 1e12 ? n * 1000 : n)
      return Number.isNaN(dt.getTime()) ? null : dt
    }
    // 兼容 "2026-10-19 12:00:00"（Safari 不接受空格分隔）
    s = s.replace(/-/g, '/').replace('T', ' ')
    const dt = new Date(s)
    return Number.isNaN(dt.getTime()) ? null : dt
  }
  return null
}

function pad(n) {
  return String(n).padStart(2, '0')
}

// 2026-10-19 12:00
export function formatDateTime(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

// 2026-10-19
export function formatDate(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

// 相对时间：刚刚 / x 分钟前 / x 小时前 / x 天前，超过 7 天显示日期
export function formatRelative(v) {
  const d = toDate(v)
  if (!d) return '—'
  const diff = Date.now() - d.getTime()
  if (diff < 0) return formatDate(d)
  const min = Math.floor(diff / 60000)
  if (min < 1) return '刚刚'
  if (min < 60) return `${min} 分钟前`
  const hour = Math.floor(min / 60)
  if (hour < 24) return `${hour} 小时前`
  const day = Math.floor(hour / 24)
  if (day < 7) return `${day} 天前`
  return formatDate(d)
}
