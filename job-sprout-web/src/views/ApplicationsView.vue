<template>
  <div class="applications-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- 导航栏 -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="浏览职位"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '职位', to: '/jobs' },
        { label: '投递记录', to: '/applications' },
        { label: '消息', to: '/messages' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 投递追踪</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">投递记录</h1>
        <p class="text-lg" style="color:var(--text-soft)">跟踪每一份投递的进度，不错过任何机会</p>
      </section>

      <!-- 统计卡片 -->
      <section class="reveal grid grid-cols-2 md:grid-cols-4 gap-4 mb-10">
        <div v-for="s in stats" :key="s.label" class="stat-card glass-card p-5">
          <div class="flex items-center justify-between mb-3">
            <div class="w-10 h-10 rounded-xl flex items-center justify-center" :style="{ background: 'color-mix(in srgb,' + s.color + ' 12%,transparent)', color: s.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
            </div>
            <div class="text-2xl font-black">{{ s.value }}</div>
          </div>
          <div class="text-sm font-medium" style="color:var(--text-soft)">{{ s.label }}</div>
        </div>
      </section>

      <!-- 进度概览 -->
      <section class="reveal glass-card p-6 mb-8">
        <div class="flex items-center justify-between mb-5">
          <h3 class="font-bold">投递进度漏斗</h3>
          <span class="text-xs" style="color:var(--text-mute)">最近 30 天</span>
        </div>
        <div class="funnel">
          <div v-for="(f, i) in funnels" :key="f.label" class="funnel-item">
            <div class="funnel-label">
              <span class="w-2 h-2 rounded-full" :style="{ background: f.color }"></span>
              {{ f.label }}
            </div>
            <div class="funnel-bar-wrap">
              <div class="funnel-bar" :style="{ width: f.percent + '%', background: f.color }"></div>
            </div>
            <div class="funnel-value">{{ f.value }}<span class="text-xs" style="color:var(--text-mute)"> / {{ funnels[0].value }}</span></div>
          </div>
        </div>
      </section>

      <!-- 筛选 tabs -->
      <div class="reveal flex flex-wrap items-center gap-2 mb-6">
        <button
          v-for="t in tabs"
          :key="t.value"
          class="tab-btn"
          :class="{ active: activeTab === t.value }"
          @click="activeTab = t.value"
        >
          {{ t.label }}
          <span class="tab-count">{{ countByStatus(t.value) }}</span>
        </button>
        <div class="flex-1"></div>
        <select v-model="sortBy" class="filter-select text-xs py-2">
          <option value="time">按时间排序</option>
          <option value="status">按状态排序</option>
        </select>
      </div>

      <!-- 投递列表 -->
      <div class="flex flex-col gap-4">
        <article
          v-for="item in filteredList"
          :key="item.id"
          class="reveal app-card glass-card p-5 cursor-pointer"
          @click="goJobDetail(item)"
        >
          <div class="flex items-start gap-4">
            <!-- 公司 logo -->
            <div class="app-logo" :style="{ background: item.color }">{{ item.company.charAt(0) }}</div>

            <!-- 主要信息 -->
            <div class="flex-1 min-w-0">
              <div class="flex items-start justify-between gap-3 mb-1">
                <div class="min-w-0">
                  <h3 class="font-bold truncate">{{ item.position }}</h3>
                  <div class="text-xs mt-1" style="color:var(--text-mute)">{{ item.company }} · {{ item.city }} · {{ item.salary }}</div>
                </div>
                <span class="status-chip" :class="'status-' + item.status">{{ statusLabel(item.status) }}</span>
              </div>

              <!-- 进度时间线 -->
              <div class="timeline">
                <div
                  v-for="(step, idx) in item.steps"
                  :key="step.key"
                  class="timeline-step"
                  :class="{ done: step.done, current: step.key === item.status }"
                >
                  <div class="timeline-dot"></div>
                  <div class="timeline-info">
                    <div class="text-xs font-semibold">{{ step.label }}</div>
                    <div v-if="step.time" class="text-[11px]" style="color:var(--text-mute)">{{ step.time }}</div>
                  </div>
                </div>
              </div>

              <!-- 操作 -->
              <div class="flex items-center gap-2 mt-3">
                <button class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold" @click.stop="openChat(item)">
                  <svg class="w-3.5 h-3.5 inline -mt-0.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
                  沟通
                </button>
                <button v-if="item.status === 'interview'" class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold" @click.stop>查看面试通知</button>
                <button v-if="item.status === 'offer'" class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold" style="color:#22c55e" @click.stop>接受 Offer</button>
                <button class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold" style="color:#ef4444" @click.stop="abandon(item)">撤回</button>
              </div>
            </div>

            <!-- 时间 -->
            <div class="text-xs whitespace-nowrap" style="color:var(--text-mute)">{{ item.applyTime }}</div>
          </div>
        </article>
      </div>

      <!-- 空状态 -->
      <div v-if="!filteredList.length" class="empty-state reveal">
        <div class="empty-icon">
          <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">{{ activeTab === 'all' ? '还没有投递记录' : '该状态下暂无记录' }}</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">去职位广场看看，找到心仪的岗位</p>
        <router-link to="/jobs" class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold inline-flex">浏览职位</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getApplications, getApplicationStats, withdrawApplication } from '@/api/applications'
import { formatDateTime } from '@/utils/format'

useScrollAnimations()

const router = useRouter()

const statIcons = {
  total: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>',
  interview: '<path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/>',
  offer: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>',
  rejected: '<circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/>',
}

const stats = ref([
  { label: '总投递', value: 0, color: '#5B4BE0', icon: statIcons.total },
  { label: '面试中', value: 0, color: '#f59e0b', icon: statIcons.interview },
  { label: '已 Offer', value: 0, color: '#22c55e', icon: statIcons.offer },
  { label: '不合适', value: 0, color: '#ef4444', icon: statIcons.rejected },
])

const tabs = [
  { label: '全部', value: 'all' },
  { label: '已投递', value: 'applied' },
  { label: '已查看', value: 'viewed' },
  { label: '面试中', value: 'interview' },
  { label: 'Offer', value: 'offer' },
  { label: '不合适', value: 'rejected' },
]

const activeTab = ref('all')
const sortBy = ref('time')

// 后端状态 0待处理/1已查看/2面试邀约/3已拒绝/4已录用 → 前端阶段
const STATUS_MAP = { 0: 'applied', 1: 'viewed', 2: 'interview', 3: 'rejected', 4: 'offer' }
const FLOW = ['applied', 'viewed', 'interview', 'offer']
const FLOW_LABELS = { applied: '已投递', viewed: '已查看', interview: '面试中', offer: 'Offer' }

function buildStepsFromStatus(status, applyTime) {
  const idx = status === 'rejected' ? 0 : FLOW.indexOf(status)
  return FLOW.map((key, i) => ({
    key,
    label: FLOW_LABELS[key],
    done: status === 'rejected' ? i === 0 : i <= idx,
    time: key === 'applied' ? formatDateTime(applyTime) : null,
  }))
}

function hashColor(str) {
  const palette = ['#5B4BE0', '#7C6BFF', '#f59e0b', '#22c55e', '#06b6d4', '#ec4899', '#8b5cf6', '#84cc16']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return palette[h]
}

function normalize(r) {
  const status = STATUS_MAP[Number(r.status)] || 'applied'
  return {
    id: r.id,
    jobId: r.jobId,
    position: r.jobTitle || '职位',
    company: r.companyName || '企业',
    color: r.color || hashColor(r.companyName),
    city: r.city || '—',
    salary: r.salary || '面议',
    status,
    applyTime: formatDateTime(r.applyTime),
    applyRaw: r.applyTime,
    steps: buildStepsFromStatus(status, r.applyTime),
  }
}

const list = ref([])

async function loadList() {
  try {
    const res = await getApplications({ pageNum: 1, pageSize: 1000 })
    const d = res.data
    const records = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    list.value = records.map(normalize)
  } catch (e) {
    console.error('投递记录加载失败', e)
    ElNotification.error({ title: '加载失败', message: '投递记录加载失败，请稍后重试' })
  }
}

async function loadStats() {
  try {
    const res = await getApplicationStats()
    const d = res.data || {}
    stats.value = [
      { label: '总投递', value: d.total || 0, color: '#5B4BE0', icon: statIcons.total },
      { label: '面试中', value: d.interview || 0, color: '#f59e0b', icon: statIcons.interview },
      { label: '已 Offer', value: d.hired || 0, color: '#22c55e', icon: statIcons.offer },
      { label: '不合适', value: d.rejected || 0, color: '#ef4444', icon: statIcons.rejected },
    ]
  } catch (e) {
    console.error('投递统计加载失败', e)
  }
}

const funnels = computed(() => {
  const total = list.value.length
  const reached = (keys) => list.value.filter(i => keys.includes(i.status)).length
  const rows = [
    { label: '已投递', value: total, color: '#5B4BE0' },
    { label: '已查看', value: reached(['viewed', 'interview', 'offer']), color: '#7C6BFF' },
    { label: '面试中', value: reached(['interview', 'offer']), color: '#06b6d4' },
    { label: 'Offer', value: reached(['offer']), color: '#22c55e' },
  ]
  return rows.map(r => ({ ...r, percent: total ? Math.round((r.value / total) * 100) : 0 }))
})

const filteredList = computed(() => {
  let r = list.value
  if (activeTab.value !== 'all') r = r.filter(i => i.status === activeTab.value)
  if (sortBy.value === 'status') {
    const order = ['applied', 'viewed', 'interview', 'offer', 'rejected']
    r = [...r].sort((a, b) => order.indexOf(a.status) - order.indexOf(b.status))
  } else {
    r = [...r].sort((a, b) => new Date(b.applyRaw || 0) - new Date(a.applyRaw || 0))
  }
  return r
})

function countByStatus(status) {
  if (status === 'all') return list.value.length
  return list.value.filter(i => i.status === status).length
}

function statusLabel(s) {
  return { applied: '已投递', viewed: '已查看', interview: '面试中', offer: 'Offer', rejected: '不合适' }[s] || s
}

function openChat(item) {
  router.push({ path: '/chat', query: { company: item.company } })
}

async function abandon(item) {
  try {
    await withdrawApplication(item.id)
    ElNotification.success({ title: '已撤回', message: `已撤回对「${item.position}」的投递` })
    list.value = list.value.filter(i => i.id !== item.id)
    loadStats()
  } catch (e) {
    console.error('撤回失败', e)
    ElNotification.error({ title: '撤回失败', message: e?.result?.message || '仅待处理的投递可撤回' })
  }
}

function goJobDetail(item) {
  router.push(`/jobs/${item.jobId || item.id}`)
}

onMounted(() => {
  loadList()
  loadStats()
})
</script>

<style scoped>
.stat-card {
  transition: transform .3s;
}
.stat-card:hover { transform: translateY(-3px); }

.funnel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.funnel-item {
  display: grid;
  grid-template-columns: 100px 1fr 80px;
  align-items: center;
  gap: 16px;
}
.funnel-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
}
.funnel-bar-wrap {
  height: 24px;
  border-radius: 12px;
  background: var(--bg-deep);
  overflow: hidden;
}
.funnel-bar {
  height: 100%;
  border-radius: 12px;
  transition: width .8s cubic-bezier(.16,1,.3,1);
}
.funnel-value {
  font-size: 14px;
  font-weight: 700;
  text-align: right;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 500;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.tab-btn:hover { border-color: var(--brand); color: var(--brand); }
.tab-btn.active {
  background: var(--brand);
  color: #fff;
  border-color: transparent;
}
.tab-count {
  padding: 1px 8px;
  border-radius: 999px;
  background: color-mix(in srgb, #000 10%, transparent);
  font-size: 11px;
}
.tab-btn.active .tab-count {
  background: rgba(255, 255, 255, .25);
}

.filter-select {
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  font-size: 13px;
  color: var(--text);
  outline: none;
  cursor: pointer;
}

.app-card {
  transition: transform .3s, border-color .3s;
}
.app-card:hover {
  transform: translateY(-2px);
  border-color: color-mix(in srgb, var(--brand) 20%, var(--glass-border));
}

.app-logo {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 20px;
  flex-shrink: 0;
}

.status-chip {
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}
.status-applied { background: color-mix(in srgb, #94a3b8 15%, transparent); color: #64748b; }
.status-viewed { background: color-mix(in srgb, #7C6BFF 15%, transparent); color: #7C6BFF; }
.status-screening { background: color-mix(in srgb, #f59e0b 15%, transparent); color: #f59e0b; }
.status-interview { background: color-mix(in srgb, #06b6d4 15%, transparent); color: #06b6d4; }
.status-offer { background: color-mix(in srgb, #22c55e 15%, transparent); color: #22c55e; }
.status-rejected { background: color-mix(in srgb, #ef4444 15%, transparent); color: #ef4444; }

.timeline {
  display: flex;
  align-items: center;
  gap: 0;
  margin: 12px 0 4px;
  flex-wrap: wrap;
}
.timeline-step {
  display: flex;
  align-items: center;
  gap: 6px;
  position: relative;
  padding-right: 20px;
}
.timeline-step:not(:last-child)::after {
  content: '';
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 1px;
  background: var(--line);
}
.timeline-step.done:not(:last-child)::after { background: var(--brand); }
.timeline-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-mute);
  opacity: .4;
}
.timeline-step.done .timeline-dot { background: var(--brand); opacity: 1; }
.timeline-step.current .timeline-dot {
  background: var(--brand);
  box-shadow: 0 0 0 4px color-mix(in srgb, var(--brand) 20%, transparent);
}
.timeline-info { font-size: 11px; }

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-mute);
}
.empty-icon {
  width: 96px;
  height: 96px;
  border-radius: 28px;
  background: var(--bg-deep);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
</style>
