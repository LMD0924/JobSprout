<template>
  <div class="company-dashboard-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="发布职位" action-to="/company/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '工作台', to: '/company/dashboard' },
        { label: '职位管理', to: '/company/jobs' },
        { label: '简历管理', to: '/company/resumes' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 企业中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">企业工作台</h1>
        <p class="text-lg" style="color:var(--text-soft)">招聘数据总览，高效管理你的招聘流程</p>
      </section>

      <!-- ============ 欢迎条 ============ -->
      <section class="reveal mb-6">
        <div class="welcome-bar glass-card p-5 md:p-6 flex flex-col md:flex-row md:items-center gap-4">
          <div class="company-logo lg" :style="{ background: company.logoBg }">{{ company.logoText }}</div>
          <div class="flex-1 min-w-0">
            <div class="text-xl md:text-2xl font-black">{{ company.name }}</div>
            <div class="text-sm mt-1" style="color:var(--text-soft)">
              今日收到
              <span class="font-bold" style="color:var(--brand)">{{ todayResumes }}</span>
              份简历
              <span v-if="lastRefresh" class="ml-2 text-xs" style="color:var(--text-mute)">· 更新于 {{ lastRefresh }}</span>
            </div>
          </div>
          <button
            class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-2 self-start md:self-auto"
            :disabled="refreshing"
            @click="handleRefresh"
          >
            <svg class="w-4 h-4" :class="{ 'animate-spin': refreshing }" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24">
              <path d="M3 12a9 9 0 0 1 15-6.7L21 8" /><path d="M21 3v5h-5" /><path d="M21 12a9 9 0 0 1-15 6.7L3 16" /><path d="M3 21v-5h5" />
            </svg>
            {{ refreshing ? '刷新中…' : '刷新' }}
          </button>
        </div>
      </section>

      <!-- ============ 快捷导航 ============ -->
      <section class="reveal mb-6">
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-3">
          <router-link v-for="nav in companyNav" :key="nav.path" :to="nav.path"
            class="nav-chip glass-card p-4 flex items-center gap-3"
            :style="{ '--chip-color': nav.color }">
            <div class="nav-chip-icon" :style="{ background: 'color-mix(in srgb,' + nav.color + ' 14%,transparent)', color: nav.color }">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="nav.icon"></svg>
            </div>
            <span class="text-sm font-semibold">{{ nav.label }}</span>
          </router-link>
        </div>
      </section>

      <!-- ============ 核心指标卡 ============ -->
      <section class="reveal mb-6">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div v-for="m in metrics" :key="m.label" class="stat-mini glass-card p-5">
            <div class="flex items-center justify-between mb-3">
              <div class="metric-icon" :style="{ background: 'color-mix(in srgb,' + m.color + ' 14%,transparent)', color: m.color }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="m.icon"></svg>
              </div>
            </div>
            <div class="text-3xl font-black">{{ m.value }}</div>
            <div class="text-sm mt-1" style="color:var(--text-mute)">{{ m.label }}</div>
          </div>
        </div>
      </section>

      <!-- ============ 招聘漏斗 + 待办事项 ============ -->
      <section class="reveal mb-6 grid lg:grid-cols-3 gap-4">
        <!-- 招聘漏斗 -->
        <div class="glass-card p-5 lg:col-span-2">
          <div class="flex items-center justify-between mb-4">
            <h3 class="font-bold">招聘漏斗</h3>
            <span class="text-xs" style="color:var(--text-mute)">近 30 天</span>
          </div>
          <div class="flex flex-col gap-3">
            <div v-for="(f, i) in funnel" :key="i" class="funnel-step">
              <div class="funnel-step-label">
                <span class="w-2 h-2 rounded-full" :style="{ background: f.color }"></span>
                {{ f.label }}
              </div>
              <div class="funnel-step-bar-wrap">
                <div class="funnel-step-bar" :style="{ width: f.percent + '%', background: f.color }"></div>
              </div>
              <div class="funnel-step-value">{{ f.value.toLocaleString() }}</div>
              <div class="funnel-step-rate">{{ i === 0 || !funnel[0].value ? '100%' : Math.round(f.value / funnel[0].value * 100) + '%' }}</div>
            </div>
          </div>
        </div>

        <!-- 待办事项 -->
        <div class="glass-card p-5">
          <div class="flex items-center justify-between mb-4">
            <h3 class="font-bold">待办事项</h3>
            <span class="text-xs font-semibold" style="color:var(--brand)">{{ todoTotal }} 项</span>
          </div>
          <div class="flex flex-col gap-2">
            <div v-for="t in todos" :key="t.label" class="todo-item" @click="router.push(t.to)">
              <div class="todo-icon" :style="{ background: 'color-mix(in srgb,' + t.color + ' 14%,transparent)', color: t.color }">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="t.icon"></svg>
              </div>
              <div class="flex-1 min-w-0">
                <div class="text-sm font-medium">{{ t.label }}</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ t.desc }}</div>
              </div>
              <div class="todo-count" :style="{ background: 'color-mix(in srgb,' + t.color + ' 14%,transparent)', color: t.color }">{{ t.count }}</div>
              <svg class="w-4 h-4 todo-arrow" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6" /></svg>
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 近期投递 + 面试日程 ============ -->
      <section class="reveal mb-6 grid lg:grid-cols-2 gap-4">
        <!-- 近期投递 -->
        <div class="glass-card p-5">
          <div class="flex items-center justify-between mb-4">
            <h3 class="font-bold">近期投递</h3>
            <router-link to="/company/resumes" class="text-xs font-semibold" style="color:var(--brand)">查看全部 →</router-link>
          </div>
          <div class="flex flex-col gap-2">
            <div v-if="recentApplications.length">
              <div v-for="(a, i) in recentApplications" :key="i" class="apply-row">
                <div class="company-logo" :style="{ background: a.avatarBg }">{{ a.name.charAt(0) }}</div>
                <div class="flex-1 min-w-0">
                  <div class="text-sm font-medium truncate">{{ a.name }}</div>
                  <div class="text-xs mt-0.5 truncate" style="color:var(--text-mute)">{{ a.position }}</div>
                </div>
                <div class="apply-time hidden sm:block">{{ a.time }}</div>
                <el-tag :type="a.statusType" effect="light" size="small">{{ a.status }}</el-tag>
                <el-button link type="primary" size="small" @click="router.push('/company/resumes')">查看简历</el-button>
              </div>
            </div>
            <div v-else class="text-sm py-6 text-center" style="color:var(--text-mute)">暂无新投递</div>
          </div>
        </div>

        <!-- 面试日程 -->
        <div class="glass-card p-5">
          <div class="flex items-center justify-between mb-4">
            <h3 class="font-bold">面试日程</h3>
            <div class="flex gap-1">
              <button v-for="t in scheduleTabs" :key="t.value" class="range-btn" :class="{ active: scheduleTab === t.value }" @click="scheduleTab = t.value">{{ t.label }}</button>
            </div>
          </div>
          <div class="flex flex-col gap-3">
            <div v-if="filteredSchedule.length">
              <div v-for="(s, i) in filteredSchedule" :key="i" class="schedule-card">
                <div class="schedule-time">{{ s.time }}</div>
                <div class="flex-1 min-w-0">
                  <div class="text-sm font-medium truncate">{{ s.candidate }} · {{ s.position }}</div>
                  <div class="text-xs mt-0.5" style="color:var(--text-mute)">面试官：{{ s.interviewer }}</div>
                </div>
                <span class="pulse-dot"></span>
              </div>
            </div>
            <div v-else class="text-sm py-6 text-center" style="color:var(--text-mute)">当天暂无面试安排</div>
          </div>
        </div>
      </section>

      <!-- ============ 快捷操作 ============ -->
      <section class="reveal">
        <h3 class="font-bold mb-4">快捷操作</h3>
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
          <button v-for="q in quickActions" :key="q.label" class="quick-action glass-card p-5 flex flex-col items-start gap-3" @click="router.push(q.to)">
            <div class="quick-icon" :style="{ background: 'color-mix(in srgb,' + q.color + ' 14%,transparent)', color: q.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="q.icon"></svg>
            </div>
            <div>
              <div class="text-sm font-bold">{{ q.label }}</div>
              <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ q.desc }}</div>
            </div>
          </button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getDashboardStats, getCompanyInfo, getResumes, getCompanyJobs } from '@/api/company'
