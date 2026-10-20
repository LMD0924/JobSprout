<template>
  <div class="application-manage-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="返回前台" action-to="/home"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据看板', to: '/admin/dashboard' },
        { label: '用户管理', to: '/admin/users' },
        { label: '职位审核', to: '/admin/jobs' },
        { label: '投递管理', to: '/admin/applications' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">投递管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">全平台投递记录与转化漏斗分析</p>
      </section>
      <!-- 内容 -->

      <!-- 统计卡 -->
      <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-5">
        <div v-for="s in stats" :key="s.label" class="stat-mini glass-card p-4">
          <div class="text-xs font-medium" style="color:var(--text-mute)">{{ s.label }}</div>
          <div class="text-2xl font-black mt-1" :style="{ color: s.color }">{{ s.value }}</div>
        </div>
      </div>

      <!-- 筛选 -->
      <div class="filter-bar glass-card p-4 mb-4">
        <div class="flex flex-wrap items-center gap-3">
          <div class="search-input">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input v-model="searchQuery" placeholder="搜索求职者 / 职位 / 公司" class="flex-1 bg-transparent outline-none text-sm" />
          </div>
          <div class="filter-tabs">
            <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value">
              {{ t.label }}
              <span class="tab-count" v-if="t.count">{{ t.count }}</span>
            </button>
          </div>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            class="select-input date-picker"
            :clearable="true"
            style="width: 260px"
          />
        </div>
      </div>

      <!-- 表格 -->
      <div class="table-wrap glass-card overflow-hidden">
        <table class="admin-table">
          <thead>
            <tr>
              <th>求职者</th>
              <th>职位</th>
              <th>公司</th>
              <th>投递时间</th>
              <th>当前阶段</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="app in pagedApplications" :key="app.id">
              <td>
                <div class="flex items-center gap-2">
                  <div class="applicant-avatar" :style="{ background: app.avatarBg }">{{ app.applicant.charAt(0) }}</div>
                  <div>
                    <div class="font-semibold text-sm">{{ app.applicant }}</div>
                    <div class="text-xs mt-0.5" style="color:var(--text-mute)">投递编号 #{{ app.id }}</div>
                  </div>
                </div>
              </td>
              <td>
                <div class="font-semibold text-sm">{{ app.position }}</div>
              </td>
              <td>
                <div class="flex items-center gap-2">
                  <div class="company-logo" :style="{ background: app.logoBg }">{{ app.company.charAt(0) }}</div>
                  <span class="text-sm font-medium">{{ app.company }}</span>
                </div>
              </td>
              <td class="text-sm">{{ formatDate(app.submitTime) }}</td>
              <td>
                <span class="stage-tag">{{ stageLabel(app.currentStage) }}</span>
              </td>
              <td>
                <span class="status-tag" :class="app.status">
                  {{ statusLabel(app.status) }}
                </span>
              </td>
              <td>
                <div class="row-actions">
                  <button class="row-btn" title="查看进度" @click="viewApplication(app)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-if="filteredApplications.length === 0" class="empty-state">
          <div class="text-4xl mb-2">📦</div>
          <p style="color:var(--text-mute)">没有匹配的投递记录</p>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-bar mt-4 flex items-center justify-between">
        <span class="text-sm" style="color:var(--text-mute)">共 {{ filteredApplications.length }} 条</span>
        <div class="flex items-center gap-2">
          <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
          <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: p === currentPage }" @click="currentPage = p">{{ p }}</button>
          <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
        </div>
      </div>

      <!-- 投递详情弹窗：进度时间线 -->
      <transition name="modal">
        <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
          <div class="modal-card glass" style="max-width:640px">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">投递进度</h3>
              <button class="modal-close" @click="showDetailModal = false">&times;</button>
            </div>
            <div v-if="viewingApp" class="flex flex-col gap-5">
              <!-- 概要 -->
              <div class="p-4 rounded-xl" style="background:var(--bg-deep)">
                <div class="flex items-center gap-3 mb-3">
                  <div class="applicant-avatar lg" :style="{ background: viewingApp.avatarBg }">{{ viewingApp.applicant.charAt(0) }}</div>
                  <div>
                    <div class="font-bold text-base">{{ viewingApp.applicant }}</div>
                    <div class="text-xs" style="color:var(--text-mute)">投递编号 #{{ viewingApp.id }}</div>
                  </div>
                  <div class="ml-auto">
                    <span class="status-tag" :class="viewingApp.status">{{ statusLabel(viewingApp.status) }}</span>
                  </div>
                </div>
                <div class="flex items-center gap-3">
                  <div class="company-logo" :style="{ background: viewingApp.logoBg }">{{ viewingApp.company.charAt(0) }}</div>
                  <div>
                    <div class="font-semibold text-sm">{{ viewingApp.position }}</div>
                    <div class="text-xs" style="color:var(--text-mute)">{{ viewingApp.company }}</div>
                  </div>
                </div>
              </div>

              <!-- 时间线 -->
              <div>
                <div class="text-sm font-bold mb-4">进度时间线</div>
                <div class="timeline">
                  <div
                    v-for="(stage, idx) in timelineStages"
                    :key="stage.key"
                    class="timeline-item"
                    :class="getTimelineState(viewingApp, stage.key)"
                  >
                    <div class="timeline-dot">
                      <svg v-if="getTimelineState(viewingApp, stage.key) === 'done'" class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="3" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12"/></svg>
                      <span v-else-if="getTimelineState(viewingApp, stage.key) === 'current'" class="dot-pulse"></span>
                    </div>
                    <div class="timeline-content">
                      <div class="flex items-center justify-between">
                        <span class="font-semibold text-sm">{{ stage.label }}</span>
                        <span class="timeline-time">{{ getStageTime(viewingApp, stage.key) }}</span>
                      </div>
                      <div class="text-xs mt-1" style="color:var(--text-mute)">{{ getStageDesc(viewingApp, stage.key) }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 备注 -->
              <div v-if="viewingApp.note" class="p-4 rounded-xl" style="background:var(--bg-deep)">
                <div class="text-xs font-bold mb-1" style="color:var(--text-mute)">HR 备注</div>
                <div class="text-sm" style="color:var(--text-soft)">{{ viewingApp.note }}</div>
              </div>
            </div>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getAdminApplications } from '@/api/admin'

