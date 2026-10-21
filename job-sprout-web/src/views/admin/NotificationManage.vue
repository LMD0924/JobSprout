<template>
  <div class="notification-manage-page min-h-screen">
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
        { label: '消息通知', to: '/admin/notifications' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">消息通知</h1>
        <p class="text-lg" style="color:var(--text-soft)">发布系统公告，管理推送模板与消息记录</p>
      </section>

      <!-- 统计卡 -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
        <div v-for="s in statCards" :key="s.label" class="stat-card glass-card p-5">
          <div class="flex items-center justify-between mb-3">
            <div class="w-10 h-10 rounded-xl flex items-center justify-center" :style="{ background: 'color-mix(in srgb,' + s.color + ' 14%,transparent)', color: s.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
            </div>
            <span class="trend" :class="s.trend >= 0 ? 'up' : 'down'">
              <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
                <path v-if="s.trend >= 0" d="m6 17 11-11M11 6h6v6" />
                <path v-else d="m6 7 11 11M17 12V6h-6" />
              </svg>
              {{ Math.abs(s.trend) }}%
            </span>
          </div>
          <div class="text-3xl font-black">{{ s.value }}</div>
          <div class="text-sm mt-1" style="color:var(--text-mute)">{{ s.label }}</div>
        </div>
      </div>

      <!-- 主 tabs -->
      <div class="main-tabs glass-card p-2 mb-5">
        <button
          v-for="t in mainTabs"
          :key="t.value"
          class="main-tab"
          :class="{ active: activeTab === t.value }"
          @click="activeTab = t.value"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="t.icon"></svg>
          {{ t.label }}
        </button>
      </div>

      <!-- ===== Tab 1: 发布公告 ===== -->
      <div v-show="activeTab === 'publish'" class="grid lg:grid-cols-5 gap-5">
        <!-- 表单 -->
        <div class="glass-card p-6 lg:col-span-3">
          <h3 class="font-bold mb-5 flex items-center gap-2">
            <span class="w-1.5 h-5 rounded-full" style="background:var(--brand)"></span>
            公告内容
          </h3>
          <div class="flex flex-col gap-4">
            <div class="form-field">
              <label class="form-label">标题</label>
              <input class="form-input" v-model="notice.title" placeholder="请输入公告标题" maxlength="50" />
            </div>
            <div class="form-field">
              <label class="form-label">内容</label>
              <textarea class="form-input form-textarea" v-model="notice.content" rows="6" placeholder="请输入公告内容..." maxlength="500"></textarea>
              <div class="text-xs text-right" style="color:var(--text-mute)">{{ notice.content.length }} / 500</div>
            </div>
            <div class="grid md:grid-cols-2 gap-4">
              <div class="form-field">
                <label class="form-label">接收对象</label>
                <select class="form-input" v-model="notice.audience">
                  <option value="all">全部用户</option>
                  <option value="student">仅学生</option>
                  <option value="company">仅企业</option>
                </select>
              </div>
              <div class="form-field">
                <label class="form-label">类型</label>
                <select class="form-input" v-model="notice.type">
                  <option value="announce">公告</option>
                  <option value="activity">活动</option>
                  <option value="system">系统</option>
                </select>
              </div>
            </div>
            <div class="flex items-center justify-between p-3 rounded-xl" style="background:var(--bg-deep)">
              <div>
                <div class="text-sm font-semibold">置顶公告</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">显示在用户消息列表顶部</div>
              </div>
              <label class="switch-wrap">
                <input type="checkbox" v-model="notice.pinned" />
                <span class="switch-slider"></span>
              </label>
            </div>
            <div class="flex justify-end gap-3 mt-2">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="resetNotice">重置</button>
              <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-2" @click="publishNotice">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><line x1="22" x2="11" y1="2" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/></svg>
                发布公告
              </button>
            </div>
          </div>
        </div>

        <!-- 预览 -->
        <div class="glass-card p-6 lg:col-span-2">
          <h3 class="font-bold mb-5 flex items-center gap-2">
            <span class="w-1.5 h-5 rounded-full" style="background:var(--accent)"></span>
            实时预览
          </h3>
          <div class="preview-card">
            <div class="preview-header" :class="'type-' + notice.type">
              <div class="preview-type-tag">{{ typeLabel(notice.type) }}</div>
              <span v-if="notice.pinned" class="preview-pin">
                <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 17v5"/><path d="M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1Z"/></svg>
                置顶
              </span>
            </div>
            <div class="preview-body">
              <div class="preview-title">{{ notice.title || '请输入公告标题' }}</div>
              <div class="preview-content">{{ notice.content || '公告内容将在此处实时显示...' }}</div>
              <div class="preview-meta">
                <span class="preview-audience">{{ audienceLabel(notice.audience) }}</span>
                <span class="preview-time">{{ now }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- ===== Tab 2: 消息记录 ===== -->
      <div v-show="activeTab === 'records'">
        <!-- 筛选 -->
        <div class="filter-bar glass-card p-4 mb-4">
          <div class="flex flex-wrap items-center gap-3">
            <div class="search-input">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
              <input v-model="searchQuery" placeholder="搜索消息标题" class="flex-1 bg-transparent outline-none text-sm" />
            </div>
            <div class="filter-tabs">
              <button v-for="t in typeFilters" :key="t.value" class="filter-tab" :class="{ active: filterType === t.value }" @click="filterType = t.value">
                {{ t.label }}
                <span class="tab-count">{{ t.count }}</span>
              </button>
            </div>
          </div>
        </div>

        <!-- 表格 -->
        <div class="table-wrap glass-card overflow-hidden">
          <table class="admin-table">
            <thead>
              <tr>
                <th>标题</th>
                <th>类型</th>
                <th>接收对象</th>
                <th>发送时间</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="m in pagedMessages" :key="m.id">
                <td>
                  <div class="flex items-center gap-2">
                    <span v-if="m.pinned" class="pin-icon">
                      <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 17v5"/><path d="M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1Z"/></svg>
                    </span>
                    <div>
                      <div class="font-semibold text-sm">{{ m.title }}</div>
                      <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ truncate(m.content, 30) }}</div>
                    </div>
                  </div>
                </td>
                <td>
                  <span class="type-tag" :class="'type-' + m.type">{{ typeLabel(m.type) }}</span>
                </td>
                <td class="text-sm"><span class="type-tag">{{ audienceLabel(m.audience) }}</span></td>
                <td class="text-sm">{{ formatDateTime(m.sendTime) }}</td>
                <td>
                  <span class="status-tag" :class="m.status">
                    {{ statusLabel(m.status) }}
                  </span>
                </td>
                <td>
                  <div class="row-actions">
                    <button class="row-btn" title="查看详情" @click="viewMessage(m)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>
                    <button v-if="m.status === 'sent'" class="row-btn danger" title="撤回" @click="withdrawMessage(m)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/><path d="M3 3v5h5"/></svg>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <div v-if="filteredMessages.length === 0" class="empty-state">
            <div class="text-4xl mb-2">🔔</div>
            <p style="color:var(--text-mute)">没有匹配的消息记录</p>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-bar mt-4 flex items-center justify-between">
          <span class="text-sm" style="color:var(--text-mute)">共 {{ filteredMessages.length }} 条，每页 {{ pageSize }} 条</span>
          <div class="flex items-center gap-2">
            <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
            <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: p === currentPage }" @click="currentPage = p">{{ p }}</button>
            <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
          </div>
        </div>
      </div>

      <!-- ===== Tab 3: 推送模板 ===== -->
      <div v-show="activeTab === 'templates'">
        <div class="grid md:grid-cols-2 xl:grid-cols-3 gap-4">
          <div v-for="t in templates" :key="t.id" class="template-card glass-card p-5">
            <div class="flex items-start justify-between mb-4">
              <div class="flex items-center gap-3">
                <div class="template-icon" :style="{ background: 'color-mix(in srgb,' + t.color + ' 14%,transparent)', color: t.color }">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="t.icon"></svg>
                </div>
                <div>
                  <div class="font-bold text-sm">{{ t.name }}</div>
                  <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ t.code }}</div>
                </div>
              </div>
              <label class="switch-wrap">
                <input type="checkbox" v-model="t.enabled" @change="toggleTemplate(t)" />
                <span class="switch-slider"></span>
              </label>
            </div>
            <div class="template-content" v-if="editingId !== t.id">{{ t.content }}</div>
            <textarea v-else class="form-input form-textarea" v-model="t.content" rows="4"></textarea>
            <div class="flex items-center justify-between mt-4 pt-4 border-t" style="border-color:var(--line)">
              <div class="flex items-center gap-3 text-xs" style="color:var(--text-mute)">
                <span class="flex items-center gap-1">
                  <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 2 11 13"/><path d="M22 2 15 22 11 13 2 9 22 2Z"/></svg>
                  {{ t.sendCount }} 次发送
                </span>
                <span class="flex items-center gap-1">
                  <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 12h-4l-3 9L9 3l-3 9H2"/></svg>
                  {{ t.deliveryRate }}% 送达
                </span>
              </div>
              <div class="flex gap-2">
                <button v-if="editingId !== t.id" class="row-btn" title="编辑" @click="editingId = t.id">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14.5 2.5a2.83 2.83 0 0 1 4 4L7 18l-4 1 1-4Z"/><path d="m15 5 4 4"/></svg>
                </button>
                <button v-else class="row-btn approve" title="保存" @click="saveTemplate(t)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 消息详情弹窗 -->
      <transition name="modal">
        <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
          <div class="modal-card glass" style="max-width:560px">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">消息详情</h3>
              <button class="modal-close" @click="showDetailModal = false">&times;</button>
            </div>
            <div v-if="viewingMessage" class="flex flex-col gap-4">
              <div class="flex items-center gap-2">
                <span class="type-tag" :class="'type-' + viewingMessage.type">{{ typeLabel(viewingMessage.type) }}</span>
                <span class="status-tag" :class="viewingMessage.status">{{ statusLabel(viewingMessage.status) }}</span>
                <span v-if="viewingMessage.pinned" class="preview-pin">
                  <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 17v5"/><path d="M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1Z"/></svg>
                  置顶
                </span>
              </div>
              <div class="text-xl font-bold">{{ viewingMessage.title }}</div>
              <div class="text-sm leading-relaxed" style="color:var(--text-soft)">{{ viewingMessage.content }}</div>
              <div class="grid grid-cols-2 gap-3">
                <div class="detail-item"><span>接收对象</span><span>{{ audienceLabel(viewingMessage.audience) }}</span></div>
                <div class="detail-item"><span>覆盖人数</span><span>{{ viewingMessage.targetCount }}</span></div>
                <div class="detail-item"><span>发送时间</span><span>{{ formatDateTime(viewingMessage.sendTime) }}</span></div>
              </div>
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
import { getNotifications, createNotification, deleteNotification } from '@/api/admin'

