<template>
  <div class="job-manage-page min-h-screen">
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
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">职位审核</h1>
        <p class="text-lg" style="color:var(--text-soft)">审核企业发布的职位，处理违规内容</p>
      </section>

      <div class="flex items-center justify-between mb-6">
      <div class="flex gap-3">
        <button class="btn-brand px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-2">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" x2="12" y1="15" y2="3"/></svg>
          导出报表
        </button>
      </div>
    </div>

    <!-- 统计 -->
    <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-5">
      <div v-for="s in jobStats" :key="s.label" class="stat-mini glass-card p-4">
        <div class="text-xs font-medium" style="color:var(--text-mute)">{{ s.label }}</div>
        <div class="text-2xl font-black mt-1" :style="{ color: s.color }">{{ s.value }}</div>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filter-bar glass-card p-4 mb-4">
      <div class="flex flex-wrap items-center gap-3">
        <div class="search-input">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
          <input v-model="searchQuery" placeholder="搜索职位 / 公司" class="flex-1 bg-transparent outline-none text-sm" />
        </div>
        <div class="filter-tabs">
          <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value">
            {{ t.label }}
            <span class="tab-count" v-if="t.count">{{ t.count }}</span>
          </button>
        </div>
        <select v-model="filterCity" class="select-input">
          <option value="">全部城市</option>
          <option v-for="c in cities" :key="c" :value="c">{{ c }}</option>
        </select>
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-wrap glass-card overflow-hidden">
      <table class="admin-table">
        <thead>
          <tr>
            <th>职位</th>
            <th>公司</th>
            <th>城市</th>
            <th>薪资</th>
            <th>发布时间</th>
            <th>投递数</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="job in pagedJobs" :key="job.id">
            <td>
              <div class="font-semibold text-sm">{{ job.title }}</div>
              <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ job.experience }} · {{ job.education }}</div>
            </td>
            <td>
              <div class="flex items-center gap-2">
                <div class="company-logo" :style="{ background: job.logoBg }">{{ job.company.charAt(0) }}</div>
                <span class="text-sm font-medium">{{ job.company }}</span>
              </div>
            </td>
            <td class="text-sm">{{ job.city }}</td>
            <td class="font-bold text-sm" style="color:var(--brand)">{{ job.salary }}</td>
            <td class="text-sm">{{ formatDate(job.createTime) }}</td>
            <td class="font-bold">{{ job.applications }}</td>
            <td>
              <span class="status-tag" :class="job.status">
                {{ statusLabel(job.status) }}
              </span>
            </td>
            <td>
              <div class="row-actions">
                <button class="row-btn" title="查看详情" @click="viewJob(job)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                </button>
                <button v-if="job.status === 'pending'" class="row-btn approve" title="通过" @click="approveJob(job)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                </button>
                <button v-if="job.status === 'pending'" class="row-btn reject" title="驳回" @click="rejectJob(job)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" x2="9" y1="9" y2="15"/><line x1="9" x2="15" y1="9" y2="15"/></svg>
                </button>
                <button v-if="job.status === 'approved'" class="row-btn danger" title="下线" @click="offlineJob(job)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/></svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-if="filteredJobs.length === 0" class="empty-state">
        <div class="text-4xl mb-2">📋</div>
        <p style="color:var(--text-mute)">没有匹配的职位</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar mt-4 flex items-center justify-between">
      <span class="text-sm" style="color:var(--text-mute)">共 {{ filteredJobs.length }} 条</span>
      <div class="flex items-center gap-2">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: p === currentPage }" @click="currentPage = p">{{ p }}</button>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>

    <!-- 职位详情弹窗 -->
    <transition name="modal">
      <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
        <div class="modal-card glass" style="max-width:640px">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">职位详情</h3>
            <button class="modal-close" @click="showDetailModal = false">&times;</button>
          </div>
          <div v-if="viewingJob" class="flex flex-col gap-4">
            <!-- 标题区 -->
            <div>
              <div class="text-xl font-black">{{ viewingJob.title }}</div>
              <div class="flex items-center gap-3 mt-2">
                <span class="font-bold text-lg" style="color:var(--brand)">{{ viewingJob.salary }}</span>
                <span class="text-sm" style="color:var(--text-mute)">{{ viewingJob.city }}</span>
                <span class="text-sm" style="color:var(--text-mute)">{{ viewingJob.experience }}</span>
                <span class="text-sm" style="color:var(--text-mute)">{{ viewingJob.education }}</span>
              </div>
            </div>
            <!-- 公司 -->
            <div class="flex items-center gap-3 p-4 rounded-xl" style="background:var(--bg-deep)">
              <div class="company-logo lg" :style="{ background: viewingJob.logoBg }">{{ viewingJob.company.charAt(0) }}</div>
              <div>
                <div class="font-bold">{{ viewingJob.company }}</div>
                <div class="text-xs" style="color:var(--text-mute)">{{ viewingJob.industry }} · {{ viewingJob.scale }}</div>
              </div>
            </div>
            <!-- 职位描述 -->
            <div v-if="viewingJob.description">
              <div class="text-sm font-bold mb-2">职位描述</div>
              <div class="text-sm leading-relaxed" style="color:var(--text-soft)">{{ viewingJob.description }}</div>
            </div>
            <!-- 任职要求 -->
            <div v-if="viewingJob.requirements && viewingJob.requirements.length">
              <div class="text-sm font-bold mb-2">任职要求</div>
              <ul class="flex flex-col gap-1.5">
                <li v-for="(req, i) in viewingJob.requirements" :key="i" class="text-sm flex items-start gap-2" style="color:var(--text-soft)">
                  <span class="mt-1.5 w-1 h-1 rounded-full flex-shrink-0" style="background:var(--brand)"></span>
                  {{ req }}
                </li>
              </ul>
            </div>
            <!-- 标签 -->
            <div v-if="viewingJob.tags && viewingJob.tags.length" class="flex flex-wrap gap-2">
              <span v-for="tag in viewingJob.tags" :key="tag" class="job-tag">{{ tag }}</span>
            </div>
            <!-- 操作 -->
            <div v-if="viewingJob.status === 'pending'" class="flex gap-3 pt-3 border-t" style="border-color:var(--line)">
              <button class="btn-brand flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="approveJob(viewingJob); showDetailModal = false">通过审核</button>
              <button class="btn-reject flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="rejectJob(viewingJob); showDetailModal = false">驳回</button>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- 驳回弹窗 -->
    <transition name="modal">
      <div v-if="showRejectModal" class="modal-overlay" @click.self="showRejectModal = false">
        <div class="modal-card glass" style="max-width:440px">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">驳回职位</h3>
            <button class="modal-close" @click="showRejectModal = false">&times;</button>
          </div>
          <p class="text-sm mb-4" style="color:var(--text-mute)">请选择或填写驳回原因，将通知企业修改</p>
          <div class="flex flex-col gap-2 mb-4">
            <button v-for="r in rejectReasons" :key="r" class="reject-option" :class="{ active: rejectReason === r }" @click="rejectReason = r">
              {{ r }}
            </button>
          </div>
          <textarea v-model="rejectDetail" class="form-input" rows="3" placeholder="补充说明（可选）" style="resize:none"></textarea>
          <div class="flex justify-end gap-3 mt-4">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showRejectModal = false">取消</button>
            <button class="btn-reject px-6 py-2.5 rounded-xl text-sm font-semibold" @click="confirmReject">确认驳回</button>
          </div>
        </div>
      </div>
    </transition>
    </div>
  </div>
