<template>
  <div class="dashboard-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- 导航栏 -->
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
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">数据看板</h1>
        <p class="text-lg" style="color:var(--text-soft)">平台运营数据总览</p>
      </section>

      <!-- ============ 快速导航 9 宫格 ============ -->
      <section class="reveal mb-8">
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-3 gap-4">
          <router-link v-for="nav in adminNavGrid" :key="nav.path" :to="nav.path" class="nav-grid-item glass-card p-5 flex items-center gap-4">
            <div class="nav-grid-icon" :style="{ background: 'color-mix(in srgb,' + nav.color + ' 14%,transparent)', color: nav.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="nav.icon"></svg>
            </div>
            <div class="min-w-0">
              <div class="font-bold text-sm">{{ nav.label }}</div>
              <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ nav.desc }}</div>
            </div>
          </router-link>
        </div>
      </section>

    <!-- 核心指标卡片 -->
    <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
      <div v-for="card in statCards" :key="card.label" class="stat-card glass-card p-5">
        <div class="flex items-center justify-between mb-3">
          <div class="w-10 h-10 rounded-xl flex items-center justify-center" :style="{ background: 'color-mix(in srgb,' + card.color + ' 14%,transparent)', color: card.color }">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="card.icon"></svg>
          </div>
          <span class="trend" :class="card.trend >= 0 ? 'up' : 'down'">
            <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
              <path v-if="card.trend >= 0" d="m6 17 11-11M11 6h6v6" />
              <path v-else d="m6 7 11 11M17 12V6h-6" />
            </svg>
            {{ Math.abs(card.trend) }}%
          </span>
        </div>
        <div class="text-3xl font-black">{{ card.value }}</div>
        <div class="text-sm mt-1" style="color:var(--text-mute)">{{ card.label }}</div>
      </div>
    </div>

    <!-- 图表行 -->
    <div class="grid lg:grid-cols-3 gap-4 mb-6">
      <!-- 用户增长曲线 -->
      <div class="glass-card p-5 lg:col-span-2">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-bold">用户增长趋势</h3>
          <div class="flex gap-1">
            <button v-for="t in timeRanges" :key="t.value" class="range-btn" :class="{ active: timeRange === t.value }" @click="timeRange = t.value">{{ t.label }}</button>
          </div>
        </div>
        <EChart :option="userChartOption" height="200px" />
      </div>

      <!-- 用户角色分布 -->
      <div class="glass-card p-5">
        <h3 class="font-bold mb-4">用户角色分布</h3>
        <div class="flex flex-col gap-4">
          <div v-for="r in roleDistribution" :key="r.label" class="role-bar-item">
            <div class="flex items-center justify-between mb-1.5">
              <span class="text-sm font-medium">{{ r.label }}</span>
              <span class="text-sm font-bold">{{ r.value }}</span>
            </div>
            <div class="role-bar-track">
              <div class="role-bar-fill" :style="{ width: r.percent + '%', background: r.color }"></div>
            </div>
          </div>
        </div>
        <div class="mt-4 pt-4 border-t" style="border-color:var(--line)">
          <div class="text-xs" style="color:var(--text-mute)">总用户数</div>
          <div class="text-2xl font-black mt-1">{{ totalUsers.toLocaleString() }}</div>
        </div>
      </div>
    </div>

    <!-- 第二行 -->
    <div class="grid lg:grid-cols-2 gap-4 mb-6">
      <!-- 热门职位 Top 5 -->
      <div class="glass-card p-5">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-bold">热门职位 Top 5</h3>
          <router-link to="/admin/jobs" class="text-xs font-semibold" style="color:var(--brand)">查看全部 →</router-link>
        </div>
        <div class="flex flex-col gap-3">
          <div v-for="(job, i) in hotJobs" :key="i" class="rank-item">
            <div class="rank-num" :class="'rank-' + (i + 1)">{{ i + 1 }}</div>
            <div class="flex-1 min-w-0">
              <div class="font-semibold text-sm truncate">{{ job.title }}</div>
              <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ job.company }} · {{ job.city }}</div>
            </div>
            <div class="text-right">
              <div class="font-bold text-sm">{{ job.applications }}</div>
              <div class="text-[11px]" style="color:var(--text-mute)">投递</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 最新动态 -->
      <div class="glass-card p-5">
        <h3 class="font-bold mb-4">最新动态</h3>
        <div class="flex flex-col gap-3">
          <div v-for="(item, i) in recentActivities" :key="i" class="activity-item">
            <div class="activity-dot" :style="{ background: item.color }"></div>
            <div class="flex-1 min-w-0">
              <div class="text-sm">{{ item.text }}</div>
              <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ item.time }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 投递漏斗 -->
    <div class="glass-card p-5 mb-6">
      <h3 class="font-bold mb-4">投递转化漏斗</h3>
      <div class="flex flex-col gap-3">
        <div v-for="(f, i) in funnelData" :key="i" class="funnel-row">
          <div class="funnel-label">
            <span class="w-2 h-2 rounded-full" :style="{ background: f.color }"></span>
            {{ f.label }}
          </div>
          <div class="funnel-bar-wrap">
            <div class="funnel-bar" :style="{ width: f.percent + '%', background: f.color }"></div>
          </div>
          <div class="funnel-value">{{ f.value.toLocaleString() }}</div>
          <div class="funnel-rate">{{ i === 0 ? '100%' : Math.round(f.value / funnelData[0].value * 100) + '%' }}</div>
        </div>
      </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import EChart from '@/components/EChart.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getDashboardData, getDashboardTrend } from '@/api/admin'

