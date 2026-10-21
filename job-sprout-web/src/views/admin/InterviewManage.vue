<template>
  <div class="interview-manage-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="返回前台" action-to="/home"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据看板', to: '/admin/dashboard' },
        { label: '用户管理', to: '/admin/users' },
        { label: '职位审核', to: '/admin/jobs' },
        { label: '面经审核', to: '/admin/interviews' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">面经审核</h1>
        <p class="text-lg" style="color:var(--text-soft)">审核用户分享的面试经验，处理违规内容</p>
      </section>

      <!-- 统计 -->
      <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-5 reveal">
        <div v-for="s in interviewStats" :key="s.label" class="stat-mini glass-card p-4">
          <div class="text-xs font-medium" style="color:var(--text-mute)">{{ s.label }}</div>
          <div class="text-2xl font-black mt-1" :style="{ color: s.color }">{{ s.value }}</div>
        </div>
      </div>

      <!-- 筛选 -->
      <div class="filter-bar glass-card p-4 mb-4 reveal">
        <div class="flex flex-wrap items-center gap-3">
          <div class="search-input">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input v-model="searchQuery" placeholder="搜索面经标题 / 作者 / 公司" class="flex-1 bg-transparent outline-none text-sm" />
          </div>
          <div class="filter-tabs">
            <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value">
              {{ t.label }}
              <span class="tab-count" v-if="t.count">{{ t.count }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 表格 -->
      <div class="table-wrap glass-card overflow-hidden reveal">
        <table class="admin-table">
          <thead>
            <tr>
              <th>标题</th>
              <th>作者</th>
              <th>公司</th>
              <th>难度</th>
              <th>发布时间</th>
              <th>标签</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="iv in pagedInterviews" :key="iv.id">
              <td>
                <div class="font-semibold text-sm truncate-cell">{{ iv.title }}</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ iv.position }}</div>
              </td>
              <td class="text-sm">{{ iv.author }}</td>
              <td>
                <div class="flex items-center gap-2">
                  <div class="company-logo" :style="{ background: iv.logoBg }">{{ iv.company.charAt(0) }}</div>
                  <span class="text-sm font-medium">{{ iv.company }}</span>
                </div>
              </td>
              <td class="text-sm">{{ iv.rating ? iv.rating + ' 星' : '—' }}</td>
              <td class="text-sm">{{ formatDate(iv.publishTime) }}</td>
              <td class="text-sm" style="max-width:180px"><span class="text-xs" style="color:var(--text-mute)">{{ iv.tagText || '—' }}</span></td>
              <td>
                <span class="status-tag" :class="iv.status">
                  {{ statusLabel(iv.status) }}
                </span>
              </td>
              <td>
                <div class="row-actions">
                  <button class="row-btn" title="查看详情" @click="viewInterview(iv)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                  </button>
                  <button v-if="iv.status === 'pending'" class="row-btn approve" title="通过" @click="approveInterview(iv)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                  </button>
                  <button v-if="iv.status === 'pending'" class="row-btn reject" title="拒绝" @click="rejectInterview(iv)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" x2="9" y1="9" y2="15"/><line x1="9" x2="15" y1="9" y2="15"/></svg>
                  </button>
                  <button v-if="iv.status === 'approved'" class="row-btn danger" title="下线" @click="offlineInterview(iv)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-if="filteredInterviews.length === 0" class="empty-state">
          <div class="text-4xl mb-2">📋</div>
          <p style="color:var(--text-mute)">没有匹配的面经</p>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-bar mt-4 flex items-center justify-between reveal">
        <span class="text-sm" style="color:var(--text-mute)">共 {{ filteredInterviews.length }} 条</span>
        <div class="flex items-center gap-2">
          <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
          <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: p === currentPage }" @click="currentPage = p">{{ p }}</button>
          <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
        </div>
      </div>

      <!-- 面经详情弹窗 -->
      <transition name="modal">
        <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
          <div class="modal-card glass" style="max-width:720px">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">面经详情</h3>
              <button class="modal-close" @click="showDetailModal = false">&times;</button>
            </div>
            <div v-if="viewingInterview" class="flex flex-col gap-4">
              <!-- 标题区 -->
              <div>
                <div class="text-xl font-black">{{ viewingInterview.title }}</div>
                <div class="flex items-center gap-3 mt-2">
                  <span class="type-chip" :class="'type-技术'">{{ viewingInterview.rating ? viewingInterview.rating + ' 星难度' : '未评级' }}</span>
                  <span class="text-sm" style="color:var(--text-mute)">{{ viewingInterview.position }}</span>
                  <span class="text-sm" style="color:var(--text-mute)">{{ viewingInterview.author }}</span>
                  <span class="text-sm" style="color:var(--text-mute)">{{ formatDate(viewingInterview.publishTime) }}</span>
                </div>
              </div>
              <!-- 公司 -->
              <div class="flex items-center gap-3 p-4 rounded-xl" style="background:var(--bg-deep)">
                <div class="company-logo lg" :style="{ background: viewingInterview.logoBg }">{{ viewingInterview.company.charAt(0) }}</div>
                <div>
                  <div class="font-bold">{{ viewingInterview.company }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">{{ viewingInterview.position }} · 难度 {{ viewingInterview.rating ? viewingInterview.rating + ' 星' : '未评级' }}</div>
                </div>
              </div>
              <!-- 面经内容 -->
              <div v-if="viewingInterview.content">
                <div class="text-sm font-bold mb-2">面经内容</div>
                <div class="text-sm leading-relaxed" style="color:var(--text-soft)">{{ viewingInterview.content }}</div>
              </div>
              <!-- Q&A 问答 -->
              <div v-if="viewingInterview.questions && viewingInterview.questions.length">
                <div class="text-sm font-bold mb-2">问答记录</div>
                <div class="flex flex-col gap-3">
                  <div v-for="(qa, i) in viewingInterview.questions" :key="i" class="qa-block">
                    <div class="qa-q">
                      <span class="qa-num">Q{{ i + 1 }}</span>
                      <span>{{ qa.q }}</span>
                    </div>
                    <div class="qa-a">{{ qa.a }}</div>
                  </div>
                </div>
              </div>
              <!-- 标签 -->
              <div v-if="viewingInterview.tags && viewingInterview.tags.length">
                <div class="text-sm font-bold mb-2">标签</div>
                <div class="flex flex-wrap gap-2">
                  <span v-for="tag in viewingInterview.tags" :key="tag" class="job-tag">{{ tag }}</span>
                </div>
              </div>
              <!-- 操作 -->
              <div v-if="viewingInterview.status === 'pending'" class="flex gap-3 pt-3 border-t" style="border-color:var(--line)">
                <button class="btn-brand flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="approveInterview(viewingInterview); showDetailModal = false">通过审核</button>
                <button class="btn-reject flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="rejectInterview(viewingInterview); showDetailModal = false">拒绝</button>
              </div>
              <div v-else-if="viewingInterview.status === 'approved'" class="flex gap-3 pt-3 border-t" style="border-color:var(--line)">
                <button class="btn-reject flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="offlineInterview(viewingInterview); showDetailModal = false">下线该面经</button>
              </div>
            </div>
          </div>
        </div>
      </transition>

      <!-- 拒绝弹窗 -->
      <transition name="modal">
        <div v-if="showRejectModal" class="modal-overlay" @click.self="showRejectModal = false">
          <div class="modal-card glass" style="max-width:440px">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">拒绝面经</h3>
              <button class="modal-close" @click="showRejectModal = false">&times;</button>
            </div>
            <p class="text-sm mb-4" style="color:var(--text-mute)">请选择或填写拒绝原因，将通知作者修改</p>
            <div class="flex flex-col gap-2 mb-4">
              <button v-for="r in rejectReasons" :key="r" class="reject-option" :class="{ active: rejectReason === r }" @click="rejectReason = r">
                {{ r }}
              </button>
            </div>
            <div class="form-field mb-4">
              <label class="form-label">补充说明（可选）</label>
              <textarea v-model="rejectDetail" class="form-input" rows="3" placeholder="请输入补充说明..." style="resize:none"></textarea>
            </div>
            <div class="flex justify-end gap-3 mt-4">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showRejectModal = false">取消</button>
              <button class="btn-reject px-6 py-2.5 rounded-xl text-sm font-semibold" @click="confirmReject">确认拒绝</button>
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
import { getExperiences, auditExperience } from '@/api/admin'

useScrollAnimations()

const searchQuery = ref('')
const filterStatus = ref('pending')
const currentPage = ref(1)
const pageSize = ref(10)

const showDetailModal = ref(false)
const showRejectModal = ref(false)
const viewingInterview = ref(null)
const rejectingInterview = ref(null)
const rejectReason = ref('')
const rejectDetail = ref('')

const rejectReasons = [
  '内容包含违规信息',
  '涉及公司机密/保密内容',
  '内容虚假/夸大宣传',
  '涉及人身攻击或歧视',
  '与面试经验无关的推广内容',
  '格式混乱/难以阅读',
]

// 面经数据：从后端真实接口拉取
const interviews = ref([])
const loading = ref(false)

function hashColor(str) {
  let h = 0
  const s = String(str || '')
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 360
  return `hsl(${h}, 62%, 50%)`
}

// audit_status：0=待审核 1=通过 2=拒绝
function normalizeExp(a) {
  const tags = a.tags ? a.tags.split(/[,，]/).map(t => t.trim()).filter(Boolean) : []
  return {
    id: a.id,
    title: `「${a.companyName || '未知公司'}」${a.jobTitle || '面经'}`,
    author: a.authorName || '匿名用户',
    company: a.companyName || '未知公司',
    position: a.jobTitle || '—',
    rating: a.rating,
    tagText: a.tags || '',
    tags,
    status: a.auditStatus === 1 ? 'approved' : a.auditStatus === 2 ? 'rejected' : 'pending',
    publishTime: a.createTime,
    logoBg: hashColor(a.companyName || a.id),
    content: a.experienceContent || '',
    questions: [],
  }
}

async function loadInterviews() {
  loading.value = true
  try {
    const res = await getExperiences({ page: 1, size: 1000 })
    const d = res.data
    const list = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    interviews.value = list.map(normalizeExp)
  } catch (e) {
    console.error('面经列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '面经列表加载失败' })
  } finally {
    loading.value = false
  }
}

onMounted(loadInterviews)


const interviewStats = computed(() => [
  { label: '待审核', value: interviews.value.filter(i => i.status === 'pending').length, color: '#f59e0b' },
  { label: '已通过', value: interviews.value.filter(i => i.status === 'approved').length, color: '#22c55e' },
  { label: '已拒绝', value: interviews.value.filter(i => i.status === 'rejected').length, color: '#ef4444' },
  { label: '总面经数', value: interviews.value.length, color: 'var(--brand)' },
])

const statusTabs = computed(() => [
  { label: '全部', value: '', count: interviews.value.length },
  { label: '待审核', value: 'pending', count: interviews.value.filter(i => i.status === 'pending').length },
  { label: '已通过', value: 'approved', count: interviews.value.filter(i => i.status === 'approved').length },
  { label: '已拒绝', value: 'rejected', count: interviews.value.filter(i => i.status === 'rejected').length },
])

const filteredInterviews = computed(() => {
  let result = [...interviews.value]
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(i =>
      i.title.toLowerCase().includes(q) ||
      i.author.toLowerCase().includes(q) ||
      i.company.toLowerCase().includes(q)
    )
  }
  if (filterStatus.value) result = result.filter(i => i.status === filterStatus.value)
  return result.sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredInterviews.value.length / pageSize.value)))
