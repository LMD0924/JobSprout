<template>
  <div class="audit-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="返回前台"
      action-to="/home"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据看板', to: '/admin/dashboard' },
        { label: '用户管理', to: '/admin/users' },
        { label: '职位审核', to: '/admin/jobs' },
        { label: '审计风控', to: '/admin/audit' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-8">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <div class="flex flex-col md:flex-row md:items-end justify-between gap-4">
          <div>
            <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">审计风控看板</h1>
            <p class="text-lg" style="color:var(--text-soft)">实时掌握平台操作动态与异常行为</p>
          </div>
          <div class="flex items-center gap-2 text-xs px-3 py-2 rounded-xl glass-card" style="color:var(--text-mute)">
            <span class="live-dot"></span> 数据更新于 {{ updatedAt }}
          </div>
        </div>
      </section>

      <!-- 统计卡片 -->
      <section class="reveal grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <div v-for="card in statCards" :key="card.label" class="stat-card glass-card p-5">
          <div class="flex items-start justify-between mb-4">
            <div class="stat-icon" :style="{ background: 'color-mix(in srgb,' + card.color + ' 14%,transparent)', color: card.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="card.icon"></svg>
            </div>
            <span v-if="card.tag" class="stat-tag" :style="{ color: card.color, background: 'color-mix(in srgb,' + card.color + ' 12%,transparent)' }">{{ card.tag }}</span>
          </div>
          <div class="text-3xl font-black">{{ card.value.toLocaleString() }}</div>
          <div class="text-sm mt-1.5" style="color:var(--text-mute)">{{ card.label }}</div>
        </div>
      </section>

      <!-- 趋势图 -->
      <section class="reveal glass-card p-5 md:p-6 mb-6">
        <div class="flex flex-wrap items-center justify-between gap-3 mb-4">
          <div>
            <h3 class="font-bold text-lg">近 7 天操作量趋势</h3>
            <p class="text-xs mt-1" style="color:var(--text-mute)">按天统计全部操作与失败操作</p>
          </div>
          <div class="flex items-center gap-4 text-xs" style="color:var(--text-soft)">
            <span class="flex items-center gap-1.5"><span class="legend-dot" style="background:#5B4BE0"></span>总操作量</span>
            <span class="flex items-center gap-1.5"><span class="legend-dot" style="background:#ef4444"></span>失败操作</span>
          </div>
        </div>
        <div v-if="trendLoading" class="flex items-center justify-center h-[260px]" style="color:var(--text-mute)">
          <div class="loading-ring"></div>
        </div>
        <EChart v-else-if="trend.length" :option="trendOption" height="260px" />
        <div v-else class="flex items-center justify-center h-[260px] text-sm" style="color:var(--text-mute)">暂无趋势数据</div>
      </section>

      <!-- 异常行为 -->
      <section class="reveal glass-card p-5 md:p-6">
        <div class="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-5">
          <div>
            <h3 class="font-bold text-lg">异常行为监控</h3>
            <p class="text-xs mt-1" style="color:var(--text-mute)">近 1 小时内同 IP + 用户 + 操作类型的高频行为聚合</p>
          </div>
          <div class="flex flex-wrap items-center gap-2">
            <button v-for="t in levelTabs" :key="t.value" class="level-tab" :class="{ active: activeLevel === t.value }" @click="activeLevel = t.value">
              {{ t.label }} <span class="level-count">{{ countByLevel(t.value) }}</span>
            </button>
          </div>
        </div>

        <div v-if="riskLoading" class="flex items-center justify-center py-16" style="color:var(--text-mute)">
          <div class="loading-ring"></div>
        </div>
        <template v-else>
          <div class="table-scroll">
            <table class="risk-table">
              <thead>
                <tr>
                  <th>IP 地址</th>
                  <th>用户 ID</th>
                  <th>操作类型</th>
                  <th>操作次数</th>
                  <th>风险等级</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(row, i) in filteredRisks" :key="i">
                  <td class="font-mono text-xs">{{ row.ip }}</td>
                  <td class="text-sm">{{ row.userId || '—' }}</td>
                  <td class="text-sm">{{ row.operation }}</td>
                  <td>
                    <div class="flex items-center gap-2">
                      <div class="count-track"><div class="count-fill" :style="{ width: countWidth(row.count) + '%', background: levelColor(row.level) }"></div></div>
                      <span class="text-sm font-bold">{{ row.count }}</span>
                    </div>
                  </td>
                  <td><span class="risk-chip" :class="'risk-' + row.level">{{ levelLabel(row.level) }}</span></td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-if="!filteredRisks.length" class="empty-state">
            <div class="empty-icon">
              <svg class="w-12 h-12" fill="none" stroke="currentColor" stroke-width="1.4" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" /></svg>
            </div>
            <p class="text-sm mt-4">{{ risks.length ? '该等级下暂无异常行为' : '当前没有检测到异常行为' }}</p>
          </div>
        </template>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import EChart from '@/components/EChart.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { auditOverview, auditRisk, auditTrend } from '@/api/boost'

useScrollAnimations()

const loading = ref(true)
const trendLoading = ref(true)
const riskLoading = ref(true)
const overview = ref({})
const risks = ref([])
const trend = ref([])
const activeLevel = ref('all')
const updatedAt = ref('—')

const statIcons = {
  operations: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><polyline points="14 2 14 8 20 8" /><line x1="8" y1="13" x2="16" y2="13" /><line x1="8" y1="17" x2="13" y2="17" />',
  failed: '<circle cx="12" cy="12" r="10" /><line x1="15" y1="9" x2="9" y2="15" /><line x1="9" y1="9" x2="15" y2="15" />',
  users: '<path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" /><path d="M22 21v-2a4 4 0 0 0-3-3.87" />',
  ip: '<rect x="3" y="3" width="18" height="18" rx="3" /><line x1="3" y1="9" x2="21" y2="9" /><line x1="9" y1="21" x2="9" y2="9" /><circle cx="15" cy="15" r="1" fill="currentColor" />',
}

const statCards = computed(() => {
  const d = overview.value || {}
  const num = (v) => Math.max(0, Number(v ?? 0) || 0)
  return [
    { label: '今日操作数', value: num(d.todayOperations ?? d.todayOps ?? d.operations), color: '#5B4BE0', icon: statIcons.operations, tag: '今日' },
    { label: '失败操作数', value: num(d.failedOperations ?? d.failedOps ?? d.failed), color: '#ef4444', icon: statIcons.failed, tag: '需关注' },
    { label: '活跃用户数', value: num(d.activeUsers ?? d.users), color: '#22c55e', icon: statIcons.users, tag: '今日' },
    { label: '可疑 IP 数', value: num(d.suspiciousIps ?? d.suspiciousIP ?? d.ips), color: '#f59e0b', icon: statIcons.ip, tag: '今日' },
  ]
})

const levelTabs = [
  { label: '全部', value: 'all' },
  { label: '高风险', value: 'high' },
  { label: '中风险', value: 'medium' },
  { label: '低风险', value: 'low' },
]

function levelKey(level) {
  const l = String(level ?? '').toLowerCase()
  if (l === 'high' || l === '3' || level === '高') return 'high'
  if (l === 'medium' || l === 'mid' || l === '2' || level === '中') return 'medium'
  return 'low'
}

function levelLabel(level) {
  return { high: '高风险', medium: '中风险', low: '低风险' }[levelKey(level)]
}

function levelColor(level) {
  return { high: '#ef4444', medium: '#f59e0b', low: '#eab308' }[levelKey(level)]
}

function normalizeRisk(r) {
  return {
    ip: r.ip || '—',
    userId: r.userId ?? r.userIdStr ?? '—',
    operation: r.operation || r.action || '未知操作',
    count: Math.max(0, Number(r.count ?? 0) || 0),
    level: levelKey(r.level),
  }
}

const filteredRisks = computed(() => activeLevel.value === 'all' ? risks.value : risks.value.filter((r) => r.level === activeLevel.value))

function countByLevel(v) {
  return v === 'all' ? risks.value.length : risks.value.filter((r) => r.level === v).length
}

const maxCount = computed(() => Math.max(1, ...risks.value.map((r) => r.count)))
function countWidth(count) {
  return Math.max(6, Math.round((count / maxCount.value) * 100))
}

function normalizeTrend(t) {
  return {
    date: t.date || t.day || '—',
    total: Math.max(0, Number(t.total ?? 0) || 0),
    failed: Math.max(0, Number(t.failed ?? 0) || 0),
  }
}

const trendOption = computed(() => {
  const isDark = document.documentElement.classList.contains('dark')
  const textColor = isDark ? '#9DA2B8' : '#575C75'
  const lineColor = isDark ? 'rgba(124,107,255,.12)' : 'rgba(0,0,0,.06)'
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 40, right: 16, top: 16, bottom: 28 },
    xAxis: {
      type: 'category',
      data: trend.value.map((t) => t.date),
      axisLine: { lineStyle: { color: lineColor } },
      axisLabel: { color: textColor, fontSize: 11 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: lineColor } },
      axisLabel: { color: textColor, fontSize: 11 },
    },
    series: [
      {
        name: '总操作量',
        type: 'bar',
        barMaxWidth: 28,
        data: trend.value.map((t) => t.total),
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [
            { offset: 0, color: 'rgba(91,75,224,.9)' },
            { offset: 1, color: 'rgba(91,75,224,.25)' },
          ] },
        },
      },
      {
        name: '失败操作',
        type: 'line',
        smooth: true,
        symbolSize: 7,
        data: trend.value.map((t) => t.failed),
        lineStyle: { width: 2.5, color: '#ef4444' },
        itemStyle: { color: '#ef4444' },
      },
    ],
  }
})

