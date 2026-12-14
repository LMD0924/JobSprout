<template>
  <div class="data-dashboard-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="浏览职位"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据驾驶舱', to: '/data-dashboard' },
        { label: '投递记录', to: '/applications' },
        { label: '信誉度', to: '/credit' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="flex flex-wrap items-start justify-between gap-4">
          <div>
            <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 数据驾驶舱</div>
            <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">求职数据驾驶舱</h1>
            <p class="text-lg" style="color:var(--text-soft)">用数据看清求职进展，让每一步都更有方向</p>
          </div>
          <router-link to="/cube-dashboard" class="cube-entry-btn">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2l9 5-9 5-9-5 9-5z"/><path d="M3 7v10l9 5 9-5V7"/><path d="M12 12v10"/>
            </svg>
            立体魔方看板
            <span class="cube-entry-arrow">→</span>
          </router-link>
        </div>
      </section>

      <!-- 核心指标 -->
      <section class="reveal mb-6">
        <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <div v-for="card in statCards" :key="card.label" class="stat-card glass-card p-5">
            <div class="flex items-center justify-between mb-3">
              <div class="metric-icon" :style="{ background: 'color-mix(in srgb,' + card.color + ' 14%,transparent)', color: card.color }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="card.icon"></svg>
              </div>
            </div>
            <div class="text-3xl font-black">{{ card.value.toLocaleString() }}</div>
            <div class="text-sm mt-1" style="color:var(--text-mute)">{{ card.label }}</div>
          </div>
        </div>
      </section>

      <!-- 漏斗 + 趋势 -->
      <div class="grid lg:grid-cols-2 gap-4 mb-6">
        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-2">
            <h3 class="font-bold">求职转化漏斗</h3>
            <span class="text-xs" style="color:var(--text-mute)">从投递到 Offer</span>
          </div>
          <div ref="funnelRef" class="chart-box h-[300px]"></div>
        </section>

        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-2">
            <h3 class="font-bold">近 30 天投递趋势</h3>
            <span class="text-xs" style="color:var(--text-mute)">每日投递量</span>
          </div>
          <div ref="trendRef" class="chart-box h-[300px]"></div>
        </section>
      </div>

      <!-- 薪资分布 + 能力雷达 -->
      <div class="grid lg:grid-cols-2 gap-4">
        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-2">
            <h3 class="font-bold">投递职位薪资分布</h3>
            <span class="text-xs" style="color:var(--text-mute)">按职位数统计</span>
          </div>
          <div ref="salaryRef" class="chart-box h-[300px]"></div>
        </section>

        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-2">
            <h3 class="font-bold">能力雷达</h3>
            <span class="text-xs" style="color:var(--text-mute)">综合能力评估</span>
          </div>
          <div ref="radarRef" class="chart-box h-[300px]"></div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import {
  statsOverview,
  statsFunnel,
  statsTrend,
  statsSalary,
  statsAbility,
} from '@/api/boost'

useScrollAnimations()

const statCards = ref([
  { label: '总投递', value: 0, color: '#5B4BE0', icon: '<path d="M22 2 11 13"/><path d="M22 2 15 22l-4-9-9-4 20-7z"/>' },
  { label: '面试数', value: 0, color: '#22c55e', icon: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M16 3v4M8 3v4M3 11h18"/>' },
  { label: '收藏数', value: 0, color: '#f59e0b', icon: '<path d="m12 3 2.9 5.9 6.5.9-4.7 4.6 1.1 6.5-5.8-3.1-5.8 3.1 1.1-6.5L2.6 9.8l6.5-.9L12 3z"/>' },
  { label: '待处理数', value: 0, color: '#06b6d4', icon: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>' },
])

// ============ 图表容器与实例 ============
const funnelRef = ref(null)
const trendRef = ref(null)
const salaryRef = ref(null)
const radarRef = ref(null)
let funnelChart = null
let trendChart = null
let salaryChart = null
let radarChart = null
let themeObserver = null

const funnelData = ref(null)
const trendData = ref([])
const salaryData = ref([])
const abilityData = ref(null)

const num = (v) => {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

function getColors() {
  const isDark = document.documentElement.classList.contains('dark')
  return {
    isDark,
    text: isDark ? '#9DA2B8' : '#575C75',
    line: isDark ? 'rgba(124,107,255,.14)' : 'rgba(0,0,0,.07)',
    split: isDark ? 'rgba(255,255,255,.05)' : 'rgba(0,0,0,.05)',
  }
}

function emptyGraphic(color) {
  return [{
    type: 'text',
    left: 'center',
    top: 'middle',
    silent: true,
    style: { text: '暂无数据', fill: color, fontSize: 14, fontWeight: 500 },
  }]
}

const FUNNEL_STAGES = [
  { key: 'applied', name: '已投递' },
  { key: 'viewed', name: '被查看' },
  { key: 'interviewInvited', name: '面试邀请' },
  { key: 'interviewed', name: '已面试' },
  { key: 'offerReceived', name: '收到 Offer' },
]
const FUNNEL_COLORS = ['#5B4BE0', '#6D5CE8', '#7C6BFF', '#A78BFA', '#22C55E']

function renderFunnel() {
  if (!funnelChart) return
  const c = getColors()
  const d = funnelData.value || {}
  const values = FUNNEL_STAGES.map((s) => num(d[s.key]))
  const hasData = values.some((v) => v > 0)
  funnelChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (p) => `${p.name}：${p.value}`,
    },
    graphic: hasData ? [] : emptyGraphic(c.text),
    series: [{
      type: 'funnel',
      left: '10%',
      top: 12,
      bottom: 12,
      width: '80%',
      minSize: '24%',
      maxSize: '100%',
      sort: 'none',
      gap: 4,
      funnelAlign: 'center',
      label: {
        show: true,
        position: 'inside',
        color: '#fff',
        fontSize: 12,
        formatter: (p) => `${p.name} ${p.value}`,
      },
      itemStyle: { borderWidth: 0, borderRadius: 4 },
      data: FUNNEL_STAGES.map((s, i) => ({
        name: s.name,
        value: values[i],
        itemStyle: { color: FUNNEL_COLORS[i] },
      })),
    }],
  }, true)
}

function last30Labels() {
  const out = []
  const now = new Date()
  for (let i = 29; i >= 0; i--) {
    const d = new Date(now.getTime() - i * 86400000)
    out.push(`${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`)
  }
  return out
}

function renderTrend() {
  if (!trendChart) return
  const c = getColors()
  const list = Array.isArray(trendData.value) ? trendData.value : []
  const labels = list.length
    ? list.map((p) => String(p.date ?? '').slice(5))
    : last30Labels()
  const values = list.map((p) => num(p.count))
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 14, top: 20, bottom: 30 },
    graphic: list.length ? [] : emptyGraphic(c.text),
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: labels,
      axisLine: { lineStyle: { color: c.line } },
      axisTick: { show: false },
      axisLabel: {
        color: c.text,
        fontSize: 11,
        interval: Math.max(0, Math.ceil(labels.length / 7) - 1),
      },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: c.split } },
      axisLabel: { color: c.text, fontSize: 11 },
    },
    series: [{
      name: '投递',
      type: 'line',
      smooth: true,
      showSymbol: false,
      data: values,
      lineStyle: { width: 3, color: '#5B4BE0' },
      itemStyle: { color: '#5B4BE0' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(91,75,224,.30)' },
          { offset: 1, color: 'rgba(91,75,224,0)' },
        ]),
      },
    }],
  }, true)
}