</template>

<script setup>
import { confirmDialog } from '@/utils/dialog'
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getPendingJobs, auditJob, updateJobStatus } from '@/api/admin'

useScrollAnimations()

const searchQuery = ref('')
const filterStatus = ref('pending')
const filterCity = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const showDetailModal = ref(false)
const showRejectModal = ref(false)
const viewingJob = ref(null)
const rejectingJob = ref(null)
const rejectReason = ref('')
const rejectDetail = ref('')

// 城市选项由真实数据动态生成（见下方 computed）

const rejectReasons = [
  '职位描述不完整',
  '薪资信息不实',
  '包含违规内容',
  '公司信息未认证',
  '重复发布',
]

// 职位数据：从后端真实接口拉取
const jobs = ref([])
const loading = ref(false)

function hashColor(str) {
  let h = 0
  const s = String(str || '')
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 360
  return `hsl(${h}, 62%, 50%)`
}

// audit_status：0=待审核 1=通过 2=拒绝；status：1=招聘中 0=已下架
function jobStatus(a) {
  if (a.auditStatus === 0) return 'pending'
  if (a.auditStatus === 2) return 'rejected'
  return a.status === 0 ? 'offline' : 'approved'
}

function parseJsonList(s) {
  if (!s) return []
  try {
    const v = JSON.parse(s)
    return Array.isArray(v) ? v : []
  } catch {
    return s.split(/[,，]/).map(t => t.trim()).filter(Boolean)
  }
}

function normalizeJob(a) {
  return {
    id: a.id,
    title: a.title || '未知职位',
    company: a.companyName || '未知企业',
    city: a.city || '—',
    salary: a.salary || '面议',
    experience: a.experience || '经验不限',
    education: a.education || '学历不限',
    status: jobStatus(a),
    createTime: a.createTime,
    applications: a.applyCount || 0,
    logoBg: a.color || hashColor(a.companyName || a.id),
    industry: a.industry || '—',
    scale: a.scale || '—',
    description: a.description || '',
    requirements: parseJsonList(a.requirements),
    tags: a.tags ? a.tags.split(/[,，]/).map(t => t.trim()).filter(Boolean) : [],
  }
}

