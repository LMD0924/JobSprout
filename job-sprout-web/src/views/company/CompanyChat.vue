<template>
  <div class="company-chat-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="发布职位" action-to="/company/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '工作台', to: '/company/dashboard' },
        { label: '职位管理', to: '/company/jobs' },
        { label: '在线沟通', to: '/company/chat' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-6">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 企业中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">在线沟通</h1>
        <p class="text-lg" style="color:var(--text-soft)">与求职者实时沟通，发送面试邀请与模板消息</p>
      </section>

      <!-- 聊天主体 -->
      <div class="chat-layout reveal glass-card p-0 overflow-hidden">
        <!-- ============ 左侧：会话列表 ============ -->
        <aside class="chat-sidebar">
          <div class="sidebar-header">
            <div>
              <h3 class="text-lg font-bold">沟通</h3>
              <p class="text-xs" style="color:var(--text-mute)">{{ candidates.length }} 位候选人 · {{ unreadTotal }} 未读</p>
            </div>
          </div>

          <div class="sidebar-search">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:var(--text-mute)"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input v-model="search" class="sidebar-search-input" placeholder="搜索候选人或职位" />
          </div>

          <div class="filter-tabs">
            <button
              v-for="t in filterTabs"
              :key="t.value"
              class="filter-tab"
              :class="{ active: filterTab === t.value }"
              @click="filterTab = t.value"
            >{{ t.label }}</button>
          </div>

          <div class="contact-list">
            <div v-for="group in groupedContacts" :key="group.jobTitle" class="contact-group">
              <button class="group-header" @click="toggleGroup(group.jobTitle)">
                <svg class="w-3 h-3 chevron" :class="{ collapsed: collapsedGroups[group.jobTitle] }" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m6 9 6 6 6-6"/></svg>
                <span class="group-title truncate">{{ group.jobTitle }}</span>
                <span class="group-count">{{ group.items.length }}</span>
              </button>
              <div v-show="!collapsedGroups[group.jobTitle]" class="group-items">
                <button
                  v-for="c in group.items"
                  :key="c.id"
                  class="contact-item"
                  :class="{ active: activeId === c.id, unread: c.unread }"
                  @click="selectContact(c)"
                >
                  <div class="contact-avatar" :style="{ background: c.avatar }">
                    {{ c.name.charAt(0) }}
                    <span v-if="c.unread" class="unread-dot">{{ c.unread }}</span>
                  </div>
                  <div class="flex-1 min-w-0 text-left">
                    <div class="flex items-center justify-between gap-2">
                      <span class="font-semibold text-sm truncate">{{ c.name }}</span>
                      <span class="text-[11px]" style="color:var(--text-mute)">{{ c.time }}</span>
                    </div>
                    <div class="text-xs truncate mt-0.5" style="color:var(--text-mute)">{{ c.preview }}</div>
                  </div>
                </button>
              </div>
            </div>
            <div v-if="!groupedContacts.length" class="empty-hint">没有匹配的候选人</div>
          </div>
        </aside>

        <!-- ============ 中间：消息区 ============ -->
        <main class="chat-main">
          <template v-if="activeContact">
            <!-- 聊天头 -->
            <div class="chat-header">
              <div class="flex items-center gap-3">
                <div class="contact-avatar w-9 h-9 text-sm" :style="{ background: activeContact.avatar }">
                  {{ activeContact.name.charAt(0) }}
                </div>
                <div>
                  <div class="font-bold flex items-center gap-2">
                    {{ activeContact.name }}
                    <span v-if="activeContact.online" class="online-dot"></span>
                  </div>
                  <div class="text-xs" style="color:var(--text-mute)">
                    {{ activeContact.online ? '在线' : '离线' }} · {{ activeContact.jobTitle }}
                  </div>
                </div>
              </div>
              <el-tag :type="statusTagType(activeContact.status)" effect="light" size="small">{{ activeContact.status }}</el-tag>
            </div>

            <!-- 消息流 -->
            <div ref="msgBox" class="msg-list">
              <div v-for="(msg, i) in currentMessages" :key="i" class="msg-row" :class="{ me: msg.me }">
                <div class="msg-avatar" :style="{ background: msg.me ? 'var(--brand)' : activeContact.avatar }">
                  {{ msg.me ? '我' : activeContact.name.charAt(0) }}
                </div>
                <div class="msg-bubble" :class="{ me: msg.me }">
                  <!-- 文本 -->
                  <div v-if="msg.type === 'text'" class="msg-text">{{ msg.content }}</div>
                  <!-- 图片 -->
                  <div v-else-if="msg.type === 'image'" class="msg-image">
                    <img :src="imageUrl(msg.content)" alt="图片" />
                  </div>
                  <!-- 文件 -->
                  <div v-else-if="msg.type === 'file'" class="msg-file">
                    <div class="msg-file-icon">PDF</div>
                    <div class="flex-1 min-w-0">
                      <div class="text-sm font-semibold truncate">{{ msg.content }}</div>
                      <div class="text-xs" style="color:var(--text-mute)">{{ msg.fileSize || '文件附件' }}</div>
                    </div>
                    <button class="btn-ghost px-3 py-1 rounded-lg text-xs font-semibold" @click="notifyDownload(msg.content)">下载</button>
                  </div>
                  <!-- 面试邀请卡片 -->
                  <div v-else-if="msg.type === 'interview-card'" class="interview-card">
                    <div class="iv-card-header">
                      <div class="iv-card-icon">
                        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>
                      </div>
                      <div class="flex-1 min-w-0">
                        <div class="iv-card-title">面试邀请</div>
                        <div class="iv-card-sub" style="color:var(--text-mute)">请候选人确认是否参加</div>
                      </div>
                      <span class="iv-status" :class="msg.status">{{ ivStatusText(msg.status) }}</span>
                    </div>
                    <div class="iv-card-body">
                      <div class="iv-row"><span>时间</span><b>{{ msg.content.time }}</b></div>
                      <div class="iv-row"><span>地点</span><b>{{ msg.content.place }}</b></div>
                      <div class="iv-row"><span>面试官</span><b>{{ msg.content.interviewer }}</b></div>
                      <div v-if="msg.content.remark" class="iv-row"><span>备注</span><b>{{ msg.content.remark }}</b></div>
                    </div>
                    <div v-if="msg.status === 'pending'" class="iv-card-actions">
                      <button class="btn-ghost iv-btn" @click="respondInterview(i, 'rejected')">拒绝</button>
                      <button class="btn-brand iv-btn" @click="respondInterview(i, 'accepted')">接受</button>
                    </div>
                  </div>
                  <div class="msg-time">{{ msg.time }}</div>
                </div>
              </div>
            </div>

            <!-- 输入区 -->
            <div class="chat-input-area">
              <div class="chat-input-tools">
                <ImageUpload label="发送图片" :hint="false" :context="activeId" :disabled="imageSending" @uploaded="sendImage" />
                <button class="chat-icon-btn" title="附件" @click="sendFile">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48"/></svg>
                </button>
                <button class="chat-icon-btn" title="发送面试邀请" @click="openInterviewDialog">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/><path d="m9 16 2 2 4-4"/></svg>
                </button>
                <div class="quick-reply-wrap">
                  <button class="chat-icon-btn" title="快捷回复" @click="showQuickReply = !showQuickReply">
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
                  </button>
                  <transition name="dropdown">
                    <div v-if="showQuickReply" class="quick-reply-panel glass">
                      <div class="qr-panel-title">快捷回复模板</div>
                      <div
                        v-for="(t, idx) in quickReplies"
                        :key="idx"
                        class="quick-reply-item"
                        @click="insertQuickReply(t)"
                      >{{ t }}</div>
                    </div>
                  </transition>
                </div>
              </div>
              <div class="chat-input-row">
                <textarea
                  v-model="draft"
                  class="chat-input"
                  rows="1"
                  placeholder="输入消息，Enter 发送，Shift+Enter 换行"
                  @keydown.enter.prevent="send"
                  @input="autoGrow"
                  ref="textareaRef"
                ></textarea>
                <button class="magnetic btn-brand chat-send-btn" :disabled="!draft.trim()" @click="send">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m22 2-7 20-4-9-9-4Z"/><path d="M22 2 11 13"/></svg>
                  发送
                </button>
              </div>
            </div>
          </template>

          <div v-else class="chat-empty">
            <div class="chat-empty-icon">
              <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
            </div>
            <h3 class="text-xl font-bold mt-4">选择候选人开始沟通</h3>
            <p class="text-sm mt-2" style="color:var(--text-mute)">从左侧选择一位候选人即可开始聊天</p>
          </div>
        </main>

        <!-- ============ 右侧：候选人信息面板 ============ -->
        <aside class="chat-info">
          <template v-if="activeContact">
            <div class="info-header">
              <div class="info-avatar" :style="{ background: activeContact.avatar }">{{ activeContact.name.charAt(0) }}</div>
              <div class="info-name">{{ activeContact.name }}</div>
              <el-tag :type="statusTagType(activeContact.status)" effect="light" size="small">{{ activeContact.status }}</el-tag>
            </div>

            <div class="info-section">
              <div class="info-label">基本信息</div>
              <div class="info-row"><span>学历</span><b>{{ activeContact.education }}</b></div>
              <div class="info-row"><span>毕业院校</span><b>{{ activeContact.school }}</b></div>
              <div class="info-row"><span>投递职位</span><b class="truncate">{{ activeContact.jobTitle }}</b></div>
              <div v-if="activeContact.exp != null" class="info-row"><span>工作年限</span><b>{{ activeContact.exp }} 年</b></div>
            </div>

            <div v-if="activeContact.match != null" class="info-section">
              <div class="info-label">匹配度</div>
              <div class="match-row">
                <div class="match-bar">
                  <div class="match-fill" :style="{ width: activeContact.match + '%' }"></div>
                </div>
                <div class="match-value" :style="{ color: matchColor(activeContact.match) }">{{ activeContact.match }}%</div>
              </div>
            </div>

            <div v-if="activeContact.resume" class="info-section">
              <div class="info-label">简历</div>
              <div class="resume-card">
                <div class="msg-file-icon">PDF</div>
                <div class="flex-1 min-w-0">
                  <div class="text-sm font-semibold truncate">{{ activeContact.resume }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">2.4MB</div>
                </div>
              </div>
              <div class="resume-actions">
                <button class="btn-ghost resume-btn" @click="notifyDownload(activeContact.resume)">查看</button>
                <button class="btn-brand resume-btn" @click="notifyDownload(activeContact.resume)">下载</button>
              </div>
            </div>

            <div class="info-section">
              <div class="info-label">快捷操作</div>
              <div class="quick-actions">
                <button
                  v-for="a in quickActions"
                  :key="a.action"
                  class="quick-action-btn"
                  @click="handleQuickAction(a.action)"
                >
                  <div class="qa-icon" :style="{ background: 'color-mix(in srgb,' + a.color + ' 14%,transparent)', color: a.color }">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="a.icon"></svg>
                  </div>
                  <span>{{ a.label }}</span>
                </button>
              </div>
            </div>
          </template>
          <div v-else class="info-empty">
            <svg class="w-10 h-10 mx-auto" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
            <p class="text-sm mt-3" style="color:var(--text-mute)">选择候选人查看详情</p>
          </div>
        </aside>
      </div>
    </div>

    <!-- ============ 面试邀请弹窗 ============ -->
    <GlassDialog v-model="interviewDialog" title="发送面试邀请" width="480px" class="iv-dialog" :close-on-click-modal="false">
      <el-form :model="interviewForm" label-width="80px">
        <el-form-item label="面试时间">
          <el-date-picker
            v-model="interviewForm.time"
            type="datetime"
            placeholder="选择面试时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="面试地点">
          <el-input v-model="interviewForm.place" placeholder="请输入面试地点" />
        </el-form-item>
        <el-form-item label="面试官">
          <el-input v-model="interviewForm.interviewer" placeholder="请输入面试官姓名" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="interviewForm.remark" type="textarea" :rows="2" placeholder="选填，如需候选人准备材料等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="btn-ghost px-5 py-2.5 rounded-xl" @click="interviewDialog = false">取消</button>
        <button class="btn-brand px-5 py-2.5 rounded-xl" @click="sendInterview">发送邀请</button>
      </template>
    </GlassDialog>
  </div>
</template>

<script setup>
import GlassDialog from '@/components/GlassDialog.vue'
import { ref, computed, reactive, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElNotification } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { imageUrl } from '@/api/file'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { useUserStore } from '@/stores/user'
import { getSessions, getMessages, sendMessage } from '@/api/message'
import { getResumes, updateResumeStatus } from '@/api/company'
import { createInterview } from '@/api/interview'
import { toDate } from '@/utils/format'
useScrollAnimations()
const user = useUserStore()

// ============ 状态 ============
const search = ref('')
const activeId = ref(null)
const filterTab = ref('all')
const draft = ref('')
const msgBox = ref(null)
const textareaRef = ref(null)
const showQuickReply = ref(false)
const collapsedGroups = reactive({})
let replyTimer = null

// 面试邀请弹窗
const interviewDialog = ref(false)
const interviewForm = reactive({ time: '', place: '', interviewer: '', remark: '' })

// ============ 筛选 tabs ============
const filterTabs = [
  { label: '全部', value: 'all' },
  { label: '未读', value: 'unread' },
  { label: '面试邀请', value: 'interview' },
]

// ============ 图片占位 ============
const IMG_PLACEHOLDER = "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='280' height='180'%3E%3Cdefs%3E%3ClinearGradient id='g' x1='0' y1='0' x2='1' y2='1'%3E%3Cstop offset='0' stop-color='%235B4BE0'/%3E%3Cstop offset='1' stop-color='%237C6BFF'/%3E%3C/linearGradient%3E%3C/defs%3E%3Crect width='280' height='180' rx='12' fill='url(%23g)'/%3E%3Ctext x='140' y='96' fill='white' font-size='14' text-anchor='middle' font-family='sans-serif'%3E作品集截图%3C/text%3E%3C/svg%3E"

// ============ 候选人数据 ============
// ============ 会话与消息（真实接口） ============
const candidates = reactive([])
const messages = reactive({})
// 学生 userId -> 最新投递记录（用于补充职位、状态、学历等信息）
const applyMap = {}
const APPLY_STATUS_CN = { 0: '待筛选', 1: '已查看', 2: '面试邀约', 3: '已拒绝', 4: '已录用' }

function hashColor(str) {
  const palette = ['#5B4BE0', '#06b6d4', '#f59e0b', '#22c55e', '#ec4899', '#8b5cf6', '#f97316', '#ef4444']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return `linear-gradient(135deg,${palette[h]},${palette[(h + 1) % palette.length]})`
}

function fmtChatTime(v) {
  const d = toDate(v)
  if (!d) return ''
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  if (d.toDateString() === new Date().toDateString()) return `${hh}:${mm}`
  const mo = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${mo}-${dd} ${hh}:${mm}`
}

function normalizeSession(s) {
  const cur = Number(user.userInfo?.id)
  const otherUserId = Number(s.userId1) === cur ? Number(s.userId2) : Number(s.userId1)
  const a = applyMap[otherUserId]
  const name = s.otherUserName || '求职者'
  return {
    id: s.id,
    otherUserId,
    applyId: a ? a.id : null,
    jobId: a ? a.jobId : null,
    name,
    avatar: hashColor(name),
    online: false,
    time: fmtChatTime(s.lastMessageTime),
    preview: s.lastMessage || '',
    unread: s.unreadCount || 0,
    jobTitle: a && a.jobTitle ? a.jobTitle : '—',
    status: a ? (APPLY_STATUS_CN[Number(a.status)] || '待筛选') : '未投递',
    education: a && a.education ? a.education : '—',
    school: a && a.school ? a.school : '—',
    exp: null,
    match: null,
    resume: '',
  }
}

async function loadSessions() {
  try {
    const [sres, rres] = await Promise.all([
      getSessions({ pageNum: 1, pageSize: 100 }),
      getResumes({ page: 1, pageSize: 1000 }).catch(() => null),
    ])
    const recs = (rres && rres.data && rres.data.records) || []
    recs.forEach((r) => {
      const prev = applyMap[r.userId]
      if (!prev || new Date(r.applyTime || 0) > new Date(prev.applyTime || 0)) applyMap[r.userId] = r
    })
    const list = (sres.data && sres.data.records) || []
    const mapped = list.map(normalizeSession)
    candidates.splice(0, candidates.length, ...mapped)
    if (activeId.value == null && candidates.length) {
      selectContact(candidates[0])
    } else if (activeId.value != null) {
      const cur = candidates.find((c) => c.id === activeId.value)
      if (cur) cur.unread = 0
    }
  } catch (e) {
    console.error('会话列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '会话列表加载失败，请稍后重试' })
  }
}

async function loadMessages(c) {
  try {
    const res = await getMessages(c.id, { pageNum: 1, pageSize: 100 })
    const recs = (res.data && res.data.records) || []
    const cur = Number(user.userInfo?.id)
    messages[c.id] = recs.map((m) => ({
      me: Number(m.senderId) === cur,
      type: m.type || 'text',
      content: m.content,
      time: fmtChatTime(m.createTime),
    }))
    c.unread = 0
  } catch (e) {
    console.error('消息记录加载失败', e)
  }
}

// ============ 快捷回复模板 ============
const quickReplies = [
  '您好，我们已经收到您的简历，请耐心等待初筛结果。',
  '您好，恭喜您通过初筛，我们将安排面试，请保持电话畅通。',
  '您好，很遗憾您本次未通过筛选，欢迎关注我们的其他职位。',
  '您好，面试时间已确认，请准时参加，地址详见面试邀请卡片。',
]

// ============ 右侧快捷操作 ============
const quickActions = [
  { label: '初筛通过', action: 'pass', color: '#22c55e', icon: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>' },
  { label: '安排面试', action: 'interview', color: '#f59e0b', icon: '<path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/>' },
  { label: '发Offer', action: 'offer', color: '#ec4899', icon: '<path d="M4 4h16v16H4z"/><path d="M4 9h16M9 4v16"/>' },
]

// ============ computed ============
const filteredCandidates = computed(() => {
  let list = candidates
  if (filterTab.value === 'unread') list = list.filter(c => c.unread > 0)
  else if (filterTab.value === 'interview') {
    list = list.filter(c => (messages[c.id] || []).some(m => m.type === 'interview-card'))
  }
  const q = search.value.trim().toLowerCase()
  if (q) list = list.filter(c => c.name.toLowerCase().includes(q) || c.jobTitle.toLowerCase().includes(q))
  return list
})

const groupedContacts = computed(() => {
  const map = {}
  filteredCandidates.value.forEach(c => {
    if (!map[c.jobTitle]) map[c.jobTitle] = { jobTitle: c.jobTitle, items: [] }
    map[c.jobTitle].items.push(c)
  })
  return Object.values(map)
})

const activeContact = computed(() => candidates.find(c => c.id === activeId.value))
const currentMessages = computed(() => messages[activeId.value] || [])
const unreadTotal = computed(() => candidates.reduce((s, c) => s + (c.unread || 0), 0))

// ============ 方法 ============
function statusTagType(status) {
  const map = { 待筛选: 'warning', 已查看: 'info', 面试邀约: 'primary', 已拒绝: 'danger', 已录用: 'success', 未投递: 'info' }
  return map[status] || 'info'
}

function matchColor(match) {
  if (match >= 90) return '#22c55e'
  if (match >= 80) return '#5B4BE0'
  return '#f59e0b'
}

function ivStatusText(status) {
  return status === 'accepted' ? '已接受' : status === 'rejected' ? '已拒绝' : '待确认'
}

function toggleGroup(jobTitle) {
  collapsedGroups[jobTitle] = !collapsedGroups[jobTitle]
}

function selectContact(c) {
  activeId.value = c.id
  c.unread = 0
  showQuickReply.value = false
  if (!messages[c.id]) {
    loadMessages(c).then(() => nextTick(scrollToBottom))
  } else {
    nextTick(scrollToBottom)
  }
}

function scrollToBottom() {
  if (msgBox.value) msgBox.value.scrollTop = msgBox.value.scrollHeight
}

const imageSending = ref(false)
async function sendImage(image, contactId) {
  const contact = candidates.find((item) => item.id === contactId)
  if (!contact) return
  imageSending.value = true
  try {
    await sendMessage(contact.id, { content: image.url, type: 'image' })
    if (!messages[contact.id]) messages[contact.id] = []
    messages[contact.id].push({ me: true, type: 'image', content: image.url, time: now() })
    contact.preview = '[图片]'
    contact.time = now()
    await nextTick(scrollToBottom)
  } catch (e) {
    ElNotification.error({ title: '图片发送失败', message: e?.result?.message || '请重试' })
  } finally {
    imageSending.value = false
  }
}

function now() {
  const d = new Date()
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

function pushMsg(msg) {
  if (!messages[activeId.value]) messages[activeId.value] = []
  messages[activeId.value].push(msg)
  nextTick(scrollToBottom)
}

function autoGrow() {
  const el = textareaRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 160) + 'px'
}

async function send() {
  const text = draft.value.trim()
  const c = activeContact.value
  if (!text || !c) return
  draft.value = ''
  nextTick(() => {
    scrollToBottom()
    if (textareaRef.value) textareaRef.value.style.height = 'auto'
  })
  try {
    await sendMessage(c.id, { content: text, type: 'text' })
    pushMsg({ me: true, type: 'text', content: text, time: now() })
    c.preview = text
    c.time = now()
  } catch (e) {
    console.error('发送失败', e)
    draft.value = text
    ElNotification.error({ title: '发送失败', message: '消息未发送成功，请重试' })
  }
}

function insertQuickReply(text) {
  draft.value = text
  showQuickReply.value = false
  nextTick(() => {
    if (textareaRef.value) {
      textareaRef.value.focus()
      autoGrow()
    }
  })
}

function sendFile() {
  ElNotification({ title: '暂未开放', message: '附件上传功能即将上线，可先在消息中描述内容', type: 'info' })
}

function notifyDownload(name) {
  ElNotification({ title: '开始下载', message: '正在下载 ' + name, type: 'success' })
}

// ============ 面试邀请 ============
function openInterviewDialog() {
  if (!activeContact.value) return
  interviewForm.time = ''
  interviewForm.place = ''
  interviewForm.interviewer = ''
  interviewForm.remark = ''
  interviewDialog.value = true
}

async function sendInterview() {
  if (!interviewForm.time || !interviewForm.place || !interviewForm.interviewer) {
    ElNotification({ title: '提示', message: '请填写完整的面试信息', type: 'warning' })
    return
  }
  const c = activeContact.value
  if (!c) return
  if (!c.applyId || !c.jobId) {
    ElNotification({ title: '无法安排', message: '未找到该候选人的投递记录，请在简历管理中安排面试', type: 'warning' })
    return
  }
  const timeText = interviewForm.time.replace('T', ' ')
  const content = `面试邀请：${timeText}，地点：${interviewForm.place}，面试官：${interviewForm.interviewer}${interviewForm.remark ? '，备注：' + interviewForm.remark : ''}`
  try {
    await updateResumeStatus(c.applyId, 2)
    await createInterview({
      applyId: c.applyId,
      jobId: c.jobId,
      studentUserId: c.otherUserId,
      interviewTime: timeText,
      location: interviewForm.place,
      type: 'onsite',
      remark: `面试官：${interviewForm.interviewer}${interviewForm.remark ? '；' + interviewForm.remark : ''}`,
    })
    await sendMessage(c.id, { content, type: 'text' })
    pushMsg({ me: true, type: 'text', content, time: now() })
    c.status = '面试邀约'
    c.preview = content
    c.time = now()
    interviewDialog.value = false
    ElNotification({ title: '已发送', message: '面试邀请已发送给候选人', type: 'success' })
  } catch (e) {
    console.error('发送面试邀请失败', e)
    ElNotification.error({ title: '发送失败', message: e?.result?.message || '请稍后重试' })
  }
}

function respondInterview(msgIndex, status) {
  const msgs = messages[activeId.value]
  if (!msgs || !msgs[msgIndex]) return
  const msg = msgs[msgIndex]
  msg.status = status
  setTimeout(() => {
    if (status === 'accepted') {
      msgs.push({ me: false, type: 'text', content: '已接受面试邀请，期待与您交流！', time: now() })
    } else {
      msgs.push({ me: false, type: 'text', content: '抱歉，时间有冲突，能否调整一下面试时间？', time: now() })
    }
    nextTick(scrollToBottom)
  }, 500)
}

async function sendLocalText(text) {
  const c = activeContact.value
  if (!c) return
  await sendMessage(c.id, { content: text, type: 'text' })
  pushMsg({ me: true, type: 'text', content: text, time: now() })
  c.preview = text
  c.time = now()
}

// ============ 右侧快捷操作 ============
async function handleQuickAction(action) {
  const c = activeContact.value
  if (!c) return
  if (action === 'pass') {
    if (!c.applyId) { ElNotification({ title: '无法操作', message: '未找到该候选人的投递记录', type: 'warning' }); return }
    try {
      await updateResumeStatus(c.applyId, 1)
      await sendLocalText('您好，恭喜您通过初筛，我们将尽快安排面试，请保持电话畅通。')
      c.status = '已查看'
      ElNotification({ title: '已通过', message: c.name + ' 已标记为初筛通过', type: 'success' })
    } catch (e) {
      console.error('操作失败', e)
      ElNotification.error({ title: '操作失败', message: '请稍后重试' })
    }
  } else if (action === 'interview') {
    openInterviewDialog()
  } else if (action === 'offer') {
    if (!c.applyId) { ElNotification({ title: '无法操作', message: '未找到该候选人的投递记录', type: 'warning' }); return }
    try {
      await updateResumeStatus(c.applyId, 4)
      await sendLocalText('您好，恭喜您通过所有面试，我们决定向您发放 Offer，详情可在投递记录中查看。')
      c.status = '已录用'
      ElNotification({ title: '已发Offer', message: 'Offer 已发送给 ' + c.name, type: 'success' })
    } catch (e) {
      console.error('操作失败', e)
      ElNotification.error({ title: '操作失败', message: '请稍后重试' })
    }
  }
}

onMounted(loadSessions)
onBeforeUnmount(() => {
  if (replyTimer) clearTimeout(replyTimer)
})
</script>

<style scoped>
/* ============ 三栏布局 ============ */
.chat-layout {
  display: grid;
  grid-template-columns: 300px 1fr 300px;
  height: calc(100vh - 240px);
  min-height: 600px;
  border-radius: 24px;
}
@media (max-width: 1100px) {
  .chat-layout { grid-template-columns: 280px 1fr; }
  .chat-info { display: none; }
}
@media (max-width: 768px) {
  .chat-layout { grid-template-columns: 1fr; }
  .chat-sidebar { display: none; }
}

/* ============ 左侧会话列表 ============ */
.chat-sidebar {
  border-right: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 20px 12px;
}
.sidebar-search {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 16px 12px;
  padding: 8px 12px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
}
.sidebar-search-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  font-size: 14px;
  color: var(--text);
}
.filter-tabs {
  display: flex;
  gap: 6px;
  margin: 0 16px 8px;
}
.filter-tab {
  flex: 1;
  padding: 6px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
  background: var(--bg-deep);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  border: none;
}
.filter-tab:hover { color: var(--brand); }
.filter-tab.active {
  background: var(--brand);
  color: #fff;
}
.contact-list {
  flex: 1;
  overflow-y: auto;
  padding: 4px 8px 12px;
}
.contact-group { margin-bottom: 4px; }
.group-header {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  padding: 10px 10px 6px;
  font-size: 12px;
  font-weight: 700;
  color: var(--text-mute);
  cursor: pointer;
  transition: color .15s;
}
.group-header:hover { color: var(--brand); }
.group-header .chevron {
  transition: transform .2s;
  flex-shrink: 0;
}
.group-header .chevron.collapsed { transform: rotate(-90deg); }
.group-title { flex: 1; text-align: left; }
.group-count {
  padding: 1px 8px;
  border-radius: 999px;
  background: var(--bg-deep);
  color: var(--text-mute);
  font-size: 11px;
  font-weight: 600;
}
.group-items { display: flex; flex-direction: column; gap: 2px; }
.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 12px;
  border-radius: 14px;
  cursor: pointer;
  transition: background .15s;
}
.contact-item:hover { background: var(--bg-deep); }
.contact-item.active { background: color-mix(in srgb, var(--brand) 10%, transparent); }
.contact-avatar {
  position: relative;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 15px;
  flex-shrink: 0;
}
.unread-dot {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  border-radius: 9px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid var(--glass-bg-strong);
}
.empty-hint {
  text-align: center;
  padding: 32px;
  font-size: 14px;
  color: var(--text-mute);
}

/* ============ 中间消息区 ============ */
.chat-main {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 24px;
  border-bottom: 1px solid var(--line);
}
.online-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #22c55e;
  display: inline-block;
}
.msg-list {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.msg-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 70%;
}
.msg-row.me {
  align-self: flex-end;
  flex-direction: row-reverse;
}
.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 13px;
  flex-shrink: 0;
}
.msg-bubble {
  padding: 10px 14px;
  border-radius: 16px;
  background: var(--card-solid);
  border: 1px solid var(--card-border);
  max-width: 100%;
}
.msg-bubble.me {
  background: var(--brand);
  color: #fff;
  border-color: transparent;
  border-bottom-right-radius: 4px;
}
.msg-bubble:not(.me) { border-bottom-left-radius: 4px; }
.msg-text {
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}
.msg-image img {
  max-width: 240px;
  border-radius: 10px;
  display: block;
}
.msg-file {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 240px;
}
.msg-file-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #ef4444;
  color: #fff;
  font-weight: bold;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.msg-bubble.me .msg-file-icon { background: rgba(255,255,255,.25); }
.msg-time {
  font-size: 10px;
  margin-top: 4px;
  opacity: .7;
}

/* ============ 面试邀请卡片 ============ */
.interview-card {
  min-width: 280px;
  max-width: 340px;
  background: var(--card-soft);
  border: 1px solid var(--card-border);
  border-radius: 14px;
  overflow: hidden;
  margin: -4px -6px -2px;
}
.msg-bubble.me .interview-card {
  background: color-mix(in srgb, #fff 12%, transparent);
  border-color: rgba(255,255,255,.2);
}
.iv-card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-bottom: 1px solid var(--line);
}
.msg-bubble.me .iv-card-header { border-bottom-color: rgba(255,255,255,.18); }
.iv-card-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.msg-bubble.me .iv-card-icon {
  background: rgba(255,255,255,.2);
  color: #fff;
}
.iv-card-title { font-size: 14px; font-weight: 700; }
.iv-card-sub { font-size: 11px; margin-top: 2px; }
.msg-bubble.me .iv-card-sub { color: rgba(255,255,255,.8) !important; }
.iv-status {
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}
.iv-status.pending { background: color-mix(in srgb, #f59e0b 16%, transparent); color: #f59e0b; }
.iv-status.accepted { background: color-mix(in srgb, #22c55e 16%, transparent); color: #22c55e; }
.iv-status.rejected { background: color-mix(in srgb, #ef4444 16%, transparent); color: #ef4444; }
.msg-bubble.me .iv-status.pending { background: rgba(255,255,255,.2); color: #fff; }
.msg-bubble.me .iv-status.accepted { background: rgba(34,197,94,.3); color: #fff; }
.msg-bubble.me .iv-status.rejected { background: rgba(239,68,68,.3); color: #fff; }
.iv-card-body { padding: 12px 14px; display: flex; flex-direction: column; gap: 8px; }
.iv-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 13px;
}
.iv-row span { color: var(--text-mute); flex-shrink: 0; }
.msg-bubble.me .iv-row span { color: rgba(255,255,255,.8); }
.iv-row b { font-weight: 600; text-align: right; word-break: break-word; }
.iv-card-actions {
  display: flex;
  gap: 8px;
  padding: 0 14px 14px;
}
.iv-btn {
  flex: 1;
  padding: 8px 12px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all .2s;
}

/* ============ 输入区 ============ */
.chat-input-area {
  border-top: 1px solid var(--line);
  padding: 12px 16px;
}
.chat-input-tools {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
  position: relative;
}
.chat-input-row {
  display: flex;
  align-items: flex-end;
  gap: 10px;
}
.chat-input {
  flex: 1;
  resize: none;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  border-radius: 14px;
  padding: 10px 14px;
  font-size: 14px;
  color: var(--text);
  outline: none;
  max-height: 160px;
  line-height: 1.5;
  font-family: inherit;
}
.chat-input:focus { border-color: var(--brand); }
.chat-send-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 14px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all .2s;
}
.chat-send-btn:disabled { opacity: .5; cursor: not-allowed; }
.chat-icon-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  background: transparent;
  border: none;
}
.chat-icon-btn:hover {
  background: var(--bg-deep);
  color: var(--brand);
}

/* ============ 快捷回复面板 ============ */
.quick-reply-wrap { position: relative; }
.quick-reply-panel {
  position: absolute;
  bottom: calc(100% + 8px);
  left: 0;
  min-width: 320px;
  max-width: 380px;
  border-radius: 14px;
  padding: 8px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow), 0 20px 60px -12px rgba(0,0,0,.12);
  z-index: 20;
}
.qr-panel-title {
  font-size: 11px;
  font-weight: 700;
  color: var(--text-mute);
  padding: 6px 10px;
}
.quick-reply-item {
  padding: 8px 10px;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.45;
  color: var(--text);
  cursor: pointer;
  transition: background .15s, color .15s;
}
.quick-reply-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}

/* 下拉动画 */
.dropdown-enter-active { transition: all .25s cubic-bezier(.4, 0, .2, 1); }
.dropdown-leave-active { transition: all .18s ease; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(8px) scale(.96); }

/* ============ 空状态 ============ */
.chat-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: var(--text-mute);
}
.chat-empty-icon {
  width: 96px;
  height: 96px;
  border-radius: 28px;
  background: var(--bg-deep);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-mute);
}

/* ============ 右侧候选人面板 ============ */
.chat-info {
  border-left: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}
.info-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 24px 20px 16px;
  border-bottom: 1px solid var(--line);
  text-align: center;
}
.info-avatar {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
  font-size: 24px;
}
.info-name { font-size: 18px; font-weight: 800; }
.info-section {
  padding: 16px 20px;
  border-bottom: 1px solid var(--line);
}
.info-label {
  font-size: 11px;
  font-weight: 700;
  color: var(--text-mute);
  margin-bottom: 10px;
  letter-spacing: .04em;
}
.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 6px 0;
  font-size: 13px;
}
.info-row span { color: var(--text-mute); flex-shrink: 0; }
.info-row b { font-weight: 600; text-align: right; }

/* 匹配度 */
.match-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.match-bar {
  flex: 1;
  height: 8px;
  border-radius: 999px;
  background: var(--bg-deep);
  overflow: hidden;
}
.match-fill {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, var(--brand), var(--accent));
  transition: width .8s cubic-bezier(.16,1,.3,1);
}
.match-value {
  font-size: 15px;
  font-weight: 800;
  font-variant-numeric: tabular-nums;
  flex-shrink: 0;
}

/* 简历卡 */
.resume-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: var(--bg-deep);
  margin-bottom: 10px;
}
.resume-actions {
  display: flex;
  gap: 8px;
}
.resume-btn {
  flex: 1;
  padding: 8px 12px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all .2s;
}

/* 快捷操作 */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.quick-action-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: none;
  cursor: pointer;
  transition: transform .2s, background .2s, box-shadow .2s;
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}
.quick-action-btn:hover {
  transform: translateX(4px);
  background: color-mix(in srgb, var(--brand) 6%, var(--bg-deep));
  box-shadow: 0 12px 28px -20px var(--shadow-strong);
}
.qa-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  flex-shrink: 0;
}
.info-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: var(--text-mute);
  padding: 24px;
}

/* ============ 弹窗样式 ============ */
:deep(.iv-dialog) {
  border-radius: 20px !important;
  background: var(--glass-bg-strong) !important;
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border) !important;
}
:deep(.iv-dialog .el-dialog__header) {
  padding: 20px 24px 12px;
  margin-right: 0;
}
:deep(.iv-dialog .el-dialog__title) {
  font-weight: 800;
  color: var(--text);
}
:deep(.iv-dialog .el-dialog__body) {
  padding: 8px 24px 16px;
}
:deep(.iv-dialog .el-dialog__footer) {
  padding: 8px 24px 20px;
}
:deep(.iv-dialog .el-input__wrapper),
:deep(.iv-dialog .el-textarea__inner) {
  border-radius: 12px;
  background: color-mix(in srgb, var(--glass-bg) 80%, transparent);
  box-shadow: 0 0 0 1px var(--glass-border) inset;
}
:deep(.iv-dialog .el-input__inner),
:deep(.iv-dialog .el-textarea__inner) {
  color: var(--text);
}
:deep(.iv-dialog .el-form-item__label) {
  color: var(--text-soft);
  font-weight: 700;
}
</style>