useScrollAnimations()

const searchQuery = ref('')
const filterStatus = ref('')
const dateRange = ref(null)
const currentPage = ref(1)
const pageSize = ref(8)

const showDetailModal = ref(false)
const viewingApp = ref(null)

// 流程阶段定义：投递 → 已查看 → 初筛 → 面试 → Offer
const timelineStages = [
  { key: 'submitted', label: '投递申请', desc: '求职者提交投递申请' },
  { key: 'viewed', label: '已查看', desc: 'HR 已查看简历' },
  { key: 'screening', label: '初筛通过', desc: '通过简历初筛，邀约面试' },
  { key: 'interview', label: '面试中', desc: '正在安排或进行面试' },
  { key: 'offer', label: '发放 Offer', desc: '通过面试，发放录用通知' },
]

// 投递记录：从后端真实接口拉取
const applications = ref([])
const loading = ref(false)

function hashColor(str) {
  let h = 0
  const s = String(str || '')
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 360
  return `hsl(${h}, 62%, 50%)`
}

// job_apply.status：0=待处理 1=已查看 2=面试邀约 3=已拒绝 4=已录用
const STATUS_STR = { 0: 'submitted', 1: 'viewed', 2: 'interviewing', 3: 'rejected', 4: 'offered' }
const STAGE_BY_STATUS = { 0: 'submitted', 1: 'viewed', 2: 'interview', 3: 'screening', 4: 'offer' }

function normalizeApp(a) {
  const status = STATUS_STR[a.status] || 'submitted'
  return {
    id: a.id,
    applicant: a.studentName || '未知用户',
    phone: '',
    position: a.jobTitle || '未知职位',
    company: a.companyName || '未知公司',
    salary: '',
    status,
    currentStage: STAGE_BY_STATUS[a.status] ?? 'submitted',
    submitTime: a.applyTime,
    avatarBg: hashColor(a.studentName || a.id),
    logoBg: hashColor(a.companyName || a.id),
    progress: { submitted: a.applyTime, viewed: null, screening: null, interview: null, offer: null },
    note: '',
  }
}

async function loadApplications() {
  loading.value = true
  try {
    const res = await getAdminApplications({ page: 1, size: 1000 })
    const d = res.data
    const list = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    applications.value = list.map(normalizeApp)
  } catch (e) {
    console.error('投递记录加载失败', e)
    ElNotification.error({ title: '加载失败', message: '投递记录加载失败' })
  } finally {
    loading.value = false
  }
}

onMounted(loadApplications)