const pagedInterviews = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredInterviews.value.slice(start, start + pageSize.value)
})

function statusLabel(s) {
  return { pending: '待审核', approved: '已通过', rejected: '已拒绝', offline: '已下线' }[s] || s
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('zh-CN')
}

function viewInterview(iv) {
  viewingInterview.value = iv
  showDetailModal.value = true
}

async function approveInterview(iv) {
  try {
    await auditExperience(iv.id, 'approve')
    ElNotification.success({ title: '审核通过', message: `「${iv.title}」已通过审核` })
    showDetailModal.value = false
    loadInterviews()
  } catch (e) {
    console.error('面经审核失败', e)
    ElNotification.error({ title: '操作失败', message: '面经审核失败，请稍后重试' })
  }
}

function rejectInterview(iv) {
  rejectingInterview.value = iv
  rejectReason.value = ''
  rejectDetail.value = ''
  showRejectModal.value = true
}

async function confirmReject() {
  if (!rejectReason.value) {
    ElNotification.warning({ title: '请选择拒绝原因' })
    return
  }
  try {
    const reason = rejectDetail.value ? `${rejectReason.value}：${rejectDetail.value}` : rejectReason.value
    await auditExperience(rejectingInterview.value.id, 'reject', reason)
    ElNotification.success({ title: '已拒绝', message: `「${rejectingInterview.value.title}」已拒绝` })
    showRejectModal.value = false
    loadInterviews()
  } catch (e) {
    console.error('面经审核失败', e)
    ElNotification.error({ title: '操作失败', message: '面经审核失败，请稍后重试' })
  }
}