function toArray(d) {
  if (Array.isArray(d)) return d
  if (d && Array.isArray(d.records)) return d.records
  if (d && Array.isArray(d.list)) return d.list
  if (d && Array.isArray(d.points)) return d.points
  return []
}

async function loadOverview() {
  try {
    const res = await auditOverview()
    overview.value = (res && res.data) || {}
  } catch (e) {
    console.error('审计概览加载失败', e)
    ElNotification.error({ title: '加载失败', message: e?.result?.message || '审计概览加载失败' })
  } finally {
    loading.value = false
    updatedAt.value = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
}

async function loadRisk() {
  riskLoading.value = true
  try {
    const res = await auditRisk()
    risks.value = toArray(res && res.data).map(normalizeRisk)
  } catch (e) {
    console.error('异常行为加载失败', e)
    ElNotification.error({ title: '加载失败', message: e?.result?.message || '异常行为加载失败' })
  } finally {
    riskLoading.value = false
  }
}

async function loadTrend() {
  trendLoading.value = true
  try {
    const res = await auditTrend()
    trend.value = toArray(res && res.data).map(normalizeTrend)
  } catch (e) {
    console.error('趋势数据加载失败', e)
    ElNotification.error({ title: '加载失败', message: e?.result?.message || '趋势数据加载失败' })
  } finally {
    trendLoading.value = false
  }
}

onMounted(() => {
  loadOverview()
  loadRisk()
  loadTrend()
})
</script>

<style scoped>
.live-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #22c55e;
  box-shadow: 0 0 0 3px color-mix(in srgb, #22c55e 18%, transparent);
}
.stat-card { transition: transform .3s; }
.stat-card:hover { transform: translateY(-3px); }
.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-tag { padding: 3px 9px; border-radius: 999px; font-size: 11px; font-weight: 600; }
.legend-dot { width: 8px; height: 8px; border-radius: 3px; display: inline-block; }

.level-tab {
  padding: 7px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.level-tab:hover { border-color: var(--brand); color: var(--brand); }
.level-tab.active { background: var(--brand); color: #fff; border-color: transparent; }
.level-count {
  padding: 0 6px;
  border-radius: 999px;
  background: color-mix(in srgb, #000 8%, transparent);
  font-size: 11px;
}
.level-tab.active .level-count { background: rgba(255, 255, 255, .25); }

.table-scroll { overflow-x: auto; }
.risk-table { width: 100%; border-collapse: collapse; min-width: 620px; }
.risk-table th {
  text-align: left;
  font-size: 12px;
  font-weight: 600;
  padding: 12px 14px;
  color: var(--text-mute);
  background: var(--bg-deep);
  white-space: nowrap;
}
.risk-table td { padding: 12px 14px; border-top: 1px solid var(--line); }
.risk-table tbody tr { transition: background .15s; }
.risk-table tbody tr:hover { background: color-mix(in srgb, var(--brand) 4%, transparent); }
.count-track {
  width: 80px;
  height: 6px;
  border-radius: 3px;
  background: var(--bg-deep);
  overflow: hidden;
}
.count-fill { height: 100%; border-radius: 3px; transition: width .6s cubic-bezier(.16,1,.3,1); }
.risk-chip { padding: 4px 11px; border-radius: 999px; font-size: 11px; font-weight: 700; white-space: nowrap; }
.risk-high { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.risk-medium { background: color-mix(in srgb, #f59e0b 16%, transparent); color: #f59e0b; }
.risk-low { background: color-mix(in srgb, #eab308 18%, transparent); color: #a16207; }

.empty-state { text-align: center; padding: 46px 20px; color: var(--text-mute); }
.empty-icon {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  background: var(--bg-deep);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.loading-ring {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 3px solid var(--card-border);
  border-top-color: var(--brand);
  animation: spin .8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