// 统计
const stats = computed(() => {
  const total = applications.value.length
  const today = new Date().toDateString()
  const todayCount = applications.value.filter(a =>
    new Date(a.submitTime).toDateString() === today
  ).length
  const passed = applications.value.filter(a =>
    ['interviewing', 'offered'].includes(a.status)
  ).length
  const passRate = total ? Math.round((passed / total) * 100) : 0
  const avgDays = total
    ? Math.round(
        applications.value.reduce((sum, a) => {
          const diff = (new Date() - new Date(a.submitTime)) / (1000 * 60 * 60 * 24)
          return sum + diff
        }, 0) / total
      )
    : 0
  return [
    { label: '总投递', value: total, color: 'var(--brand)' },
    { label: '今日投递', value: todayCount, color: '#22c55e' },
    { label: '面试通过率', value: passRate + '%', color: '#f59e0b' },
    { label: '平均投递时长', value: avgDays + '天', color: '#8b5cf6' },
  ]
})

// 状态 Tabs
const statusTabs = computed(() => [
  { label: '全部', value: '', count: applications.value.length },
  { label: '已投递', value: 'submitted', count: applications.value.filter(a => a.status === 'submitted').length },
  { label: '已查看', value: 'viewed', count: applications.value.filter(a => a.status === 'viewed').length },
  { label: '初筛通过', value: 'screening', count: applications.value.filter(a => a.status === 'screening').length },
  { label: '面试中', value: 'interviewing', count: applications.value.filter(a => a.status === 'interviewing').length },
  { label: '已Offer', value: 'offered', count: applications.value.filter(a => a.status === 'offered').length },
  { label: '已拒绝', value: 'rejected', count: applications.value.filter(a => a.status === 'rejected').length },
])

// 筛选
const filteredApplications = computed(() => {
  let result = [...applications.value]
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(a =>
      a.applicant.toLowerCase().includes(q) ||
      a.position.toLowerCase().includes(q) ||
      a.company.toLowerCase().includes(q)
    )
  }
  if (filterStatus.value) result = result.filter(a => a.status === filterStatus.value)
  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    result = result.filter(a => {
      const d = a.submitTime.slice(0, 10)
      return d >= start && d <= end
    })
  }
  return result.sort((a, b) => new Date(b.submitTime) - new Date(a.submitTime))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredApplications.value.length / pageSize.value)))
const pagedApplications = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredApplications.value.slice(start, start + pageSize.value)
})

function statusLabel(s) {
  return {
    submitted: '已投递',
    viewed: '已查看',
    screening: '初筛通过',
    interviewing: '面试中',
    offered: '已Offer',
    rejected: '已拒绝',
  }[s] || s
}

function stageLabel(stage) {
  return {
    submitted: '投递申请',
    viewed: '已查看',
    screening: '初筛通过',
    interview: '面试中',
    offer: '已发Offer',
  }[stage] || stage
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('zh-CN')
}

function viewApplication(app) {
  viewingApp.value = app
  showDetailModal.value = true
  ElNotification.info({ title: '查看进度', message: `「${app.applicant}」投递详情已打开` })
}

// 时间线状态：done 已完成 / current 当前 / pending 待处理
function getTimelineState(app, stageKey) {
  const time = app.progress[stageKey]
  if (time) {
    // 是当前阶段？
    if (app.currentStage === stageKey) return 'current'
    return 'done'
  }
  // 已拒绝且此阶段尚未发生
  return 'pending'
}

function getStageTime(app, stageKey) {
  const time = app.progress[stageKey]
  if (time) return time
  if (app.status === 'rejected' && stageKey === app.currentStage) {
    return '未通过'
  }
  return '待处理'
}

function getStageDesc(app, stageKey) {
  const stage = timelineStages.find(s => s.key === stageKey)
  if (!stage) return ''
  const state = getTimelineState(app, stageKey)
  if (state === 'pending') {
    if (app.status === 'rejected') return '流程已终止'
    return '等待进入此阶段'
  }
  return stage.desc
}
</script>

<style scoped>
/* 统计小卡 */
.stat-mini { transition: transform .3s; }
.stat-mini:hover { transform: translateY(-2px); }

/* 搜索框 */
.search-input {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  min-width: 240px;
  flex: 1;
  max-width: 400px;
}

