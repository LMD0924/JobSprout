<template>
  <div class="user-manage-page min-h-screen">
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
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">用户管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">管理学生、企业用户与管理员账号</p>
      </section>

      <div class="flex items-center justify-between mb-6">
      <div class="flex gap-3">
        <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-2" @click="showImportModal = true">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" x2="12" y1="3" y2="15"/></svg>
          批量导入
        </button>
        <button class="btn-brand px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-2" @click="openCreateModal()">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>
          新建用户
        </button>
      </div>
    </div>

    <!-- 统计条 -->
    <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-5">
      <div v-for="s in userStats" :key="s.label" class="stat-mini glass-card p-4">
        <div class="text-xs font-medium" style="color:var(--text-mute)">{{ s.label }}</div>
        <div class="text-2xl font-black mt-1" :style="{ color: s.color }">{{ s.value }}</div>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar glass-card p-4 mb-4">
      <div class="flex flex-wrap items-center gap-3">
        <!-- 搜索 -->
        <div class="search-input">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
          <input v-model="searchQuery" placeholder="搜索用户名 / 昵称 / 邮箱" class="flex-1 bg-transparent outline-none text-sm" />
        </div>
        <!-- 角色筛选 -->
        <div class="filter-tabs">
          <button v-for="r in roleFilters" :key="r.value" class="filter-tab" :class="{ active: filterRole === r.value }" @click="filterRole = r.value">
            {{ r.label }}
            <span class="tab-count">{{ r.count }}</span>
          </button>
        </div>
        <!-- 状态筛选 -->
        <select v-model="filterStatus" class="select-input">
          <option value="">全部状态</option>
          <option value="active">正常</option>
          <option value="disabled">已禁用</option>
        </select>
        <!-- 排序 -->
        <select v-model="sortBy" class="select-input">
          <option value="createTime">注册时间</option>
          <option value="username">用户名</option>
          <option value="applications">投递数</option>
        </select>
      </div>
    </div>

    <!-- 批量操作栏 -->
    <transition name="slide-down">
      <div v-if="selectedIds.length > 0" class="batch-bar glass-card px-4 py-3 mb-4 flex items-center gap-3">
        <span class="text-sm font-semibold">已选 {{ selectedIds.length }} 项</span>
        <div class="flex gap-2 ml-auto">
          <button class="batch-btn enable" @click="batchAction('enable')">批量启用</button>
          <button class="batch-btn disable" @click="batchAction('disable')">批量禁用</button>
          <button class="batch-btn delete" @click="batchAction('delete')">批量删除</button>
        </div>
        <button class="batch-close" @click="selectedIds = []">&times;</button>
      </div>
    </transition>

    <!-- 表格 -->
    <div class="table-wrap glass-card overflow-hidden">
      <table class="admin-table">
        <thead>
          <tr>
            <th class="col-check"><input type="checkbox" :checked="isAllSelected" @change="toggleSelectAll" /></th>
            <th>用户</th>
            <th>角色</th>
            <th>联系方式</th>
            <th>注册时间</th>
            <th>投递数</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in pagedUsers" :key="u.id">
            <td class="col-check"><input type="checkbox" :checked="selectedIds.includes(u.id)" @change="toggleSelect(u.id)" /></td>
            <td>
              <div class="user-cell">
                <div class="user-avatar" :style="{ background: roleColor(u.role) }">{{ u.username.charAt(0) }}</div>
                <div>
                  <div class="font-semibold text-sm">{{ u.nickname || u.username }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">@{{ u.username }}</div>
                </div>
              </div>
            </td>
            <td>
              <span class="role-tag" :class="'role-' + u.role">{{ roleLabel(u.role) }}</span>
            </td>
            <td>
              <div class="text-sm">{{ u.email || '—' }}</div>
              <div class="text-xs" style="color:var(--text-mute)">{{ u.phone || '—' }}</div>
            </td>
            <td class="text-sm">{{ formatDate(u.createTime) }}</td>
            <td class="font-bold">{{ u.applications || 0 }}</td>
            <td>
              <span class="status-tag" :class="u.status === 'active' ? 'active' : 'disabled'">
                {{ u.status === 'active' ? '正常' : '禁用' }}
              </span>
            </td>
            <td>
              <div class="row-actions">
                <button class="row-btn" title="查看" @click="viewUser(u)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                </button>
                <button class="row-btn" title="编辑" @click="openEditModal(u)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14.5 2.5a2.83 2.83 0 0 1 4 4L7 18l-4 1 1-4Z"/><path d="m15 5 4 4"/></svg>
                </button>
                <button v-if="u.status === 'active'" class="row-btn" title="禁用" @click="toggleStatus(u)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="4.93" x2="19.07" y1="4.93" y2="19.07"/></svg>
                </button>
                <button v-else class="row-btn" title="启用" @click="toggleStatus(u)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                </button>
                <button class="row-btn danger" title="删除" @click="deleteUser(u)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 空状态 -->
      <div v-if="filteredUsers.length === 0" class="empty-state">
        <div class="text-4xl mb-2">📋</div>
        <p style="color:var(--text-mute)">没有匹配的用户</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar mt-4 flex items-center justify-between">
      <span class="text-sm" style="color:var(--text-mute)">共 {{ filteredUsers.length }} 条，每页 {{ pageSize }} 条</span>
      <div class="flex items-center gap-2">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: p === currentPage }" @click="currentPage = p">{{ p }}</button>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>

    <!-- 新建/编辑用户弹窗 -->
    <transition name="modal">
      <div v-if="showEditModal" class="modal-overlay" @click.self="showEditModal = false">
        <div class="modal-card glass">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">{{ editingUser.id ? '编辑用户' : '新建用户' }}</h3>
            <button class="modal-close" @click="showEditModal = false">&times;</button>
          </div>
          <div class="grid md:grid-cols-2 gap-4">
            <div class="form-field">
              <label class="form-label">用户名</label>
              <input class="form-input" v-model="editingUser.username" :disabled="editingUser.id" placeholder="字母/数字" />
            </div>
            <div class="form-field">
              <label class="form-label">昵称</label>
              <input class="form-input" v-model="editingUser.nickname" placeholder="显示昵称" />
            </div>
            <div class="form-field">
              <label class="form-label">邮箱</label>
              <input class="form-input" v-model="editingUser.email" placeholder="user@example.com" />
            </div>
            <div class="form-field">
              <label class="form-label">手机号</label>
              <input class="form-input" v-model="editingUser.phone" placeholder="11 位手机号" />
            </div>
            <div class="form-field">
              <label class="form-label">角色</label>
              <select class="form-input" v-model="editingUser.role">
                <option value="student">学生</option>
                <option value="company">企业用户</option>
                <option value="admin">管理员</option>
              </select>
            </div>
            <div class="form-field" v-if="!editingUser.id">
              <label class="form-label">初始密码</label>
              <input class="form-input" type="password" v-model="editingUser.password" placeholder="至少 6 位" />
            </div>
          </div>
          <div class="flex justify-end gap-3 mt-5">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showEditModal = false">取消</button>
            <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveUser">{{ editingUser.id ? '保存' : '创建' }}</button>
          </div>
        </div>
      </div>
    </transition>

    <!-- 用户详情弹窗 -->
    <transition name="modal">
      <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
        <div class="modal-card glass" style="max-width:560px">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">用户详情</h3>
            <button class="modal-close" @click="showDetailModal = false">&times;</button>
          </div>
          <div v-if="viewingUser" class="flex flex-col gap-4">
            <div class="flex items-center gap-4">
              <div class="user-avatar lg" :style="{ background: roleColor(viewingUser.role) }">{{ viewingUser.username.charAt(0) }}</div>
              <div>
                <div class="text-xl font-bold">{{ viewingUser.nickname || viewingUser.username }}</div>
                <div class="text-sm" style="color:var(--text-mute)">@{{ viewingUser.username }}</div>
                <span class="role-tag mt-1" :class="'role-' + viewingUser.role">{{ roleLabel(viewingUser.role) }}</span>
              </div>
            </div>
            <div class="grid grid-cols-2 gap-3">
              <div class="detail-item"><span>邮箱</span><span>{{ viewingUser.email || '—' }}</span></div>
              <div class="detail-item"><span>手机</span><span>{{ viewingUser.phone || '—' }}</span></div>
              <div class="detail-item"><span>注册时间</span><span>{{ formatDate(viewingUser.createTime) }}</span></div>
              <div class="detail-item"><span>投递数</span><span>{{ viewingUser.applications || 0 }}</span></div>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- 批量导入弹窗 -->
    <transition name="modal">
      <div v-if="showImportModal" class="modal-overlay" @click.self="showImportModal = false">
        <div class="modal-card glass" style="max-width:480px">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">批量导入学生</h3>
            <button class="modal-close" @click="showImportModal = false">&times;</button>
          </div>
          <div class="import-zone" @click="$refs.importFile.click()" @dragover.prevent="importDrag = true" @dragleave.prevent="importDrag = false" :class="{ drag: importDrag }">
            <svg class="w-10 h-10" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" x2="12" y1="3" y2="15"/></svg>
            <p class="text-sm mt-2 font-medium">点击或拖拽 Excel 文件到此处</p>
            <p class="text-xs mt-1" style="color:var(--text-mute)">支持 .xlsx / .csv 格式</p>
            <input ref="importFile" type="file" accept=".xlsx,.csv" class="hidden" @change="handleImport" />
          </div>
          <div class="flex justify-between mt-4">
            <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold">下载模板</button>
            <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="showImportModal = false">确认导入</button>
          </div>
        </div>
      </div>
    </transition>
    </div>
  </div>