useScrollAnimations()

const activeTab = ref('publish')
const mainTabs = [
  { label: '发布公告', value: 'publish', icon: '<path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="m18.5 2.5 3 3L12 15l-4 1 1-4Z"/>' },
  { label: '消息记录', value: 'records', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '推送模板', value: 'templates', icon: '<rect width="18" height="18" x="3" y="3" rx="2"/><path d="M3 9h18"/><path d="M9 21V9"/>' },
]

// 统计卡（基于真实通知数据计算）
const statCards = computed(() => {
  const all = messages.value
  const todayStr = new Date().toISOString().slice(0, 10)
  const today = all.filter(m => (m.sendTime || '').slice(0, 10) === todayStr).length
  const userCount = all.reduce((sum, m) => sum + Number(m.targetCount || 0), 0)
  return [
    { label: '通知总数', value: String(all.length), trend: 0, color: '#5B4BE0', icon: '<path d="M22 2 11 13"/><path d="M22 2 15 22 11 13 2 9 22 2Z"/>' },
    { label: '今日发送', value: String(today), trend: 0, color: '#22c55e', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
    { label: '累计发送人次', value: String(userCount), trend: 0, color: '#f59e0b', icon: '<path d="M6 2 3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4Z"/><path d="M3 6h18"/><path d="M16 10a4 4 0 0 1-8 0"/>' },
  ]
})

// 公告表单
const notice = ref({
  title: '',
  content: '',
  audience: 'all',
  type: 'announce',
  pinned: false,
})

const now = new Date().toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })

