<template>
  <div class="cal-page">
    <header class="mb-6">
      <p class="eyebrow">面试日程</p>
      <h1 class="page-title mt-2">面试日历</h1>
      <p class="page-sub mt-1">月视图查看所有面试安排，支持冲突检测与提醒</p>
    </header>

    <div class="grid lg:grid-cols-3 gap-5">
      <!-- 日历主体 -->
      <section class="glass-card p-5 lg:col-span-2">
        <div class="flex items-center justify-between mb-4">
          <div class="flex items-center gap-3">
            <button class="cal-nav-btn" @click="changeMonth(-1)">‹</button>
            <h2 class="text-lg font-bold">{{ year }} 年 {{ month + 1 }} 月</h2>
            <button class="cal-nav-btn" @click="changeMonth(1)">›</button>
          </div>
          <button class="cal-today-btn" @click="goToday">今天</button>
        </div>

        <div class="cal-grid">
          <div v-for="d in weekDays" :key="d" class="cal-weekday">{{ d }}</div>
          <div v-for="(cell, i) in calendarCells" :key="'c' + i"
               class="cal-cell" :class="{ 'other-month': !cell.inMonth, 'is-today': cell.isToday }">
            <span class="cal-day-num">{{ cell.day }}</span>
            <div class="cal-events">
              <div v-for="ev in cell.events" :key="ev.id" class="cal-event"
                   :class="ev.conflict ? 'conflict' : ''" :title="ev.title"
                   @click="selectEvent(ev)">
                <span class="cal-event-dot"></span>
                <span class="truncate">{{ fmtTime(ev.interviewTime) }} {{ ev.companyName || '面试' }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 侧栏：当日/选中日期详情 -->
      <aside class="glass-card p-5">
        <h3 class="text-base font-bold mb-3">{{ selectedDateLabel }}</h3>
        <div v-if="!dayEvents.length" class="cal-empty">
          <svg class="w-10 h-10 mx-auto mb-2" style="color:var(--text-mute)" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>
          <p class="text-sm" style="color:var(--text-mute)">当日暂无面试安排</p>
        </div>
        <div v-else class="space-y-3">
          <div v-for="ev in dayEvents" :key="ev.id" class="cal-detail" :class="{ 'conflict-border': ev.conflict }">
            <div class="flex items-center justify-between gap-2">
              <span class="font-semibold truncate">{{ ev.companyName || '面试' }}</span>
              <span class="cal-status" :class="'s' + ev.status">{{ statusText(ev.status) }}</span>
            </div>
            <div class="text-xs mt-1" style="color:var(--text-soft)">{{ ev.jobTitle || '职位' }}</div>
            <div class="text-xs mt-1 flex items-center gap-1" style="color:var(--text-mute)">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>
              {{ fmtDateTime(ev.interviewTime) }}
            </div>
            <div v-if="ev.location" class="text-xs mt-1 flex items-center gap-1" style="color:var(--text-mute)">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 10c0 6-8 12-8 12S4 16 4 10a8 8 0 0 1 16 0z"/><circle cx="12" cy="10" r="3"/></svg>
              {{ ev.location }}
            </div>
            <div v-if="ev.conflict" class="cal-conflict-tip mt-2">⚠️ 与另一场面试时间冲突</div>
          </div>
        </div>

        <div class="mt-5 pt-4 border-t" style="border-color:var(--line)">
          <div class="flex items-center gap-2 text-xs" style="color:var(--text-mute)">
            <span class="cal-event-dot" style="background:#7c6bff"></span> 面试安排
            <span class="cal-event-dot ml-3" style="background:#ef4444"></span> 时间冲突
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import { getMyInterviews } from '@/api/interview'

const weekDays = ['一', '二', '三', '四', '五', '六', '日']
const now = new Date()
const year = ref(now.getFullYear())
const month = ref(now.getMonth())
const interviews = ref([])
const selectedDate = ref(formatKey(now))

const calendarCells = computed(() => {
  const first = new Date(year.value, month.value, 1)
  const startOffset = (first.getDay() + 6) % 7 // 周一为一周起点
  const daysInMonth = new Date(year.value, month.value + 1, 0).getDate()
  const prevDays = new Date(year.value, month.value, 0).getDate()
  const cells = []
  for (let i = 0; i < 42; i++) {
    let day, m = month.value, y = year.value, inMonth = true
    const idx = i - startOffset
    if (idx < 0) { day = prevDays + idx + 1; m--; if (m < 0) { m = 11; y-- } inMonth = false }
    else if (idx >= daysInMonth) { day = idx - daysInMonth + 1; m++; if (m > 11) { m = 0; y++ } inMonth = false }
    else { day = idx + 1 }
    const key = `${y}-${String(m + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
    const events = interviews.value.filter((ev) => formatKey(new Date(ev.interviewTime)) === key)
    cells.push({ day, inMonth, isToday: key === formatKey(now), key, events })
  }
  return cells
})

const selectedDateLabel = computed(() => {
  const [y, m, d] = selectedDate.value.split('-').map(Number)
  return `${y} 年 ${m} 月 ${d} 日`
})
const dayEvents = computed(() => interviews.value.filter((ev) => formatKey(new Date(ev.interviewTime)) === selectedDate.value))

function formatKey(d) {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
function fmtTime(v) { return v ? new Date(v).toTimeString().slice(0, 5) : '' }
function fmtDateTime(v) {
  if (!v) return '-'
  const d = new Date(v)
  return `${d.getMonth() + 1}月${d.getDate()}日 ${d.toTimeString().slice(0, 5)}`
}
function statusText(s) { return ({ 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' })[s] || '已安排' }
function changeMonth(delta) {
  const d = new Date(year.value, month.value + delta, 1)
  year.value = d.getFullYear(); month.value = d.getMonth()
}
function goToday() {
  const t = new Date(); year.value = t.getFullYear(); month.value = t.getMonth()
  selectedDate.value = formatKey(t)
}
function selectEvent(ev) { selectedDate.value = formatKey(new Date(ev.interviewTime)) }

// 冲突检测：同一天时间相差小于 1 小时的面试
function detectConflicts(list) {
  list.forEach((ev) => { ev.conflict = false })
  for (let i = 0; i < list.length; i++) {
    for (let j = i + 1; j < list.length; j++) {
      const a = new Date(list[i].interviewTime).getTime()
      const b = new Date(list[j].interviewTime).getTime()
      if (Math.abs(a - b) < 60 * 60 * 1000) { list[i].conflict = true; list[j].conflict = true }
    }
  }
}

async function load() {
  try {
    const res = await getMyInterviews({ pageNum: 1, pageSize: 200 })
    const list = res?.data?.records || res?.data?.list || []
    detectConflicts(list)
    interviews.value = list
    const conflicts = list.filter((e) => e.conflict).length
    if (conflicts) ElNotification.warning({ title: '日程冲突', message: `检测到 ${conflicts} 场面试时间冲突，请注意` })
  } catch { interviews.value = [] }
}
onMounted(load)
</script>

<style scoped>
.eyebrow { color: var(--brand); font-size: 12px; font-weight: 700; letter-spacing: .08em; text-transform: uppercase; }
.page-title { font-size: 28px; font-weight: 900; }
.page-sub { color: var(--text-mute); font-size: 14px; }
.cal-nav-btn { width: 32px; height: 32px; border-radius: 9px; border: 1px solid var(--glass-border); background: var(--bg-deep); color: var(--text); font-size: 20px; line-height: 1; cursor: pointer; }
.cal-nav-btn:hover { color: var(--brand); }
.cal-today-btn { padding: 6px 14px; border-radius: 9px; border: 1px solid var(--glass-border); background: var(--bg-deep); color: var(--text-soft); font-size: 12px; cursor: pointer; }
.cal-today-btn:hover { color: var(--brand); }
.cal-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 4px; }
.cal-weekday { text-align: center; font-size: 11px; font-weight: 700; color: var(--text-mute); padding: 6px 0; }
.cal-cell { min-height: 84px; border-radius: 9px; padding: 5px; background: var(--bg-deep); border: 1px solid transparent; opacity: 1; }
.cal-cell.other-month { opacity: .35; }
.cal-cell.is-today { border-color: var(--brand); }
.cal-day-num { font-size: 12px; font-weight: 600; color: var(--text-soft); }
.cal-cell.is-today .cal-day-num { color: var(--brand); }
.cal-events { margin-top: 4px; space-y: 2px; }
.cal-event { display: flex; align-items: center; gap: 3px; font-size: 10px; padding: 3px 4px; border-radius: 5px; background: color-mix(in srgb, #7c6bff 15%, transparent); color: var(--text); cursor: pointer; margin-bottom: 2px; }
.cal-event:hover { background: color-mix(in srgb, #7c6bff 28%, transparent); }
.cal-event.conflict { background: color-mix(in srgb, #ef4444 20%, transparent); }
.cal-event-dot { display: inline-block; width: 7px; height: 7px; border-radius: 50%; background: #7c6bff; flex-shrink: 0; }
.cal-empty { text-align: center; padding: 24px 8px; }
.cal-detail { padding: 12px; border-radius: 12px; background: var(--bg-deep); border: 1px solid var(--glass-border); }
.conflict-border { border-color: #ef4444; }
.cal-status { font-size: 11px; padding: 2px 8px; border-radius: 999px; background: var(--bg-deep); color: var(--text-mute); white-space: nowrap; }
.cal-status.s1 { color: #22c55e; }
.cal-conflict-tip { font-size: 11px; color: #ef4444; }
</style>