function renderSalary() {
  if (!salaryChart) return
  const c = getColors()
  const list = Array.isArray(salaryData.value) ? salaryData.value : []
  salaryChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 36, right: 14, top: 20, bottom: 46 },
    graphic: list.length ? [] : emptyGraphic(c.text),
    xAxis: {
      type: 'category',
      data: list.map((p) => p.range || ''),
      axisLine: { lineStyle: { color: c.line } },
      axisTick: { show: false },
      axisLabel: {
        color: c.text,
        fontSize: 11,
        rotate: list.length > 5 ? 18 : 0,
      },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: c.split } },
      axisLabel: { color: c.text, fontSize: 11 },
    },
    series: [{
      name: '职位数',
      type: 'bar',
      barMaxWidth: 36,
      data: list.map((p) => num(p.count)),
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#7C6BFF' },
          { offset: 1, color: '#5B4BE0' },
        ]),
      },
    }],
  }, true)
}

function renderRadar() {
  if (!radarChart) return
  const c = getColors()
  const dims = Array.isArray(abilityData.value?.dimensions) ? abilityData.value.dimensions : []
  const hasData = dims.length > 0
  radarChart.setOption({
    tooltip: {},
    graphic: hasData ? [] : emptyGraphic(c.text),
    radar: {
      indicator: hasData
        ? dims.map((d) => ({ name: d.name || '', max: 100 }))
        : [{ name: '暂无数据', max: 100 }],
      radius: '64%',
      center: ['50%', '54%'],
      axisName: { color: c.text, fontSize: 11 },
      splitLine: { lineStyle: { color: c.line } },
      splitArea: { areaStyle: { color: ['transparent', 'transparent'] } },
      axisLine: { lineStyle: { color: c.line } },
    },
    series: [{
      type: 'radar',
      data: hasData ? [{
        name: '能力评估',
        value: dims.map((d) => num(d.score)),
        itemStyle: { color: '#5B4BE0' },
        lineStyle: { color: '#5B4BE0', width: 2 },
        areaStyle: { color: 'rgba(91,75,224,.28)' },
      }] : [],
    }],
  }, true)
}