</template>

<script setup>
import { confirmDialog } from '@/utils/dialog'
import { ref, computed, onMounted, watch } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getUsers, updateUserStatus, deleteUser as deleteUserApi } from '@/api/admin'

useScrollAnimations()

const loading = ref(false)

const searchQuery = ref('')
const filterRole = ref('')
const filterStatus = ref('')
const sortBy = ref('createTime')
const currentPage = ref(1)
const pageSize = ref(10)
const selectedIds = ref([])

const showEditModal = ref(false)
const showDetailModal = ref(false)
const showImportModal = ref(false)
const importDrag = ref(false)
const editingUser = ref({})
const viewingUser = ref(null)

// 用户数据：从后端 getUsers 拉取
const users = ref([])

// 后端 role 为大写 STUDENT/COMPANY/ADMIN，status 为 1=正常 / 0=禁用
function normalizeUser(u) {
  return {
    ...u,
    username: u.username || '',
    role: String(u.role || '').toLowerCase(),
    status: Number(u.status) === 0 ? 'disabled' : 'active',
    applications: u.applications || 0,
  }
}

async function loadUsers() {
  loading.value = true
  try {
    // 页面本地筛选需要完整数据，按服务端分页读取，避免 maxLimit 截断。
    const list = []
    let page = 1
    while (true) {
      const { data } = await getUsers({ page, size: 100 })
      const records = Array.isArray(data) ? data : (data?.records || [])
      list.push(...records)
      if (Array.isArray(data) || !records.length || list.length >= Number(data?.total || 0)) break
      page++
    }
    users.value = list.map(normalizeUser)
  } catch (e) {
    console.error('用户列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '用户列表加载失败' })
  } finally {
    loading.value = false
  }
}

onMounted(loadUsers)
watch([searchQuery, filterRole, filterStatus, sortBy], () => { currentPage.value = 1 })

const userStats = computed(() => [
  { label: '总用户', value: users.value.length, color: 'var(--brand)' },
  { label: '学生', value: users.value.filter(u => u.role === 'student').length, color: 'var(--accent)' },
  { label: '企业用户', value: users.value.filter(u => u.role === 'company').length, color: '#f59e0b' },
  { label: '已禁用', value: users.value.filter(u => u.status === 'disabled').length, color: '#ef4444' },
])

const roleFilters = computed(() => [
  { label: '全部', value: '', count: users.value.length },
  { label: '学生', value: 'student', count: users.value.filter(u => u.role === 'student').length },
  { label: '企业', value: 'company', count: users.value.filter(u => u.role === 'company').length },
  { label: '管理员', value: 'admin', count: users.value.filter(u => u.role === 'admin').length },
])

const filteredUsers = computed(() => {
  let result = [...users.value]
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(u =>
      u.username.toLowerCase().includes(q) ||
      (u.nickname || '').toLowerCase().includes(q) ||
      (u.email || '').toLowerCase().includes(q)
    )
  }
  if (filterRole.value) result = result.filter(u => u.role === filterRole.value)
  if (filterStatus.value) result = result.filter(u => u.status === filterStatus.value)
  if (sortBy.value === 'username') result.sort((a, b) => a.username.localeCompare(b.username))
  if (sortBy.value === 'applications') result.sort((a, b) => (b.applications || 0) - (a.applications || 0))
  if (sortBy.value === 'createTime') result.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  return result
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredUsers.value.length / pageSize.value)))
const pagedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredUsers.value.slice(start, start + pageSize.value)
})