async function loadJobs() {
  loading.value = true
  try {
    const res = await getPendingJobs({ page: 1, size: 1000 })
    const d = res.data
    const list = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    jobs.value = list.map(normalizeJob)
  } catch (e) {
    console.error('职位列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '职位列表加载失败' })
  } finally {
    loading.value = false
  }
}

onMounted(loadJobs)

const cities = computed(() => {
  const set = new Set()
  jobs.value.forEach(j => { if (j.city && j.city !== '—') set.add(j.city) })
  return [...set]
})


const jobStats = computed(() => [
  { label: '待审核', value: jobs.value.filter(j => j.status === 'pending').length, color: '#f59e0b' },
  { label: '已通过', value: jobs.value.filter(j => j.status === 'approved').length, color: '#22c55e' },
  { label: '已驳回', value: jobs.value.filter(j => j.status === 'rejected').length, color: '#ef4444' },
  { label: '已下线', value: jobs.value.filter(j => j.status === 'offline').length, color: 'var(--text-mute)' },
])

const statusTabs = computed(() => [
  { label: '全部', value: '', count: jobs.value.length },
  { label: '待审核', value: 'pending', count: jobs.value.filter(j => j.status === 'pending').length },
  { label: '已通过', value: 'approved', count: jobs.value.filter(j => j.status === 'approved').length },
  { label: '已驳回', value: 'rejected', count: jobs.value.filter(j => j.status === 'rejected').length },
  { label: '已下线', value: 'offline', count: jobs.value.filter(j => j.status === 'offline').length },
])

const filteredJobs = computed(() => {
  let result = [...jobs.value]
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(j =>
      j.title.toLowerCase().includes(q) ||
      j.company.toLowerCase().includes(q)
    )
  }
  if (filterStatus.value) result = result.filter(j => j.status === filterStatus.value)
  if (filterCity.value) result = result.filter(j => j.city === filterCity.value)
  return result.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredJobs.value.length / pageSize.value)))
const pagedJobs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredJobs.value.slice(start, start + pageSize.value)
})

function statusLabel(s) {
  return { pending: '待审核', approved: '已通过', rejected: '已驳回', offline: '已下线' }[s] || s
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('zh-CN')
}

function viewJob(job) {
  viewingJob.value = job
  showDetailModal.value = true
}

async function approveJob(job) {
  try {
    await auditJob(job.id, 'approve')
    ElNotification.success({ title: '审核通过', message: `「${job.title}」已通过审核` })
    loadJobs()
  } catch (e) {
    console.error('职位审核失败', e)
    ElNotification.error({ title: '操作失败', message: '职位审核失败，请稍后重试' })
  }
}

function rejectJob(job) {
  rejectingJob.value = job
  rejectReason.value = ''
  rejectDetail.value = ''
  showRejectModal.value = true
}

async function confirmReject() {
  if (!rejectReason.value) {
    ElNotification.warning({ title: '请选择驳回原因' })
    return
  }
  try {
    const reason = rejectDetail.value ? `${rejectReason.value}：${rejectDetail.value}` : rejectReason.value
    await auditJob(rejectingJob.value.id, 'reject', reason)
    ElNotification.success({ title: '已驳回', message: `「${rejectingJob.value.title}」已驳回：${rejectReason.value}` })
    showRejectModal.value = false
    loadJobs()
  } catch (e) {
    console.error('职位审核失败', e)
    ElNotification.error({ title: '操作失败', message: '职位审核失败，请稍后重试' })
  }
}

async function offlineJob(job) {
  try {
    await confirmDialog(
      `确定要将「${job.title}」下线吗？下线后该职位将不再展示。`,
      '下线职位',
      { confirmButtonText: '确认下线', cancelButtonText: '取消', type: 'warning' }
    )
  } catch { return }
  try {
    await updateJobStatus(job.id, 0)
    ElNotification.success({ title: '已下线', message: `「${job.title}」已下线` })
    loadJobs()
  } catch (e) {
    console.error('职位下线失败', e)
    ElNotification.error({ title: '操作失败', message: '职位下线失败，请稍后重试' })
  }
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
.company-logo.lg {
  width: 48px;
  height: 48px;
  font-size: 20px;
  border-radius: 12px;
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
.status-tag.pending { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.status-tag.pending::before { background: #f59e0b; }
.status-tag.approved { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.status-tag.approved::before { background: #22c55e; }
.status-tag.rejected { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.status-tag.rejected::before { background: #ef4444; }
.status-tag.offline { background: var(--bg-deep); color: var(--text-mute); }
.status-tag.offline::before { background: var(--text-mute); }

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
.row-btn.approve:hover { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.row-btn.reject:hover { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.row-btn.danger:hover { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }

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

/* 职位标签 */
.job-tag {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
}

/* 驳回选项 */
.reject-option {
  text-align: left;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  font-size: 13px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.reject-option:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}
.reject-option.active {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
  font-weight: 600;
}

/* 驳回按钮 */
.btn-reject {
  background: color-mix(in srgb, #ef4444 14%, transparent);
  color: #ef4444;
  border: 1px solid color-mix(in srgb, #ef4444 28%, transparent);
}
.btn-reject:hover {
  background: color-mix(in srgb, #ef4444 22%, transparent);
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
.form-input {
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  border: 1px solid transparent;
  outline: none;
  font-size: 14px;
  color: var(--text);
  transition: border-color .15s;
  width: 100%;
}
.form-input:focus { border-color: var(--brand); }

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