function renderAllCharts() {
  renderFunnel()
  renderTrend()
  renderSalary()
  renderRadar()
}

function handleResize() {
  funnelChart?.resize()
  trendChart?.resize()
  salaryChart?.resize()
  radarChart?.resize()
}

function initCharts() {
  if (funnelRef.value) funnelChart = echarts.init(funnelRef.value)
  if (trendRef.value) trendChart = echarts.init(trendRef.value)
  if (salaryRef.value) salaryChart = echarts.init(salaryRef.value)
  if (radarRef.value) radarChart = echarts.init(radarRef.value)
}

async function loadData() {
  const [overview, funnel, trend, salary, ability] = await Promise.allSettled([
    statsOverview(),
    statsFunnel(),
    statsTrend(),
    statsSalary(),
    statsAbility(),
  ])

  if (overview.status === 'fulfilled') {
    const d = overview.value?.data || {}
    const mapping = ['totalApplied', 'interviews', 'favorites', 'pendingCount']
    mapping.forEach((key, i) => { statCards.value[i].value = num(d[key]) })
  }
  if (funnel.status === 'fulfilled') funnelData.value = funnel.value?.data || {}
  if (trend.status === 'fulfilled') trendData.value = trend.value?.data || []
  if (salary.status === 'fulfilled') salaryData.value = salary.value?.data || []
  if (ability.status === 'fulfilled') abilityData.value = ability.value?.data || {}

  ;[overview, funnel, trend, salary, ability].forEach((r) => {
    if (r.status === 'rejected') console.error('数据加载失败', r.reason)
  })

  renderAllCharts()
}

onMounted(() => {
  nextTick(() => {
    initCharts()
    renderAllCharts()
  })
  loadData()
  window.addEventListener('resize', handleResize)

  // 暗色主题切换时重绘图表
  if (typeof MutationObserver !== 'undefined') {
    themeObserver = new MutationObserver(() => renderAllCharts())
    themeObserver.observe(document.documentElement, {
      attributes: true,
      attributeFilter: ['class'],
    })
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  themeObserver?.disconnect()
  funnelChart?.dispose()
  trendChart?.dispose()
  salaryChart?.dispose()
  radarChart?.dispose()
  funnelChart = trendChart = salaryChart = radarChart = null
})
</script>

<style scoped>
.stat-card {
  transition: transform .3s, box-shadow .3s;
}
.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px -12px var(--shadow-strong);
}
.metric-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.chart-box {
  width: 100%;
}
.cube-entry-btn {
  display: inline-flex; align-items: center; gap: 10px;
  padding: 12px 18px; border-radius: 14px; text-decoration: none;
  font-size: 14px; font-weight: 700; white-space: nowrap;
  color: #fff; background: linear-gradient(135deg, #5B4BE0, #7C6BFF);
  box-shadow: 0 12px 26px -10px rgba(91,75,224,.7);
  transition: transform .25s, box-shadow .25s;
}
.cube-entry-btn:hover { transform: translateY(-2px); box-shadow: 0 16px 32px -10px rgba(91,75,224,.85); }
.cube-entry-btn svg { width: 20px; height: 20px; }
.cube-entry-arrow { font-size: 18px; transition: transform .25s; }
.cube-entry-btn:hover .cube-entry-arrow { transform: translateX(3px); }
</style>