useScrollAnimations()

const loading = ref(false)

// ============ 快速导航 ============
const adminNavGrid = [
  { path: '/admin/dashboard', label: '数据看板', desc: '运营数据总览', color: '#5B4BE0', icon: '<rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/>' },
  { path: '/admin/users', label: '用户管理', desc: '学生·企业·管理员', color: '#7C6BFF', icon: '<path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>' },
  { path: '/admin/companies', label: '企业管理', desc: '入驻审核·状态', color: '#06b6d4', icon: '<path d="M3 21h18M5 21V7l8-4v18M19 21V11l-6-4"/>' },
  { path: '/admin/jobs', label: '职位审核', desc: '发布·通过·驳回', color: '#f59e0b', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { path: '/admin/applications', label: '投递管理', desc: '投递记录·漏斗', color: '#ec4899', icon: '<path d="M4 4h16v16H4z"/><path d="M4 9h16M9 4v16"/>' },
  { path: '/admin/interviews', label: '面经审核', desc: '经验分享·内容', color: '#8b5cf6', icon: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>' },
  { path: '/admin/chat', label: '聊天监控', desc: '会话·举报·敏感词', color: '#14b8a6', icon: '<path d="M3 12c0-3.9 4-7 9-7s9 3.1 9 7-4 7-9 7c-1.4 0-2.7-.2-3.9-.7L3 21l1.3-3.6C3.5 16.2 3 14.2 3 12z"/>' },
  { path: '/admin/notifications', label: '消息通知', desc: '公告·推送·模板', color: '#f97316', icon: '<path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9"/><path d="M10.3 21a1.94 1.94 0 0 0 3.4 0"/>' },
  { path: '/admin/settings', label: '系统配置', desc: '参数·权限·日志', color: '#64748b', icon: '<path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"/><circle cx="12" cy="12" r="3"/>' },
]

const timeRange = ref('7d')
const timeRanges = [
  { label: '7天', value: '7d' },
  { label: '30天', value: '30d' },
  { label: '90天', value: '90d' },
]

// 指标卡：从后端 getDashboardData 拉取
const statCards = ref([
  { label: '总用户数', value: 0, trend: 0, color: '#5B4BE0', icon: '<path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>' },
  { label: '今日活跃', value: 0, trend: 0, color: '#22c55e', icon: '<path d="M22 12h-4l-3 9L9 3l-3 9H2"/>' },
  { label: '职位总数', value: 0, trend: 0, color: '#f59e0b', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '投递总数', value: 0, trend: 0, color: '#06b6d4', icon: '<path d="M4 4h16v16H4z"/><path d="M4 9h16M9 4v16"/>' },
])

const userChartData = ref([])
const chartLabels = ref([])

const userChartOption = computed(() => {
  const isDark = document.documentElement.classList.contains('dark')
  const textColor = isDark ? '#9DA2B8' : '#575C75'
  const lineColor = isDark ? 'rgba(124,107,255,.12)' : 'rgba(0,0,0,.06)'
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 12, top: 16, bottom: 28 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: chartLabels.value,
      axisLine: { lineStyle: { color: lineColor } },
      axisLabel: { color: textColor, fontSize: 11 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: lineColor } },
      axisLabel: { color: textColor, fontSize: 11 },
    },
    series: [{
      name: '新增用户',
      type: 'line',
      smooth: true,
      data: userChartData.value,
      lineStyle: { width: 3, color: '#5B4BE0' },
      itemStyle: { color: '#5B4BE0' },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(91,75,224,.28)' },
            { offset: 1, color: 'rgba(91,75,224,0)' },
          ],
        },
      },
    }],
  }
})