async function offlineInterview(iv) {
  try {
    await confirmDialog(
      `确定要将「${iv.title}」下线吗？下线后将不再展示给用户。`,
      '下线确认',
      { confirmButtonText: '确认下线', cancelButtonText: '取消', type: 'warning' }
    )
  } catch { return }
  try {
    await auditExperience(iv.id, 'reject')
    ElNotification.success({ title: '已下线', message: `「${iv.title}」已下线` })
    loadInterviews()
  } catch (e) {
    console.error('面经下线失败', e)
    ElNotification.error({ title: '操作失败', message: '面经下线失败，请稍后重试' })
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
  max-width: 420px;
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

.truncate-cell {
  max-width: 240px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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
.company-logo.lg {
  width: 48px;
  height: 48px;
  font-size: 20px;
  border-radius: 12px;
}

/* 面试类型 chip */
.type-chip {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  background: var(--bg-deep);
  color: var(--text-soft);
}
.type-chip.type-技术 { background: color-mix(in srgb, #3b82f6 12%, transparent); color: #3b82f6; }
.type-chip.type-hr { background: color-mix(in srgb, #a855f7 12%, transparent); color: #a855f7; }
.type-chip.type-manager { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.type-chip.type-group { background: color-mix(in srgb, #14b8a6 12%, transparent); color: #14b8a6; }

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

/* 面经标签 */
.job-tag {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
}

/* Q&A 问答块 */
.qa-block {
  padding: 14px 16px;
  border-radius: 12px;
  background: var(--bg-deep);
}
.qa-q {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}
.qa-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  height: 22px;
  padding: 0 6px;
  border-radius: 6px;
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}
.qa-a {
  margin-top: 8px;
  margin-left: 36px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--text-soft);
}

/* 拒绝选项 */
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

/* 表单字段 */
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-mute);
}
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
  font-family: inherit;
}
.form-input:focus { border-color: var(--brand); }

/* 拒绝按钮 */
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
