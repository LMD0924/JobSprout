<template>
  <div class="company-manage-page min-h-screen">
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
        { label: '企业管理', to: '/admin/companies' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">企业管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">审核企业入驻、管理企业信息与状态</p>
      </section>

      <!-- 统计卡 -->
      <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-5">
        <div v-for="s in companyStats" :key="s.label" class="stat-mini glass-card p-4">
          <div class="text-xs font-medium" style="color:var(--text-mute)">{{ s.label }}</div>
          <div class="text-2xl font-black mt-1" :style="{ color: s.color }">{{ s.value }}</div>
        </div>
      </div>

      <!-- 筛选 -->
      <div class="filter-bar glass-card p-4 mb-4">
        <div class="flex flex-wrap items-center gap-3">
          <div class="search-input">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input v-model="searchQuery" placeholder="搜索企业名称 / 联系人" class="flex-1 bg-transparent outline-none text-sm" />
          </div>
          <div class="filter-tabs">
            <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value">
              {{ t.label }}
              <span class="tab-count" v-if="t.count !== undefined">{{ t.count }}</span>
            </button>
          </div>
          <select v-model="filterIndustry" class="select-input">
            <option value="">全部行业</option>
            <option v-for="i in industries" :key="i" :value="i">{{ i }}</option>
          </select>
        </div>
      </div>

      <!-- 表格 -->
      <div class="table-wrap glass-card overflow-hidden">
        <table class="admin-table">
          <thead>
            <tr>
              <th>企业</th>
              <th>行业</th>
              <th>规模</th>
              <th>联系人</th>
              <th>注册时间</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="c in pagedCompanies" :key="c.id">
              <td>
                <div class="flex items-center gap-2">
                  <div class="company-logo" :style="{ background: c.logoBg }">{{ c.name.charAt(0) }}</div>
                  <span class="text-sm font-medium">{{ c.name }}</span>
                </div>
              </td>
              <td class="text-sm">{{ c.industry }}</td>
              <td class="text-sm">{{ c.scale }}</td>
              <td>
                <div class="text-sm font-medium">{{ c.contact }}</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ c.phone }}</div>
              </td>
              <td class="text-sm">{{ formatDate(c.createTime) }}</td>
              <td>
                <span class="status-tag" :class="c.status">
                  {{ statusLabel(c.status) }}
                </span>
              </td>
              <td>
                <div class="row-actions">
                  <button class="row-btn" title="查看详情" @click="viewCompany(c)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                  </button>
                  <button v-if="c.status === 'pending'" class="row-btn approve" title="通过" @click="approveCompany(c)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                  </button>
                  <button v-if="c.status === 'pending'" class="row-btn reject" title="拒绝" @click="rejectCompany(c)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" x2="9" y1="9" y2="15"/><line x1="9" x2="15" y1="9" y2="15"/></svg>
                  </button>
                  <button v-if="c.status === 'approved'" class="row-btn danger" title="冻结" @click="freezeCompany(c)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                  </button>
                  <button v-if="c.status === 'offline'" class="row-btn approve" title="解冻" @click="unfreezeCompany(c)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 9.9-1"/></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-if="filteredCompanies.length === 0" class="empty-state">
          <div class="text-4xl mb-2">🏢</div>
          <p style="color:var(--text-mute)">没有匹配的企业</p>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-bar mt-4 flex items-center justify-between">
        <span class="text-sm" style="color:var(--text-mute)">共 {{ filteredCompanies.length }} 条</span>
        <div class="flex items-center gap-2">
          <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
          <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: p === currentPage }" @click="currentPage = p">{{ p }}</button>
          <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
        </div>
      </div>

      <!-- 企业详情弹窗 -->
      <transition name="modal">
        <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
          <div class="modal-card glass" style="max-width:680px">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">企业详情</h3>
              <button class="modal-close" @click="showDetailModal = false">&times;</button>
            </div>
            <div v-if="viewingCompany" class="flex flex-col gap-4">
              <div v-if="viewingCompany.licenseUrl" class="mb-4">
                <p class="text-sm font-semibold mb-2">营业执照</p>
                <el-image :src="imageUrl(viewingCompany.licenseUrl)" :preview-src-list="[imageUrl(viewingCompany.licenseUrl)]"
                  preview-teleported fit="contain" style="width:100%;height:180px" />
              </div>
              <!-- 企业头部 -->
              <div class="flex items-center gap-4 p-4 rounded-xl" style="background:var(--bg-deep)">
                <div class="company-logo lg" :style="{ background: viewingCompany.logoBg }">{{ viewingCompany.name.charAt(0) }}</div>
                <div class="flex-1">
                  <div class="text-lg font-black">{{ viewingCompany.name }}</div>
                  <div class="flex items-center gap-3 mt-1">
                    <span class="text-sm" style="color:var(--text-mute)">{{ viewingCompany.industry }}</span>
                    <span class="text-sm" style="color:var(--text-mute)">·</span>
                    <span class="text-sm" style="color:var(--text-mute)">{{ viewingCompany.scale }}</span>
                  </div>
                </div>
                <span class="status-tag" :class="viewingCompany.status">{{ statusLabel(viewingCompany.status) }}</span>
              </div>

              <!-- 基本信息 -->
              <div>
                <div class="text-sm font-bold mb-3">基本信息</div>
                <div class="grid grid-cols-2 gap-3">
                  <div class="form-field p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="form-label">联系人</div>
                    <div class="text-sm font-medium">{{ viewingCompany.contact }}</div>
                  </div>
                  <div class="form-field p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="form-label">联系电话</div>
                    <div class="text-sm font-medium">{{ viewingCompany.phone }}</div>
                  </div>
                  <div class="form-field p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="form-label">注册时间</div>
                    <div class="text-sm font-medium">{{ formatDate(viewingCompany.createTime) }}</div>
                  </div>
                  <div class="form-field p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="form-label">企业规模</div>
                    <div class="text-sm font-medium">{{ viewingCompany.scale }}</div>
                  </div>
                  <div class="form-field p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="form-label">所属行业</div>
                    <div class="text-sm font-medium">{{ viewingCompany.industry }}</div>
                  </div>
                  <div class="form-field p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="form-label">统一社会信用代码</div>
                    <div class="text-sm font-medium">{{ viewingCompany.creditCode }}</div>
                  </div>
                </div>
              </div>

              <!-- 营业执照 -->
              <div>
                <div class="text-sm font-bold mb-2">营业执照</div>
                <div class="license-placeholder flex flex-col items-center justify-center rounded-xl" style="background:var(--bg-deep);min-height:160px">
                  <svg class="w-10 h-10 mb-2" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24" style="color:var(--text-mute)"><rect x="3" y="3" width="18" height="18" rx="2"/><path d="M3 9h18M9 21V9"/></svg>
                  <div class="text-xs" style="color:var(--text-mute)">营业执照占位</div>
                  <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ viewingCompany.name }}</div>
                </div>
              </div>

              <!-- 绑定HR列表 -->
              <div>
                <div class="text-sm font-bold mb-2">绑定 HR 列表</div>
                <div class="flex flex-col gap-2">
                  <div v-for="hr in viewingCompany.hrList" :key="hr.id" class="flex items-center justify-between p-3 rounded-lg" style="background:var(--bg-deep)">
                    <div class="flex items-center gap-3">
                      <div class="company-logo" :style="{ background: hr.avatarBg }">{{ hr.name.charAt(0) }}</div>
                      <div>
                        <div class="text-sm font-medium">{{ hr.name }}</div>
                        <div class="text-xs" style="color:var(--text-mute)">{{ hr.email }}</div>
                      </div>
                    </div>
                    <span class="text-xs" style="color:var(--text-mute)">{{ hr.position }}</span>
                  </div>
                  <div v-if="!viewingCompany.hrList.length" class="text-sm text-center py-4" style="color:var(--text-mute)">暂无绑定 HR</div>
                </div>
              </div>

              <!-- 操作 -->
              <div v-if="viewingCompany.status === 'pending'" class="flex gap-3 pt-3 border-t" style="border-color:var(--line)">
                <button class="btn-brand flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="approveCompany(viewingCompany); showDetailModal = false">通过认证</button>
                <button class="btn-reject flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="rejectCompany(viewingCompany); showDetailModal = false">拒绝</button>
              </div>
              <div v-else-if="viewingCompany.status === 'approved'" class="flex gap-3 pt-3 border-t" style="border-color:var(--line)">
                <button class="btn-reject flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="freezeCompany(viewingCompany); showDetailModal = false">冻结企业</button>
              </div>
              <div v-else-if="viewingCompany.status === 'offline'" class="flex gap-3 pt-3 border-t" style="border-color:var(--line)">
                <button class="btn-brand flex-1 py-2.5 rounded-xl text-sm font-semibold" @click="unfreezeCompany(viewingCompany); showDetailModal = false">解冻企业</button>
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
              <h3 class="text-lg font-bold">拒绝企业入驻</h3>
              <button class="modal-close" @click="showRejectModal = false">&times;</button>
            </div>
            <p class="text-sm mb-4" style="color:var(--text-mute)">请选择或填写拒绝原因，将通知企业修改后重新提交</p>
            <div class="flex flex-col gap-2 mb-4">
              <button v-for="r in rejectReasons" :key="r" class="reject-option" :class="{ active: rejectReason === r }" @click="rejectReason = r">
                {{ r }}
              </button>
            </div>
            <textarea v-model="rejectDetail" class="form-input" rows="3" placeholder="补充说明（可选）" style="resize:none"></textarea>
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
import { ref, computed, onMounted } from 'vue'
import { ElNotification, ElMessageBox } from 'element-plus'
import { imageUrl } from '@/api/file'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getCompanies, auditCompany, updateCompanyStatus } from '@/api/admin'