function typeLabel(t) {
  return {
    announce: '公告', activity: '活动', system: '系统',
    interview: '面试', job: '职位', application: '投递',
  }[t] || t
}
function audienceLabel(a) {
  return { all: '全部用户', student: '学生', company: '企业' }[a] || a
}
function statusLabel(s) {
  return { sent: '已发送', pending: '待发送', withdrawn: '已撤回' }[s] || s
}
function truncate(s, n) {
  if (!s) return ''
  return s.length > n ? s.slice(0, n) + '...' : s
}
function formatDateTime(d) {
  if (!d) return '—'
  return new Date(d).toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}
function deliveryColor(rate) {
  if (rate >= 95) return '#22c55e'
  if (rate >= 80) return '#f59e0b'
  return '#ef4444'
}

function resetNotice() {
  notice.value = { title: '', content: '', audience: 'all', type: 'announce', pinned: false }
}

async function publishNotice() {
  if (!notice.value.title.trim()) {
    ElNotification.warning({ title: '提示', message: '请输入公告标题' })
    return
  }
  if (!notice.value.content.trim()) {
    ElNotification.warning({ title: '提示', message: '请输入公告内容' })
    return
  }
  try {
    await createNotification({
      title: notice.value.title.trim(),
      content: notice.value.content.trim(),
      type: notice.value.type,
      audience: notice.value.audience,
      targetAll: notice.value.audience === 'all',
    })
    ElNotification.success({ title: '发布成功', message: `公告「${notice.value.title}」已发布` })
    resetNotice()
    activeTab.value = 'records'
    loadMessages()
  } catch (e) {
    console.error('公告发布失败', e)
    ElNotification.error({ title: '发布失败', message: '公告发布失败，请稍后重试' })
  }
}