import { getUnreadCount } from '@/api/message'
import { formatRelative, toDate } from '@/utils/format'
useScrollAnimations()
const router = useRouter()

// 快捷导航
const companyNav = [
  { path: '/company/jobs', label: '职位管理', color: '#f59e0b', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { path: '/company/resumes', label: '简历管理', color: '#ec4899', icon: '<path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><rect x="8" y="2" width="8" height="4" rx="1"/>' },
  { path: '/company/interviews', label: '面试管理', color: '#8b5cf6', icon: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>' },
  { path: '/company/chat', label: '在线沟通', color: '#14b8a6', icon: '<path d="M3 12c0-3.9 4-7 9-7s9 3.1 9 7-4 7-9 7c-1.4 0-2.7-.2-3.9-.7L3 21l1.3-3.6C3.5 16.2 3 14.2 3 12z"/>' },
  { path: '/company/profile', label: '企业设置', color: '#64748b', icon: '<circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/>' },
]

// ============ 企业信息 ============
const company = ref({
  name: '企业中心',
  logoText: '企',
  logoBg: 'linear-gradient(135deg,#5B4BE0,#7C6BFF)',
})
const todayResumes = ref(0)
const refreshing = ref(false)
const lastRefresh = ref('')

const stats = ref({ totalJobs: 0, activeJobs: 0, totalApplies: 0, pendingApplies: 0, todayApplies: 0 })
const counts = ref({ 0: 0, 1: 0, 2: 0, 3: 0, 4: 0 })
const pendingAuditJobs = ref(0)
const unread = ref(0)

const STATUS_META = {
  0: { label: '待筛选', type: 'warning' },
  1: { label: '已查看', type: 'info' },
  2: { label: '面试邀约', type: 'primary' },
  3: { label: '已拒绝', type: 'danger' },
  4: { label: '已录用', type: 'success' },
}

function hashColor(str) {
  const palette = ['#5B4BE0', '#06b6d4', '#f59e0b', '#22c55e', '#ec4899', '#8b5cf6', '#f97316', '#ef4444']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return `linear-gradient(135deg,${palette[h]},${palette[(h + 1) % palette.length]})`
}

// ============ 核心指标 ============
const metrics = computed(() => [
  { label: '今日新简历', value: stats.value.todayApplies, color: '#5B4BE0', icon: '<path d="M4 4h16v16H4z"/><path d="M4 9h16M9 4v16"/>' },
  { label: '在招职位', value: stats.value.activeJobs, color: '#f59e0b', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '待安排面试', value: counts.value[1], color: '#06b6d4', icon: '<path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/>' },
  { label: '已发 Offer', value: counts.value[4], color: '#22c55e', icon: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>' },
])

// ============ 待办事项 ============
const todos = computed(() => [
  { label: '待处理简历', desc: '需筛选新投递', count: stats.value.pendingApplies, color: '#5B4BE0', to: '/company/resumes', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '待回复消息', desc: '候选人咨询', count: unread.value, color: '#06b6d4', to: '/company/chat', icon: '<path d="M3 12c0-3.9 4-7 9-7s9 3.1 9 7-4 7-9 7c-1.4 0-2.7-.2-3.9-.7L3 21l1.3-3.6C3.5 16.2 3 14.2 3 12z"/>' },
  { label: '待安排面试', desc: '候选人待面试', count: counts.value[1], color: '#f59e0b', to: '/company/interviews', icon: '<path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/>' },
  { label: '待审批', desc: '职位待审核', count: pendingAuditJobs.value, color: '#ec4899', to: '/company/jobs', icon: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>' },
])
const todoTotal = computed(() => todos.value.reduce((s, t) => s + t.count, 0))

// ============ 招聘漏斗（真实投递阶段） ============
const funnel = computed(() => {
  const applied = stats.value.totalApplies
  const viewed = counts.value[1] + counts.value[2] + counts.value[4]
  const interview = counts.value[2] + counts.value[4]
  const offer = counts.value[4]
  const pct = (v) => (applied ? Math.round((v / applied) * 100) : 0)
  return [
    { label: '投递', value: applied, percent: 100, color: '#5B4BE0' },
    { label: '已查看', value: viewed, percent: pct(viewed), color: '#7C6BFF' },
    { label: '面试邀约', value: interview, percent: pct(interview), color: '#06b6d4' },
    { label: '已录用', value: offer, percent: pct(offer), color: '#22c55e' },
  ]
})

// ============ 近期投递 ============
const recentApplications = ref([])
function normalizeRecent(a) {
  const status = Number(a.status)
  const meta = STATUS_META[status] || { label: '待筛选', type: 'warning' }
  const name = a.realName || '求职者'
  return {
    name,
    position: a.jobTitle || '职位',
    time: formatRelative(a.applyTime),
    status: meta.label,
    statusType: meta.type,
    avatarBg: hashColor(name),
  }
}

// ============ 面试日程 ============
const scheduleTab = ref('today')
const scheduleTabs = [
  { label: '今日', value: 'today' },
  { label: '明日', value: 'tomorrow' },
]
const schedules = ref({ today: [], tomorrow: [] })
const filteredSchedule = computed(() => schedules.value[scheduleTab.value] || [])

function dayKey(d) {
  return `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}`
}
function normalizeInterview(it) {
  const d = toDate(it.interviewTime)
  const hhmm = d ? `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}` : '—'
  let interviewer = '—'
  if (it.remark) {
    const m = String(it.remark).match(/面试官[:：]\s*([^；;]+)/)
    if (m) interviewer = m[1].trim()
  }
  return { time: hhmm, candidate: it.studentName || '候选人', position: it.jobTitle || '职位', interviewer, _d: d }
}
function buildSchedule(list) {
  const now = new Date()
  const tomorrow = new Date(now)
  tomorrow.setDate(tomorrow.getDate() + 1)
  const kToday = dayKey(now)
  const kTomorrow = dayKey(tomorrow)
  const today = []
  const tomorrowList = []
  list.forEach((it) => {
    const n = normalizeInterview(it)
    if (!n._d) return
    const key = dayKey(n._d)
    if (key === kToday) today.push(n)
    else if (key === kTomorrow) tomorrowList.push(n)
  })
  schedules.value = { today, tomorrow: tomorrowList }
}

// ============ 数据加载 ============
async function loadDashboard() {
  refreshing.value = true
  try {
    const [dashRes, infoRes, resumeRes, jobRes] = await Promise.all([
      getDashboardStats(),
      getCompanyInfo().catch(() => null),
      getResumes({ page: 1, pageSize: 1000 }).catch(() => null),
      getCompanyJobs({ page: 1, pageSize: 1000 }).catch(() => null),
    ])
    const d = dashRes.data || {}
    stats.value = {
      totalJobs: Number(d.totalJobs) || 0,
      activeJobs: Number(d.activeJobs) || 0,
      totalApplies: Number(d.totalApplies) || 0,
      pendingApplies: Number(d.pendingApplies) || 0,
      todayApplies: Number(d.todayApplies) || 0,
    }
    todayResumes.value = stats.value.todayApplies

    const info = infoRes && infoRes.data
    if (info && info.companyName) {
      company.value = { name: info.companyName, logoText: info.companyName.charAt(0), logoBg: company.value.logoBg }
    }

    const recs = (resumeRes && resumeRes.data && resumeRes.data.records) || []
    const c = { 0: 0, 1: 0, 2: 0, 3: 0, 4: 0 }
    recs.forEach((r) => {
      const k = Number(r.status)
      if (k in c) c[k] += 1
    })
    counts.value = c

    const jobs = (jobRes && jobRes.data && jobRes.data.records) || []
    pendingAuditJobs.value = jobs.filter((j) => Number(j.auditStatus) === 0).length

    recentApplications.value = (d.recentApplications || []).map(normalizeRecent)
    buildSchedule(d.upcomingInterviews || [])

    getUnreadCount().then((r) => {
      const v = r.data
      unread.value = Number((v && typeof v === 'object' ? v.count : v)) || 0
    }).catch(() => {})

    lastRefresh.value = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } catch (e) {
    console.error('工作台加载失败', e)
    ElNotification.error({ title: '加载失败', message: '工作台数据加载失败，请稍后重试' })
  } finally {
    refreshing.value = false
  }
}

function handleRefresh() {
  loadDashboard()
}

onMounted(loadDashboard)

// ============ 快捷操作 ============
const quickActions = [
  { label: '发布职位', desc: '新增招聘职位', color: '#5B4BE0', to: '/company/jobs', icon: '<path d="M12 5v14M5 12h14"/>' },
  { label: '批量处理简历', desc: '高效筛选简历', color: '#06b6d4', to: '/company/resumes', icon: '<path d="M4 4h16v16H4z"/><path d="M4 9h16M9 4v16"/>' },
  { label: '安排面试', desc: '预约面试时间', color: '#f59e0b', to: '/company/interviews', icon: '<path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/>' },
  { label: '查看报表', desc: '招聘数据分析', color: '#ec4899', to: '/company/dashboard', icon: '<path d="M3 3v18h18"/><path d="m7 14 3-4 3 2 4-6"/>' },
]
</script>

<style scoped>
/* 欢迎条 */
.welcome-bar { align-items: center; }

/* 企业 logo */
.company-logo {
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  width: 44px; height: 44px;
  border-radius: 12px;
  color: #fff;
  font-weight: 800;
  font-size: 16px;
}
.company-logo.lg {
  width: 56px; height: 56px;
  font-size: 22px;
  border-radius: 16px;
}

/* 趋势标签 */
.trend {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 6px;
}
.trend.up { color: #22c55e; background: color-mix(in srgb, #22c55e 12%, transparent); }
.trend.down { color: #ef4444; background: color-mix(in srgb, #ef4444 12%, transparent); }

/* ============ 快捷导航 chip ============ */
.nav-chip {
  border: 1px solid var(--glass-border);
  transition: transform .3s, box-shadow .3s, border-color .3s;
}
.nav-chip:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px -18px var(--shadow-strong);
  border-color: color-mix(in srgb, var(--chip-color) 45%, var(--glass-border));
}
.nav-chip-icon {
  display: flex; align-items: center; justify-content: center;
  width: 36px; height: 36px;
  border-radius: 10px;
  flex-shrink: 0;
}

/* 统计小卡 */
.stat-mini { transition: transform .3s, box-shadow .3s; }
.stat-mini:hover { transform: translateY(-3px); box-shadow: 0 16px 40px -16px var(--shadow-strong); }

/* 指标图标 */
.metric-icon {
  display: flex; align-items: center; justify-content: center;
  width: 40px; height: 40px;
  border-radius: 12px;
}

/* ============ 招聘漏斗 ============ */
.funnel-step {
  display: grid;
  grid-template-columns: 88px 1fr 72px 48px;
  align-items: center;
  gap: 12px;
}
.funnel-step-label {
  display: flex; align-items: center; gap: 6px;
  font-size: 13px; font-weight: 500;
}
.funnel-step-bar-wrap {
  height: 24px;
  border-radius: 12px;
  background: var(--bg-deep);
  overflow: hidden;
}
.funnel-step-bar {
  height: 100%;
  min-width: 8px;
  border-radius: 12px;
  transition: width .8s cubic-bezier(.16,1,.3,1);
}
.funnel-step-value {
  font-size: 14px; font-weight: 700;
  text-align: right;
}
.funnel-step-rate {
  font-size: 12px;
  color: var(--text-mute);
  text-align: right;
}

/* ============ 待办事项 ============ */
.todo-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: var(--bg-deep);
  cursor: pointer;
  transition: transform .2s, background .2s, box-shadow .2s;
}
.todo-item:hover {
  transform: translateX(4px);
  background: color-mix(in srgb, var(--brand) 6%, var(--bg-deep));
  box-shadow: 0 12px 28px -20px var(--shadow-strong);
}
.todo-icon {
  display: flex; align-items: center; justify-content: center;
  width: 32px; height: 32px;
  border-radius: 10px;
  flex-shrink: 0;
}
.todo-count {
  min-width: 26px;
  height: 24px;
  padding: 0 8px;
  border-radius: 999px;
  display: inline-flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 800;
  flex-shrink: 0;
}
.todo-arrow { color: var(--text-mute); transition: transform .2s; }
.todo-item:hover .todo-arrow { transform: translateX(2px); color: var(--brand); }

/* ============ 近期投递行 ============ */
.apply-row {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: var(--bg-deep);
  transition: transform .2s, background .2s;
}
.apply-row:hover {
  transform: translateX(4px);
  background: color-mix(in srgb, var(--brand) 6%, var(--bg-deep));
}
.apply-time {
  font-size: 12px;
  color: var(--text-mute);
  white-space: nowrap;
}

/* ============ 面试日程卡 ============ */
.schedule-card {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 14px;
  border-radius: 14px;
  background: var(--bg-deep);
  border-left: 3px solid var(--brand);
  transition: transform .2s, box-shadow .2s;
}
.schedule-card:hover {
  transform: translateX(4px);
  box-shadow: 0 12px 28px -20px var(--shadow-strong);
}
.schedule-time {
  font-size: 14px; font-weight: 800;
  color: var(--brand);
  font-variant-numeric: tabular-nums;
  flex-shrink: 0;
  min-width: 48px;
}

/* ============ 时间范围按钮 ============ */
.range-btn {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  border: none;
}
.range-btn:hover { color: var(--brand); }
.range-btn.active {
  background: var(--brand);
  color: #fff;
}

/* ============ 快捷操作 ============ */
.quick-action {
  text-align: left;
  border: 1px solid var(--glass-border);
  cursor: pointer;
  transition: transform .3s, box-shadow .3s, border-color .3s;
}
.quick-action:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 40px -18px var(--shadow-strong);
  border-color: color-mix(in srgb, var(--brand) 35%, var(--glass-border));
}
.quick-icon {
  display: flex; align-items: center; justify-content: center;
  width: 44px; height: 44px;
  border-radius: 12px;
}

/* el-button 链接样式微调，贴合品牌色 */
:deep(.el-button.is-link) { font-weight: 600; }

@media (max-width: 640px) {
  .funnel-step { grid-template-columns: 72px 1fr 56px 40px; gap: 8px; }
}
</style>