useScrollAnimations()

const searchQuery = ref('')
const filterStatus = ref('pending')
const filterIndustry = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const showDetailModal = ref(false)
const showRejectModal = ref(false)
const viewingCompany = ref(null)
const rejectingCompany = ref(null)
const rejectReason = ref('')
const rejectDetail = ref('')

// 行业选项由真实数据动态生成（见下方 computed）

const rejectReasons = [
  '营业执照信息不清晰',
  '企业名称与资质不符',
  '行业资质证明缺失',
  '联系信息无法核实',
  '涉嫌违规经营',
]

// 企业数据：从后端真实接口拉取
const companies = ref([])
const loading = ref(false)

function hashColor(str) {
  let h = 0
  const s = String(str || '')
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 360
  return `hsl(${h}, 62%, 50%)`
}

// audit_status：0=待审核 1=通过 2=拒绝；status：1=正常 0=冻结
function companyStatus(a) {
  if (a.auditStatus === 0) return 'pending'
  if (a.auditStatus === 2) return 'rejected'
  return a.status === 0 ? 'offline' : 'approved'
}

function normalizeCompany(a) {
  return {
    id: a.id,
    licenseUrl: a.licenseUrl,
    userId: a.userId,
    name: a.companyName || '未知企业',
    logoBg: hashColor(a.companyName || a.id),
    industry: a.industry || '—',
    scale: a.size || '—',
    contact: a.contactName || '—',
    phone: a.contactPhone || '—',
    createTime: a.createTime,
    status: companyStatus(a),
    auditStatus: a.auditStatus,
    creditCode: '—',
    hrList: [],
  }
}