const totalUsers = ref(0)
const roleDistribution = ref([])

const hotJobs = ref([])

const recentActivities = ref([])

const funnelData = ref([])

const fmtNum = (v) => {
  if (v === null || v === undefined || v === '') return 0
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

async function loadDashboard() {
  loading.value = true
  try {
    const res = await getDashboardData()
    const d = res.data || {}
    statCards.value[0].value = fmtNum(d.totalUsers ?? d.userTotal ?? d.users)
    statCards.value[0].trend = Number(d.userTrend ?? d.usersTrend ?? 0)
    statCards.value[1].value = fmtNum(d.todayActive ?? d.activeToday ?? d.activeUsers)
    statCards.value[1].trend = Number(d.activeTrend ?? d.todayActiveTrend ?? 0)
    statCards.value[2].value = fmtNum(d.totalJobs ?? d.jobTotal ?? d.jobs)
    statCards.value[2].trend = Number(d.jobTrend ?? d.jobsTrend ?? 0)
    statCards.value[3].value = fmtNum(d.totalApplications ?? d.applicationTotal ?? d.applications)
    statCards.value[3].trend = Number(d.applicationTrend ?? d.appTrend ?? 0)
    totalUsers.value = fmtNum(d.totalUsers ?? d.userTotal ?? d.users)
    roleDistribution.value = Array.isArray(d.roleDistribution) ? d.roleDistribution : []
    hotJobs.value = Array.isArray(d.hotJobs) ? d.hotJobs : []
    recentActivities.value = Array.isArray(d.recentActivities) ? d.recentActivities : []
    funnelData.value = Array.isArray(d.funnelData) ? d.funnelData : []
  } catch (e) {
    ElMessage.error('数据看板加载失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function loadTrend() {
  try {
    const res = await getDashboardTrend(timeRange.value)
    const d = res.data || {}
    chartLabels.value = Array.isArray(d.labels) ? d.labels : []
    userChartData.value = Array.isArray(d.data) ? d.data : (Array.isArray(d.series) ? d.series : [])
  } catch (e) {
    console.error('趋势数据加载失败', e)
  }
}

watch(timeRange, () => loadTrend())

onMounted(() => {
  loadDashboard()
  loadTrend()
})
</script>

<style scoped>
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

.stat-card {
  transition: transform .3s;
}
.stat-card:hover { transform: translateY(-3px); }

/* 快速导航网格 */
.nav-grid-item {
  text-decoration: none;
  color: inherit;
  transition: transform .3s, box-shadow .3s, border-color .3s;
}
.nav-grid-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px -12px var(--shadow-strong);
}
.nav-grid-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 时间范围按钮 */
.range-btn {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.range-btn:hover { color: var(--brand); }
.range-btn.active {
  background: var(--brand);
  color: #fff;
}

/* 图表区 */
.chart-area { width: 100%; }

/* 角色分布条 */
.role-bar-item { }
.role-bar-track {
  height: 8px;
  border-radius: 4px;
  background: var(--bg-deep);
  overflow: hidden;
}
.role-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width .8s cubic-bezier(.16,1,.3,1);
}

/* 排名项 */
.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 10px;
  background: var(--bg-deep);
}
.rank-num {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 800;
  color: var(--text-mute);
  background: var(--card-soft);
  flex-shrink: 0;
}
.rank-1 { background: #f59e0b; color: #fff; }
.rank-2 { background: #94a3b8; color: #fff; }
.rank-3 { background: #cd7f32; color: #fff; }

/* 活动项 */
.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 8px 0;
}
.activity-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}

/* 漏斗 */
.funnel-row {
  display: grid;
  grid-template-columns: 100px 1fr 80px 50px;
  align-items: center;
  gap: 12px;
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
.funnel-rate {
  font-size: 12px;
  color: var(--text-mute);
  text-align: right;
}
</style>