const isAllSelected = computed(() =>
  pagedUsers.value.length > 0 && pagedUsers.value.every(u => selectedIds.value.includes(u.id))
)

function toggleSelectAll() {
  const ids = pagedUsers.value.map(u => u.id)
  if (isAllSelected.value) {
    selectedIds.value = selectedIds.value.filter(id => !ids.includes(id))
  } else {
    selectedIds.value = [...new Set([...selectedIds.value, ...ids])]
  }
}

function toggleSelect(id) {
  if (selectedIds.value.includes(id)) {
    selectedIds.value = selectedIds.value.filter(i => i !== id)
  } else {
    selectedIds.value.push(id)
  }
}

function roleLabel(r) {
  if (r === 'admin') return '管理员'
  if (r === 'company') return '企业'
  return '学生'
}

function roleColor(r) {
  if (r === 'admin') return '#f59e0b'
  if (r === 'company') return '#06b6d4'
  return '#5B4BE0'
}

function formatDate(d) {
  if (!d) return '—'
  return new Date(d).toLocaleDateString('zh-CN')
}

function openCreateModal() {
  editingUser.value = { role: 'student', status: 'active' }
  showEditModal.value = true
}

function openEditModal(u) {
  editingUser.value = { ...u }
  showEditModal.value = true
}