async function loadCompanies() {
  loading.value = true
  try {
    const res = await getCompanies({ page: 1, size: 1000 })
    const d = res.data
    const list = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    companies.value = list.map(normalizeCompany)
  } catch (e) {
    console.error('企业列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '企业列表加载失败' })
  } finally {
    loading.value = false
  }
}

onMounted(loadCompanies)

const industries = computed(() => {
  const set = new Set()
  companies.value.forEach(c => { if (c.industry && c.industry !== '—') set.add(c.industry) })
  return [...set]
})


const companyStats = computed(() => [
  { label: '待审核', value: companies.value.filter(c => c.status === 'pending').length, color: '#f59e0b' },
  { label: '已认证', value: companies.value.filter(c => c.status === 'approved').length, color: '#22c55e' },
  { label: '已冻结', value: companies.value.filter(c => c.status === 'offline').length, color: '#ef4444' },
  { label: '企业总数', value: companies.value.length, color: 'var(--brand)' },
])

const statusTabs = computed(() => [
  { label: '全部', value: '', count: companies.value.length },
  { label: '待审核', value: 'pending', count: companies.value.filter(c => c.status === 'pending').length },
  { label: '已认证', value: 'approved', count: companies.value.filter(c => c.status === 'approved').length },
  { label: '已冻结', value: 'offline', count: companies.value.filter(c => c.status === 'offline').length },
])

const filteredCompanies = computed(() => {
  let result = [...companies.value]
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(c =>
      c.name.toLowerCase().includes(q) ||
      c.contact.toLowerCase().includes(q)
    )
  }
  if (filterStatus.value) result = result.filter(c => c.status === filterStatus.value)
  if (filterIndustry.value) result = result.filter(c => c.industry === filterIndustry.value)
  return result.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredCompanies.value.length / pageSize.value)))