// 消息记录
const searchQuery = ref('')
const filterType = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(8)

// 通知数据：从后端真实接口拉取
const messages = ref([])
const loading = ref(false)

function normalizeMsg(a) {
  return {
    id: a.id,
    targetCount: Number(a.targetCount || 0),
    title: a.title,
    content: a.content || '',
    type: a.type || 'system',
    audience: a.audience,
    sendTime: a.createTime,
    status: Number(a.status) === 0 ? 'withdrawn' : 'sent',
    deliveryRate: 100,
    sentCount: 1,
    pinned: false,
  }
}

async function loadMessages() {
  loading.value = true
  try {
    const res = await getNotifications({ page: 1, size: 1000 })
    const d = res.data
    const list = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    messages.value = list.map(normalizeMsg)
  } catch (e) {
    console.error('通知列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '通知列表加载失败' })
  } finally {
    loading.value = false
  }
}

onMounted(loadMessages)


watch([searchQuery, filterType, filterStatus], () => { currentPage.value = 1 })

const TYPE_META = [
  { value: 'announce', label: '公告' },
  { value: 'activity', label: '活动' },
  { value: 'system', label: '系统' },
  { value: 'interview', label: '面试' },
  { value: 'job', label: '职位' },
  { value: 'application', label: '投递' },
]
const typeFilters = computed(() => {
  const tabs = [{ label: '全部', value: '', count: messages.value.length }]
  TYPE_META.forEach(t => {
    tabs.push({ label: t.label, value: t.value, count: messages.value.filter(m => m.type === t.value).length })
  })
  return tabs
})

const filteredMessages = computed(() => {
  let result = [...messages.value]
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(m => m.title.toLowerCase().includes(q))
  }
  if (filterType.value) result = result.filter(m => m.type === filterType.value)
  if (filterStatus.value) result = result.filter(m => m.status === filterStatus.value)
  return result.sort((a, b) => new Date(b.sendTime) - new Date(a.sendTime))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredMessages.value.length / pageSize.value)))