function saveUser() {
  // 账号通过注册流程创建，用户资料在个人中心维护；后台仅提供启用/禁用/删除
  showEditModal.value = false
  ElNotification.info({ title: '提示', message: '新增账号请通过注册页创建，用户资料请在个人中心维护' })
}

function viewUser(u) {
  viewingUser.value = u
  showDetailModal.value = true
}

async function toggleStatus(u) {
  const nextStatus = u.status === 'active' ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  try {
    await updateUserStatus(u.id, nextStatus)
    ElNotification.success({ title: '操作成功', message: `用户 ${u.username} 已${actionText}` })
    loadUsers()
  } catch (e) {
    console.error('用户状态更新失败', e)
    ElNotification.error({ title: '操作失败', message: `用户${actionText}失败，请稍后重试` })
  }
}

async function deleteUser(u) {
  try {
    await confirmDialog(`确认删除用户「${u.nickname || u.username}」吗？此操作不可恢复。`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    await deleteUserApi(u.id)
    ElNotification.success({ title: '删除成功', message: '用户已删除' })
    selectedIds.value = selectedIds.value.filter(id => id !== u.id)
    loadUsers()
  } catch (e) {
    console.error('用户删除失败', e)
    ElNotification.error({ title: '操作失败', message: '用户删除失败，请稍后重试' })
  }
}

async function batchAction(action) {
  const count = selectedIds.value.length
  if (!count) {
    ElNotification.warning({ title: '请先选择用户' })
    return
  }
  const actionText = { enable: '启用', disable: '禁用', delete: '删除' }[action]
  try {
    if (action === 'delete') {
      await Promise.all(selectedIds.value.map(id => deleteUserApi(id)))
    } else {
      const status = action === 'enable' ? 1 : 0
      await Promise.all(selectedIds.value.map(id => updateUserStatus(id, status)))
    }
    ElNotification.success({ title: '批量操作', message: `已${actionText} ${count} 个用户` })
    selectedIds.value = []
    loadUsers()
  } catch (e) {
    console.error('批量操作失败', e)
    ElNotification.error({ title: '操作失败', message: `批量${actionText}失败，请稍后重试` })
  }
}

function handleImport(e) {
  const file = e.target.files[0]
  if (file) {
    ElNotification.success({ title: '导入成功', message: `已导入文件：${file.name}` })
    showImportModal.value = false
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

/* 批量操作栏 */
.batch-bar {
  display: flex;
  align-items: center;
}
.batch-btn {
  padding: 6px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all .15s;
}
.batch-btn.enable { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.batch-btn.disable { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.batch-btn.delete { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.batch-btn:hover { filter: brightness(1.1); }
.batch-close {
  font-size: 20px;
  color: var(--text-mute);
  cursor: pointer;
  margin-left: 8px;
}

/* 表格 */
.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.admin-table thead {
  background: var(--bg-deep);
}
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
.admin-table tbody tr {
  transition: background .15s;
}
.admin-table tbody tr:hover {
  background: color-mix(in srgb, var(--brand) 4%, transparent);
}
.col-check {
  width: 44px;
  text-align: center;
}

/* 用户单元格 */
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.user-avatar.lg {
  width: 56px;
  height: 56px;
  font-size: 22px;
  border-radius: 16px;
}

/* 角色标签 */
.role-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.role-student { background: color-mix(in srgb, #5B4BE0 12%, transparent); color: #5B4BE0; }
.role-company { background: color-mix(in srgb, #06b6d4 12%, transparent); color: #06b6d4; }
.role-admin { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }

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
.status-tag.active { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.status-tag.active::before { background: #22c55e; }
.status-tag.disabled { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.status-tag.disabled::before { background: #ef4444; }

/* 行操作按钮 */
.row-actions {
  display: flex;
  gap: 4px;
}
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
.row-btn:hover {
  background: var(--bg-deep);
  color: var(--brand);
}
.row-btn.danger:hover {
  background: color-mix(in srgb, #ef4444 12%, transparent);
  color: #ef4444;
}

/* 空状态 */
.empty-state {
  padding: 48px 0;
  text-align: center;
}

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
.page-btn:hover:not(:disabled) {
  color: var(--brand);
}
.page-btn.active {
  background: var(--brand);
  color: #fff;
}
.page-btn:disabled {
  opacity: .4;
  cursor: not-allowed;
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
}
.modal-close {
  font-size: 24px;
  color: var(--text-mute);
  cursor: pointer;
}
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-soft);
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
}
.form-input:focus { border-color: var(--brand); }
.form-input:disabled { opacity: .5; }

/* 详情项 */
.detail-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
}
.detail-item span:first-child {
  font-size: 11px;
  color: var(--text-mute);
}
.detail-item span:last-child {
  font-size: 14px;
  font-weight: 600;
}

/* 导入区 */
.import-zone {
  border: 2px dashed var(--card-border);
  border-radius: 16px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all .2s;
  color: var(--text-mute);
}
.import-zone:hover,
.import-zone.drag {
  border-color: var(--brand);
  background: color-mix(in srgb, var(--brand) 4%, transparent);
}

/* 动画 */
.slide-down-enter-active,
.slide-down-leave-active { transition: all .25s; }
.slide-down-enter-from,
.slide-down-leave-to { opacity: 0; transform: translateY(-10px); }

.modal-enter-active,
.modal-leave-active { transition: opacity .25s; }
.modal-enter-from,
.modal-leave-to { opacity: 0; }
.modal-enter-active .modal-card,
.modal-leave-active .modal-card { transition: transform .25s; }
.modal-enter-from .modal-card,
.modal-leave-to .modal-card { transform: scale(.95); }
</style>
