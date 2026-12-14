<template>
  <div class="company-offers-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="返回前台"
      action-to="/home"
      :links="[
        { label: '工作台', to: '/company/dashboard' },
        { label: '职位管理', to: '/company/jobs' },
        { label: '简历管理', to: '/company/resumes' },
        { label: '面试管理', to: '/company/interviews' },
        { label: 'Offer 管理', to: '/company/offers' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-8">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 企业招聘</div>
        <div class="flex flex-col md:flex-row md:items-end justify-between gap-5">
          <div>
            <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">Offer 管理</h1>
            <p class="text-lg" style="color:var(--text-soft)">向心仪的候选人发出正式录用邀请</p>
          </div>
          <button class="magnetic btn-brand px-5 py-3 rounded-xl text-sm font-semibold flex items-center justify-center gap-2 flex-shrink-0" @click="openIssue">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14" /></svg>
            发放 Offer
          </button>
        </div>
      </section>

      <!-- 概览 -->
      <section v-if="!loading && list.length" class="reveal grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        <div v-for="s in summary" :key="s.label" class="stat-card glass-card p-4 md:p-5">
          <div class="flex items-center gap-3">
            <div class="stat-icon" :style="{ background: 'color-mix(in srgb,' + s.color + ' 13%,transparent)', color: s.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
            </div>
            <div>
              <div class="text-2xl font-black leading-none">{{ s.value }}</div>
              <div class="text-xs mt-1.5" style="color:var(--text-mute)">{{ s.label }}</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 状态筛选 -->
      <div class="reveal flex flex-wrap items-center gap-2 mb-6">
        <button v-for="t in tabs" :key="t.value" class="filter-tab" :class="{ active: activeTab === t.value }" @click="activeTab = t.value">
          {{ t.label }} <span class="tab-count">{{ countBy(t.value) }}</span>
        </button>
        <div class="flex-1"></div>
        <button class="text-xs font-semibold px-3 py-1.5 rounded-lg refresh-btn" @click="loadList">刷新</button>
      </div>

      <!-- 加载态 -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-20 glass-card rounded-2xl" style="color:var(--text-mute)">
        <div class="loading-ring"></div>
        <p class="mt-4 text-sm">Offer 记录加载中...</p>
      </div>

      <!-- 错误态 -->
      <div v-else-if="loadError" class="empty-state reveal glass-card rounded-2xl">
        <div class="empty-icon">
          <svg class="w-14 h-14" fill="none" stroke="currentColor" stroke-width="1.4" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10" /><line x1="12" y1="8" x2="12" y2="12" /><line x1="12" y1="16" x2="12.01" y2="16" /></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">加载失败</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">网络异常，请稍后重试</p>
        <button class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="loadList">重新加载</button>
      </div>

      <template v-else>
        <!-- 列表 -->
        <div class="glass-card rounded-2xl overflow-hidden reveal">
          <div class="table-scroll">
            <table class="offer-table">
              <thead>
                <tr>
                  <th>候选人</th>
                  <th>职位</th>
                  <th>薪资</th>
                  <th>状态</th>
                  <th>入职 / 截止</th>
                  <th>发放时间</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="offer in filteredList" :key="offer.id">
                  <td>
                    <div class="flex items-center gap-2">
                      <div class="candidate-avatar">{{ candidateName(offer).charAt(0) }}</div>
                      <div class="min-w-0">
                        <div class="font-semibold text-sm truncate">{{ candidateName(offer) }}</div>
                        <div class="text-[11px]" style="color:var(--text-mute)">投递 #{{ offer.applyId || '—' }}</div>
                      </div>
                    </div>
                  </td>
                  <td>
                    <div class="text-sm font-medium">{{ offer.position }}</div>
                    <div class="text-[11px]" style="color:var(--text-mute)">{{ offer.company }}</div>
                  </td>
                  <td><span class="text-sm font-bold" style="color:var(--brand)">{{ offer.salary || '面议' }}</span></td>
                  <td><span class="status-chip" :class="'offer-status-' + offer.status">{{ statusLabel(offer.status) }}</span></td>
                  <td>
                    <div class="text-xs">{{ offer.onboardDate }}</div>
                    <div class="text-[11px]" style="color:var(--text-mute)">截止 {{ offer.deadline }}</div>
                  </td>
                  <td class="text-xs" style="color:var(--text-mute)">{{ offer.createdAt }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- 备注区域（卡片式，小屏友好） -->
        <div v-if="filteredList.some((o) => o.remark)" class="mt-4 grid md:grid-cols-2 gap-3">
          <div v-for="offer in filteredList.filter((o) => o.remark)" :key="'r' + offer.id" class="glass-card rounded-xl px-4 py-3 text-xs" style="color:var(--text-soft)">
            <span class="font-bold" style="color:var(--text)">{{ candidateName(offer) }} · {{ offer.position }}：</span>{{ offer.remark }}
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="!filteredList.length" class="empty-state reveal glass-card rounded-2xl">
          <div class="empty-icon">
            <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><rect x="3" y="8" width="18" height="13" rx="2" /><path d="M8 8V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v3" /><path d="M3 13h18" /></svg>
          </div>
          <h3 class="text-xl font-bold mt-4">{{ list.length ? '该状态下暂无 Offer' : '还没有发放过 Offer' }}</h3>
          <p class="text-sm mt-2" style="color:var(--text-mute)">{{ list.length ? '切换状态筛选看看吧' : '从候选人中挑选合适的人选，发出第一份邀请' }}</p>
          <button class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="openIssue">发放 Offer</button>
        </div>
      </template>
    </div>

    <!-- 发放 Offer 对话框 -->
    <el-dialog
      v-model="issueVisible"
      title="发放 Offer"
      width="600px"
      class="offer-dialog"
      modal-class="offer-dialog-modal"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="flex flex-col gap-4">
        <div class="form-field">
          <label class="form-label">关联投递记录 <span class="optional">（可选，选择后自动补全候选人信息）</span></label>
          <el-select
            v-model="form.applyId"
            filterable
            clearable
            placeholder="搜索候选人或职位"
            class="full-select"
            @change="onCandidateChange"
          >
            <el-option v-for="c in candidates" :key="c.id" :label="`${c.name} · ${c.position}`" :value="c.id">
              <div class="flex items-center justify-between gap-3">
                <span>{{ c.name }} · {{ c.position }}</span>
                <span class="text-[11px]" style="color:var(--text-mute)">投递 #{{ c.id }}</span>
              </div>
            </el-option>
          </el-select>
          <p v-if="!candidates.length" class="text-[11px] mt-1" style="color:var(--text-mute)">暂无可选择的投递记录，可直接手动填写下方信息</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div class="form-field">
            <label class="form-label">职位 <span class="req">*</span></label>
            <input v-model="form.position" class="form-input" placeholder="如：Java 后端开发" />
          </div>
          <div class="form-field">
            <label class="form-label">薪资 <span class="req">*</span></label>
            <input v-model="form.salary" class="form-input" placeholder="如：20K × 14薪" />
          </div>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div class="form-field">
            <label class="form-label">入职日期 <span class="req">*</span></label>
            <el-date-picker v-model="form.onboardDate" type="date" value-format="YYYY-MM-DD" placeholder="选择入职日期" class="full-select" />
          </div>
          <div class="form-field">
            <label class="form-label">接受截止日期 <span class="req">*</span></label>
            <el-date-picker v-model="form.deadline" type="date" value-format="YYYY-MM-DD" placeholder="选择截止日期" class="full-select" />
          </div>
        </div>

        <div class="form-field">
          <label class="form-label">备注</label>
          <textarea v-model="form.remark" class="form-input form-textarea" rows="3" placeholder="补充说明，如报到材料、薪资构成等（选填）"></textarea>
        </div>
      </div>
      <template #footer>
        <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="issueVisible = false">取消</button>
        <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" :disabled="submitting" @click="submitIssue">
          {{ submitting ? '发放中...' : '确认发放' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { createOffer, companyOffers } from '@/api/boost'
import { getResumes } from '@/api/company'
import { formatDate, formatDateTime } from '@/utils/format'

useScrollAnimations()

const loading = ref(true)
const loadError = ref(false)
const list = ref([])
const candidates = ref([])
const activeTab = ref('all')

const issueVisible = ref(false)
const submitting = ref(false)
const form = reactive({
  applyId: null,
  jobId: null,
  studentUserId: null,
  position: '',
  salary: '',
  onboardDate: '',
  deadline: '',
  remark: '',
})

const STATUS = {
  0: { label: '待接受' },
  1: { label: '已接受' },
  2: { label: '已拒绝' },
  3: { label: '已过期' },
}
const STRING_STATUS = {
  pending: 0, '待接受': 0,
  accepted: 1, '已接受': 1,
  rejected: 2, '已拒绝': 2,
  expired: 3, '已过期': 3,
}

function toStatus(v) {
  if (typeof v === 'string' && !/^\d+$/.test(v)) {
    const s = STRING_STATUS[v.trim()]
    return s === undefined ? 0 : s
  }
  const n = Number(v)
  return STATUS[n] ? n : 0
}

function normalizeOffer(o) {
  return {
    id: o.id,
    applyId: o.applyId,
    jobId: o.jobId,
    studentUserId: o.studentUserId,
    position: o.position || o.jobTitle || '职位',
    company: o.companyName || o.company || '企业',
    salary: o.salary || '',
    onboardDate: formatDate(o.onboardDate || o.entryDate),
    deadline: formatDate(o.deadline || o.expireDate),
    status: toStatus(o.status),
    remark: o.remark || '',
    createdAt: formatDateTime(o.createTime),
  }
}

function normalizeCandidate(r) {
  return {
    id: r.id || r.applyId,
    userId: r.userId || r.studentUserId,
    jobId: r.jobId,
    name: r.realName || r.name || r.nickname || '候选人',
    position: r.jobTitle || r.position || '职位',
  }
}

function toArray(d) {
  if (Array.isArray(d)) return d
  if (d && Array.isArray(d.records)) return d.records
  if (d && Array.isArray(d.list)) return d.list
  return []
}

async function loadCandidates() {
  try {
    const res = await getResumes({ page: 1, pageSize: 1000 })
    candidates.value = toArray(res && res.data).map(normalizeCandidate).filter((c) => c.id)
  } catch (e) {
    console.error('投递记录加载失败', e)
    ElNotification.warning({ title: '投递记录加载失败', message: '仍可手动填写 Offer 信息' })
  }
}

async function loadList() {
  loading.value = true
  loadError.value = false
  try {
    const res = await companyOffers()
    list.value = toArray(res && res.data).map(normalizeOffer)
  } catch (e) {
    console.error('企业 Offer 加载失败', e)
    loadError.value = true
    ElNotification.error({ title: '加载失败', message: e?.result?.message || 'Offer 列表加载失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

const tabs = [
  { label: '全部', value: 'all' },
  { label: '待接受', value: 0 },
  { label: '已接受', value: 1 },
  { label: '已拒绝', value: 2 },
  { label: '已过期', value: 3 },
]

const filteredList = computed(() => activeTab.value === 'all' ? list.value : list.value.filter((o) => o.status === activeTab.value))

function countBy(v) {
  return v === 'all' ? list.value.length : list.value.filter((o) => o.status === v).length
}

const summary = computed(() => [
  { label: '已发放', value: list.value.length, color: '#5B4BE0', icon: '<path d="M20 7h-4V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v2H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2z" /><path d="M8 7V5h8v2" />' },
  { label: '待接受', value: countBy(0), color: '#22c55e', icon: '<circle cx="12" cy="12" r="9" /><polyline points="12 7 12 12 15 14" />' },
  { label: '已接受', value: countBy(1), color: '#06b6d4', icon: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" />' },
  { label: '已拒绝', value: countBy(2), color: '#ef4444', icon: '<circle cx="12" cy="12" r="10" /><line x1="15" y1="9" x2="9" y2="15" /><line x1="9" y1="9" x2="15" y2="15" />' },
])

function statusLabel(s) {
  return STATUS[s]?.label || '待接受'
}

const candidateMap = computed(() => {
  const m = new Map()
  candidates.value.forEach((c) => {
    m.set(String(c.id), c.name)
    if (c.userId) m.set('u' + c.userId, c.name)
  })
  return m
})

function candidateName(offer) {
  return candidateMap.value.get(String(offer.applyId))
    || (offer.studentUserId ? candidateMap.value.get('u' + offer.studentUserId) : null)
    || (offer.studentUserId ? `候选人 #${offer.studentUserId}` : (offer.applyId ? `候选人 #${offer.applyId}` : '候选人'))
}

function openIssue() {
  Object.assign(form, { applyId: null, jobId: null, studentUserId: null, position: '', salary: '', onboardDate: '', deadline: '', remark: '' })
  issueVisible.value = true
}

function onCandidateChange(id) {
  const c = candidates.value.find((x) => x.id === id)
  if (!c) {
    form.jobId = null
    form.studentUserId = null
    return
  }
  form.jobId = c.jobId || null
  form.studentUserId = c.userId || null
  if (!form.position) form.position = c.position
}

async function submitIssue() {
  if (!form.position.trim()) {
    ElNotification.warning({ title: '请填写职位' })
    return
  }
  if (!form.salary.trim()) {
    ElNotification.warning({ title: '请填写薪资' })
    return
  }
  if (!form.onboardDate || !form.deadline) {
    ElNotification.warning({ title: '请选择入职日期和截止日期' })
    return
  }
  submitting.value = true
  try {
    const payload = {
      position: form.position.trim(),
      salary: form.salary.trim(),
      onboardDate: form.onboardDate,
      deadline: form.deadline,
      remark: form.remark.trim() || null,
    }
    if (form.applyId) {
      payload.applyId = form.applyId
      if (form.jobId) payload.jobId = form.jobId
      if (form.studentUserId) payload.studentUserId = form.studentUserId
    }
    await createOffer(payload)
    issueVisible.value = false
    ElNotification.success({ title: '发放成功', message: 'Offer 已发送给候选人' })
    await loadList()
  } catch (e) {
    console.error('Offer 发放失败', e)
    ElNotification.error({ title: '发放失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadList()
  loadCandidates()
})
</script>

<style scoped>
.stat-card { transition: transform .3s; }
.stat-card:hover { transform: translateY(-3px); }
.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.filter-tab {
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
.filter-tab:hover { border-color: var(--brand); color: var(--brand); }
.filter-tab.active { background: var(--brand); color: #fff; border-color: transparent; }
.tab-count {
  padding: 1px 7px;
  border-radius: 999px;
  background: color-mix(in srgb, #000 8%, transparent);
  font-size: 11px;
}
.filter-tab.active .tab-count { background: rgba(255, 255, 255, .25); }
.refresh-btn { color: var(--brand); background: color-mix(in srgb, var(--brand) 10%, transparent); }

.table-scroll { overflow-x: auto; }
.offer-table { width: 100%; border-collapse: collapse; min-width: 720px; }
.offer-table th {
  text-align: left;
  font-size: 12px;
  font-weight: 600;
  padding: 14px 18px;
  color: var(--text-mute);
  background: var(--bg-deep);
  white-space: nowrap;
}
.offer-table td { padding: 14px 18px; border-top: 1px solid var(--line); }
.offer-table tbody tr { transition: background .15s; }
.offer-table tbody tr:hover { background: color-mix(in srgb, var(--brand) 4%, transparent); }
.candidate-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, var(--brand), var(--accent));
}
.status-chip {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}
.offer-status-0 { background: color-mix(in srgb, #22c55e 15%, transparent); color: #16a34a; }
.offer-status-1 { background: color-mix(in srgb, var(--brand) 14%, transparent); color: var(--brand); }
.offer-status-2 { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.offer-status-3 { background: color-mix(in srgb, #94a3b8 18%, transparent); color: #64748b; }

.form-field { display: flex; flex-direction: column; }
.form-label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 8px; color: var(--text); }
.form-label .req { color: #ef4444; }
.form-label .optional { font-size: 11px; font-weight: 400; color: var(--text-mute); }
.form-textarea { resize: vertical; line-height: 1.6; }
.full-select { width: 100%; }

.empty-state { text-align: center; padding: 70px 20px; color: var(--text-mute); }
.empty-icon {
  width: 88px;
  height: 88px;
  border-radius: 26px;
  background: var(--bg-deep);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.loading-ring {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 3px solid var(--card-border);
  border-top-color: var(--brand);
  animation: spin .8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

:deep(.offer-dialog) {
  border-radius: 20px !important;
  background: var(--glass-bg-strong) !important;
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border) !important;
  box-shadow: var(--glass-shadow);
}
:deep(.offer-dialog .el-dialog__header) { padding: 20px 24px 10px; margin-right: 0; }
:deep(.offer-dialog .el-dialog__title) { font-weight: 800; color: var(--text); }
:deep(.offer-dialog .el-dialog__body) { padding: 8px 24px 12px; }
:deep(.offer-dialog .el-dialog__footer) { padding: 8px 24px 20px; }
:deep(.offer-dialog-modal) { backdrop-filter: blur(6px); }
:deep(.offer-dialog .el-select__wrapper),
:deep(.offer-dialog .el-date-editor) { border-radius: 12px; background: var(--bg-deep); }

@media (max-width: 640px) {
  :deep(.offer-dialog) { width: calc(100% - 24px) !important; margin: 12px !important; }
}
</style>