const pagedCompanies = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredCompanies.value.slice(start, start + pageSize.value)
})

function statusLabel(s) {
  return { pending: '待审核', approved: '已认证', offline: '已冻结', rejected: '已拒绝' }[s] || s
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('zh-CN')
}

function viewCompany(c) {
  viewingCompany.value = c
  showDetailModal.value = true
}

async function approveCompany(c) {
  try {
    await ElMessageBox.confirm(`确认通过「${c.name}」的企业认证申请吗？`, '通过认证', {
      confirmButtonText: '确认通过',
      cancelButtonText: '取消',
      type: 'success',
    })
  } catch { return }
  try {
    await auditCompany(c.id, 'approve')
    ElNotification.success({ title: '认证通过', message: `「${c.name}」已通过企业认证` })
    loadCompanies()
  } catch (e) {
    console.error('企业审核失败', e)
    ElNotification.error({ title: '操作失败', message: '企业审核失败，请稍后重试' })
  }
}

function rejectCompany(c) {
  rejectingCompany.value = c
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
    await auditCompany(rejectingCompany.value.id, 'reject', reason)
    ElNotification.success({ title: '已拒绝', message: `「${rejectingCompany.value.name}」入驻申请已拒绝` })
    showRejectModal.value = false
    loadCompanies()
  } catch (e) {
    console.error('企业审核失败', e)
    ElNotification.error({ title: '操作失败', message: '企业审核失败，请稍后重试' })
  }
}

async function freezeCompany(c) {
  try {
    await ElMessageBox.confirm(`确认冻结「${c.name}」吗？冻结后该企业将无法继续招聘。`, '冻结企业', {
      confirmButtonText: '确认冻结',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch { return }
  try {
    await updateCompanyStatus(c.id, 0)
    ElNotification.success({ title: '已冻结', message: `「${c.name}」已被冻结` })
    loadCompanies()
  } catch (e) {
    console.error('企业冻结失败', e)
    ElNotification.error({ title: '操作失败', message: '企业冻结失败，请稍后重试' })
  }
}

async function unfreezeCompany(c) {
  try {
    await updateCompanyStatus(c.id, 1)
    ElNotification.success({ title: '已解冻', message: `「${c.name}」已恢复正常` })
    loadCompanies()
  } catch (e) {
    console.error('企业解冻失败', e)
    ElNotification.error({ title: '操作失败', message: '企业解冻失败，请稍后重试' })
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

/* 表单字段 */
.form-field { display: flex; flex-direction: column; gap: 4px; }
.form-label {
  font-size: 11px;
  font-weight: 500;
  color: var(--text-mute);
  text-transform: uppercase;
  letter-spacing: .03em;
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

/* 营业执照占位 */
.license-placeholder {
  border: 1px dashed var(--line);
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