/* 筛选 tabs */
.filter-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  background: var(--bg-deep);
  border-radius: 10px;
  padding: 4px;
}
.filter-tab {
  padding: 6px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  display: flex;
  align-items: center;
  gap: 6px;
}
.filter-tab:hover { color: var(--brand); }
.filter-tab.active {
  background: var(--card-solid);
  color: var(--brand);
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.tab-count {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 999px;
  background: var(--card-soft);
}
.filter-tab.active .tab-count {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
}

.select-input {
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  font-size: 13px;
  border: none;
  outline: none;
  cursor: pointer;
  color: var(--text);
}

/* 表格 */
.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.admin-table thead { background: var(--bg-deep); }
.admin-table th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  font-size: 12px;
  color: var(--text-mute);
  text-transform: uppercase;
  letter-spacing: .03em;
}
.admin-table td {
  padding: 12px 16px;
  border-top: 1px solid var(--line);
}
.admin-table tbody tr { transition: background .15s; }
.admin-table tbody tr:hover { background: color-mix(in srgb, var(--brand) 4%, transparent); }

/* 求职者头像 */
.applicant-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  color: #fff;
  font-weight: 800;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.applicant-avatar.lg {
  width: 44px;
  height: 44px;
  font-size: 17px;
}

/* 公司 logo */
.company-logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 阶段标签 */
.stage-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
}

/* 状态标签 */
.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.status-tag::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
}
.status-tag.submitted { background: color-mix(in srgb, #60a5fa 14%, transparent); color: #60a5fa; }
.status-tag.submitted::before { background: #60a5fa; }
.status-tag.viewed { background: color-mix(in srgb, #8b5cf6 14%, transparent); color: #8b5cf6; }
.status-tag.viewed::before { background: #8b5cf6; }
.status-tag.screening { background: color-mix(in srgb, #06b6d4 14%, transparent); color: #06b6d4; }
.status-tag.screening::before { background: #06b6d4; }
.status-tag.interviewing { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.status-tag.interviewing::before { background: #f59e0b; }
.status-tag.offered { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.status-tag.offered::before { background: #22c55e; }
.status-tag.rejected { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.status-tag.rejected::before { background: #ef4444; }

/* 行操作 */
.row-actions { display: flex; gap: 4px; }
.row-btn {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.row-btn:hover { background: var(--bg-deep); color: var(--brand); }

/* 空状态 */
.empty-state { padding: 48px 0; text-align: center; }

/* 分页 */
.page-btn {
  min-width: 36px;
  height: 36px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.page-btn:hover:not(:disabled) { color: var(--brand); }
.page-btn.active { background: var(--brand); color: #fff; }
.page-btn:disabled { opacity: .4; cursor: not-allowed; }

/* 时间线 */
.timeline {
  position: relative;
  padding-left: 4px;
}
.timeline-item {
  position: relative;
  display: flex;
  gap: 16px;
  padding-bottom: 24px;
}
.timeline-item:last-child { padding-bottom: 0; }
.timeline-item::before {
  content: '';
  position: absolute;
  left: 11px;
  top: 22px;
  bottom: -4px;
  width: 2px;
  background: var(--line);
}
.timeline-item:last-child::before { display: none; }
.timeline-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: var(--bg-deep);
  color: var(--text-mute);
  border: 2px solid var(--line);
  z-index: 1;
}
.timeline-item.done .timeline-dot {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  border-color: var(--brand);
  color: var(--brand);
}
.timeline-item.current .timeline-dot {
  background: var(--brand);
  border-color: var(--brand);
  color: #fff;
}
.dot-pulse {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #fff;
  animation: pulse 1.4s ease-in-out infinite;
}
@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.4); opacity: .6; }
}
.timeline-content {
  flex: 1;
  min-width: 0;
}
.timeline-time {
  font-size: 12px;
  color: var(--text-mute);
}
.timeline-item.pending .timeline-content {
  opacity: .5;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  backdrop-filter: blur(4px);
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-card {
  width: 100%;
  max-width: 600px;
  border-radius: 20px;
  padding: 28px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: 0 24px 60px -12px rgba(0,0,0,.2);
  max-height: 85vh;
  overflow-y: auto;
}
.modal-close { font-size: 24px; color: var(--text-mute); cursor: pointer; }

/* 动画 */
.modal-enter-active,
.modal-leave-active { transition: opacity .25s; }
.modal-enter-from,
.modal-leave-to { opacity: 0; }
.modal-enter-active .modal-card,
.modal-leave-active .modal-card { transition: transform .25s; }
.modal-enter-from .modal-card,
.modal-leave-to .modal-card { transform: scale(.95); }
</style>
