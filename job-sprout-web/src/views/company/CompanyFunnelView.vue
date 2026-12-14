<template>
  <div class="company-funnel-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="发布职位"
      action-to="/company/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '工作台', to: '/company/dashboard' },
        { label: '招聘漏斗', to: '/company/funnel' },
        { label: '简历管理', to: '/company/resumes' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 企业中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">招聘转化漏斗</h1>
        <p class="text-lg" style="color:var(--text-soft)">从发布职位到发放 Offer，看清每一步的转化效率</p>
      </section>

      <!-- 统计卡片 -->
      <section class="reveal mb-6">
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
          <div v-for="card in statCards" :key="card.label" class="stat-card glass-card p-5">
            <div class="flex items-center justify-between mb-3">
              <div class="metric-icon" :style="{ background: 'color-mix(in srgb,' + card.color + ' 14%,transparent)', color: card.color }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="card.icon"></svg>
              </div>
            </div>
            <div class="text-2xl md:text-3xl font-black">{{ card.value }}</div>
            <div class="text-sm mt-1" style="color:var(--text-mute)">{{ card.label }}</div>
          </div>
        </div>
      </section>

      <div class="grid lg:grid-cols-[420px_1fr] gap-4">
        <!-- 漏斗图 -->
        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-2">
            <h3 class="font-bold">招聘漏斗</h3>
            <span class="text-xs" style="color:var(--text-mute)">各阶段人数</span>
          </div>
          <div ref="funnelRef" class="chart-box h-[360px]"></div>
        </section>

        <!-- 转化率 -->
        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-5">
            <h3 class="font-bold">各阶段转化率</h3>
            <span class="text-xs" style="color:var(--text-mute)">相对上一阶段 / 整体</span>
          </div>

          <div class="flex flex-col gap-5">
            <div v-for="(stage, i) in conversionStages" :key="stage.key" class="stage-item">
              <div class="flex items-center justify-between mb-2">
                <div class="flex items-center gap-2 text-sm font-semibold">
                  <span class="stage-dot" :style="{ background: stage.color }"></span>
                  {{ stage.name }}
                  <span class="text-xs font-normal" style="color:var(--text-mute)">{{ stage.value.toLocaleString() }}</span>
                </div>
                <div class="flex items-center gap-2">
                  <span class="stage-rate">{{ i === 0 ? '—' : stage.stepRate + '%' }}</span>
                  <span class="text-xs" style="color:var(--text-mute)">/ {{ stage.overallRate }}%</span>
                </div>
              </div>
              <div class="stage-track">
                <div class="stage-fill" :style="{ width: stage.overallRate + '%', background: stage.color }"></div>
              </div>
            </div>
          </div>

          <div class="mt-6 pt-5" style="border-top:1px solid var(--line)">
            <div class="text-xs mb-1" style="color:var(--text-mute)">整体投递转化率</div>
            <div class="text-3xl font-black" style="color:var(--brand)">{{ overallRate }}%</div>
            <p class="text-xs mt-2" style="color:var(--text-soft)">从收到投递到发放 Offer 的整体转化</p>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { companyFunnel, companyStatsOverview } from '@/api/boost'

useScrollAnimations()

const statCards = ref([
  { label: '在招职位', value: '0', color: '#5B4BE0', icon: '<rect x="3" y="7" width="18" height="13" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>' },
  { label: '收到投递', value: '0', color: '#22c55e', icon: '<path d="M22 2 11 13"/><path d="M22 2 15 22l-4-9-9-4 20-7z"/>' },
  { label: '待处理简历', value: '0', color: '#f59e0b', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '面试场次', value: '0', color: '#06b6d4', icon: '<path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/>' },
  { label: '平均匹配度', value: '0%', color: '#ec4899', icon: '<circle cx="12" cy="12" r="10"/><path d="m8 12 2.5 2.5L16 9"/>' },
])

const STAGES = [
  { key: 'published', name: '发布职位', color: '#5B4BE0' },
  { key: 'applications', name: '收到投递', color: '#6D5CE8' },
  { key: 'screened', name: '简历初筛', color: '#7C6BFF' },
  { key: 'interviews', name: '进入面试', color: '#A78BFA' },
  { key: 'offers', name: '发放 Offer', color: '#22C55E' },
]

const funnelRef = ref(null)
let funnelChart = null
let themeObserver = null
const funnelData = ref(null)

const num = (v) => {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

const stageValues = computed(() => STAGES.map((s) => num(funnelData.value?.[s.key])))
const baseValue = computed(() => stageValues.value[0] || 0)

const rate = (a, b) => (b > 0 ? Math.round((a / b) * 100) : 0)

const conversionStages = computed(() =>
  STAGES.map((s, i) => ({
    ...s,
    value: stageValues.value[i],
    overallRate: rate(stageValues.value[i], baseValue.value),
    stepRate: i === 0 ? 0 : rate(stageValues.value[i], stageValues.value[i - 1]),
  })),
)

const overallRate = computed(() => rate(stageValues.value[4], stageValues.value[1]))

function getColors() {
  const isDark = document.documentElement.classList.contains('dark')
  return {
    text: isDark ? '#9DA2B8' : '#575C75',
    line: isDark ? 'rgba(124,107,255,.12)' : 'rgba(0,0,0,.06)',
  }
}

function renderFunnel() {
  if (!funnelChart) return
  const c = getColors()
  const values = stageValues.value
  const hasData = values.some((v) => v > 0)
  funnelChart.setOption({
    tooltip: { trigger: 'item', formatter: (p) => `${p.name}：${p.value}` },
    graphic: hasData ? [] : [{
      type: 'text',
      left: 'center',
      top: 'middle',
      silent: true,
      style: { text: '暂无数据', fill: c.text, fontSize: 14, fontWeight: 500 },
    }],
    series: [{
      type: 'funnel',
      left: '8%',
      top: 16,
      bottom: 16,
      width: '84%',
      minSize: '26%',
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
      data: STAGES.map((s, i) => ({
        name: s.name,
        value: values[i],
        itemStyle: { color: s.color },
      })),
    }],
  }, true)
}

function handleResize() {
  funnelChart?.resize()
}

async function loadData() {
  const [funnel, overview] = await Promise.allSettled([
    companyFunnel(),
    companyStatsOverview(),
  ])

  if (funnel.status === 'fulfilled') funnelData.value = funnel.value?.data || {}
  if (overview.status === 'fulfilled') {
    const d = overview.value?.data || {}
    statCards.value[0].value = num(d.activeJobs).toLocaleString()
    statCards.value[1].value = num(d.totalApplications).toLocaleString()
    statCards.value[2].value = num(d.pendingResumes).toLocaleString()
    statCards.value[3].value = num(d.interviewCount).toLocaleString()
    statCards.value[4].value = `${Number(d.avgMatchScore || 0).toFixed(1)}%`
  }
  ;[funnel, overview].forEach((r) => {
    if (r.status === 'rejected') console.error('企业招聘数据加载失败', r.reason)
  })

  renderFunnel()
}

onMounted(() => {
  nextTick(() => {
    if (funnelRef.value) funnelChart = echarts.init(funnelRef.value)
    renderFunnel()
  })
  loadData()
  window.addEventListener('resize', handleResize)

  if (typeof MutationObserver !== 'undefined') {
    themeObserver = new MutationObserver(() => renderFunnel())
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
  funnelChart = null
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
.stage-item {
  padding: 2px 0;
}
.stage-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}
.stage-track {
  height: 10px;
  border-radius: 999px;
  overflow: hidden;
  background: var(--bg-deep);
}
.stage-fill {
  height: 100%;
  border-radius: 999px;
  transition: width .8s cubic-bezier(.16, 1, .3, 1);
}
.stage-rate {
  font-size: 13px;
  font-weight: 800;
  color: var(--brand);
}
</style>