const pagedMessages = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredMessages.value.slice(start, start + pageSize.value)
})

const showDetailModal = ref(false)
const viewingMessage = ref(null)

function viewMessage(m) {
  viewingMessage.value = m
  showDetailModal.value = true
}

async function withdrawMessage(m) {
  try {
    await confirmDialog(`确定要撤回消息「${m.title}」吗？撤回后用户将看不到该消息。`, '撤回确认',
      { confirmButtonText: '确认撤回', cancelButtonText: '取消', type: 'warning' })
  } catch { return }
  try {
    await deleteNotification(m.id)
    ElNotification.success({ title: '已撤回', message: `消息「${m.title}」已撤回` })
    loadMessages()
  } catch (e) {
    console.error('消息撤回失败', e)
    ElNotification.error({ title: '操作失败', message: '消息撤回失败，请稍后重试' })
  }
}


// 推送模板
const editingId = ref(null)
const templates = ref([
  { id: 1, name: '面试提醒', code: 'TPL_INTERVIEW', content: '您有一场面试即将开始：{{company}} - {{position}} 职位，时间：{{time}}，请提前做好准备。', enabled: true, color: '#5B4BE0', icon: '<path d="M10 2v2"/><path d="M14 2v2"/><path d="M16 8a4 4 0 0 0-8 0"/><path d="M2 12h20"/><path d="M18 12a6 6 0 0 1-12 0"/><path d="m9 20 3-3 3 3"/>', sendCount: 1820, deliveryRate: 98 },
  { id: 2, name: '投递状态变更', code: 'TPL_APPLICATION', content: '您的投递状态已更新：{{company}} - {{position}}，当前状态：{{status}}，请及时关注。', enabled: true, color: '#06b6d4', icon: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>', sendCount: 8240, deliveryRate: 96 },
  { id: 3, name: '活动通知', code: 'TPL_ACTIVITY', content: '新活动上线：{{activity}}，时间：{{time}}，快来参与，精彩不容错过！', enabled: true, color: '#f59e0b', icon: '<path d="M8 2v4"/><path d="M16 2v4"/><rect width="18" height="18" x="3" y="4" rx="2"/><path d="M3 10h18"/>', sendCount: 3250, deliveryRate: 92 },
  { id: 4, name: '职位推荐', code: 'TPL_RECOMMEND', content: '根据您的偏好，发现 {{count}} 个新职位推荐您查看，可能正是您心仪的机会。', enabled: false, color: '#ec4899', icon: '<path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/>', sendCount: 5860, deliveryRate: 89 },
  { id: 5, name: '系统公告', code: 'TPL_SYSTEM', content: '系统通知：{{content}}。如有疑问请联系客服，感谢您的理解与支持。', enabled: true, color: '#22c55e', icon: '<path d="M12 8v4"/><path d="M12 16h.01"/><rect width="18" height="18" x="3" y="3" rx="2"/>', sendCount: 12486, deliveryRate: 99 },
])

function toggleTemplate(t) {
  ElNotification.success({
    title: '操作成功',
    message: `模板「${t.name}」已${t.enabled ? '启用' : '禁用'}`,
  })
}

function saveTemplate(t) {
  editingId.value = null
  ElNotification.success({ title: '保存成功', message: `模板「${t.name}」内容已更新` })
}
</script>

<style scoped>
/* 统计卡 */
.stat-card { transition: transform .3s; }
.stat-card:hover { transform: translateY(-3px); }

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

/* 主 tabs */
.main-tabs {
  display: flex;
  gap: 4px;
}
.main-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: 14px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .25s cubic-bezier(.16,1,.3,1);
}
.main-tab:hover {
  color: var(--brand);
}
.main-tab.active {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
  box-shadow: 0 1px 4px rgba(0,0,0,.04);
}
html.dark .main-tab.active {
  background: color-mix(in srgb, var(--brand) 22%, transparent);
  color: #fff;
}

/* 表单字段 */
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-soft);
}
.form-input {
  padding: 10px 14px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid transparent;
  outline: none;
  font-size: 14px;
  color: var(--text);
  transition: border-color .15s;
  font-family: inherit;
  width: 100%;
  box-sizing: border-box;
}
.form-input:focus { border-color: var(--brand); }
.form-textarea {
  resize: vertical;
  line-height: 1.6;
}

/* 开关 */
.switch-wrap {
  position: relative;
  display: inline-block;
  width: 42px;
  height: 24px;
  flex-shrink: 0;
  cursor: pointer;
}
.switch-wrap input { opacity: 0; width: 0; height: 0; }
.switch-slider {
  position: absolute;
  inset: 0;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  border-radius: 999px;
  transition: all .3s cubic-bezier(.16,1,.3,1);
}
.switch-slider::before {
  content: '';
  position: absolute;
  top: 2px;
  left: 2px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--text-mute);
  transition: all .3s cubic-bezier(.16,1,.3,1);
}
.switch-wrap input:checked + .switch-slider {
  background: color-mix(in srgb, var(--brand) 22%, transparent);
  border-color: color-mix(in srgb, var(--brand) 40%, transparent);
}
.switch-wrap input:checked + .switch-slider::before {
  transform: translateX(18px);
  background: var(--brand);
}

/* 预览卡片 */
.preview-card {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid var(--glass-border);
  background: var(--card-soft);
}
.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: var(--bg-deep);
}
.preview-type-tag {
  font-size: 11px;
  font-weight: 700;
  padding: 2px 10px;
  border-radius: 999px;
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
}
.preview-header.type-announce .preview-type-tag { background: color-mix(in srgb, #5B4BE0 12%, transparent); color: #5B4BE0; }
.preview-header.type-activity .preview-type-tag { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.preview-header.type-system .preview-type-tag { background: color-mix(in srgb, #06b6d4 12%, transparent); color: #06b6d4; }

.preview-pin {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  font-weight: 600;
  color: #ef4444;
}
.preview-body { padding: 16px; }
.preview-title {
  font-size: 16px;
  font-weight: 800;
  margin-bottom: 8px;
}
.preview-content {
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-soft);
  margin-bottom: 12px;
  white-space: pre-wrap;
}
.preview-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 11px;
  color: var(--text-mute);
}
.preview-audience {
  padding: 2px 8px;
  border-radius: 6px;
  background: var(--bg-deep);
}

/* 类型标签 */
.type-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.type-tag.type-announce { background: color-mix(in srgb, #5B4BE0 12%, transparent); color: #5B4BE0; }
.type-tag.type-activity { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.type-tag.type-system { background: color-mix(in srgb, #06b6d4 12%, transparent); color: #06b6d4; }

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

/* 置顶图标 */
.pin-icon {
  display: inline-flex;
  color: #ef4444;
  flex-shrink: 0;
}

/* 送达率 */
.delivery-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 120px;
}
.delivery-bar {
  flex: 1;
  height: 6px;
  border-radius: 3px;
  background: var(--bg-deep);
  overflow: hidden;
}
.delivery-fill {
  height: 100%;
  border-radius: 3px;
  transition: width .8s cubic-bezier(.16,1,.3,1);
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
.status-tag.sent { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.status-tag.sent::before { background: #22c55e; }
.status-tag.pending { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.status-tag.pending::before { background: #f59e0b; }
.status-tag.withdrawn { background: var(--bg-deep); color: var(--text-mute); }
.status-tag.withdrawn::before { background: var(--text-mute); }

/* 行操作按钮 */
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

/* 模板卡 */
.template-card { transition: transform .3s, border-color .3s; }
.template-card:hover { transform: translateY(-3px); }
.template-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.template-content {
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-soft);
  padding: 12px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  min-height: 80px;
}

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
