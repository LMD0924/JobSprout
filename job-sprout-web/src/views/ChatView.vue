<template>
  <div class="chat-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- 导航栏 -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="浏览职位"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '消息', to: '/messages' },
        { label: '在线沟通', to: '/chat' },
        { label: '投递记录', to: '/applications' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-10">
      <div class="chat-layout reveal glass-card p-0 overflow-hidden">
        <!-- 左侧：会话列表 -->
        <aside class="chat-sidebar">
          <div class="sidebar-header">
            <div>
              <h3 class="text-lg font-bold">沟通</h3>
              <p class="text-xs" style="color:var(--text-mute)">{{ contacts.length }} 位联系人</p>
            </div>
            <button class="chat-icon-btn" title="发起新会话">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>
            </button>
          </div>

          <div class="sidebar-search">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:var(--text-mute)"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input v-model="search" class="sidebar-search-input" placeholder="搜索联系人或职位" />
          </div>

          <div class="contact-list">
            <button
              v-for="c in filteredContacts"
              :key="c.id"
              class="contact-item"
              :class="{ active: activeId === c.id, unread: c.unread }"
              @click="selectContact(c)"
            >
              <div class="contact-avatar" :style="{ background: c.color }">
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
            <div v-if="!filteredContacts.length" class="empty-hint">没有匹配的联系人</div>
          </div>
        </aside>

        <!-- 右侧：聊天主区 -->
        <main class="chat-main">
          <template v-if="activeContact">
            <!-- 聊天头 -->
            <div class="chat-header">
              <div class="flex items-center gap-3">
                <div class="contact-avatar w-9 h-9 text-sm" :style="{ background: activeContact.color }">
                  {{ activeContact.name.charAt(0) }}
                </div>
                <div>
                  <div class="font-bold flex items-center gap-2">
                    {{ activeContact.name }}
                    <span v-if="activeContact.online" class="online-dot"></span>
                  </div>
                  <div class="text-xs" style="color:var(--text-mute)">
                    {{ activeContact.online ? '在线' : '离线' }} · {{ activeContact.position }}
                  </div>
                </div>
              </div>
              <div class="flex items-center gap-2">
                <span v-if="activeContact.ended" class="chat-ended-tag">已结束</span>
                <button v-if="!activeContact.ended" class="chat-end-btn" title="结束聊天" @click="handleEndChat">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12"/></svg>
                  结束聊天
                </button>
                <button v-else class="chat-reopen-btn" title="重新开启" @click="handleReopenChat">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 12a9 9 0 1 0 3-6.7L3 8"/><path d="M3 3v5h5"/></svg>
                  重新开启
                </button>
                <button class="chat-icon-btn" title="语音通话">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/></svg>
                </button>
                <button class="chat-icon-btn" title="视频通话">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m22 8-6 4 6 4V8Z"/><rect x="2" y="6" width="14" height="12" rx="2"/></svg>
                </button>
                <button class="chat-icon-btn" title="更多">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="1"/><circle cx="12" cy="5" r="1"/><circle cx="12" cy="19" r="1"/></svg>
                </button>
              </div>
            </div>

            <!-- 职位卡片 -->
            <div v-if="activeContact.job" class="job-banner">
              <div class="flex-1 min-w-0">
                <div class="text-xs mb-1" style="color:var(--text-mute)">沟通的职位</div>
                <div class="font-bold truncate">{{ activeContact.job.title }}</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ activeContact.job.company }} · {{ activeContact.job.city }} · {{ activeContact.job.salary }}</div>
              </div>
              <router-link to="/jobs" class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold">查看职位</router-link>
            </div>

            <!-- 消息区 -->
            <div ref="msgBox" class="msg-list">
              <div v-for="(msg, i) in currentMessages" :key="i" class="msg-row" :class="{ me: msg.me }">
                <div class="msg-avatar" :style="{ background: msg.me ? 'var(--brand)' : activeContact.color }">
                  {{ msg.me ? '我' : activeContact.name.charAt(0) }}
                </div>
                <div class="msg-bubble" :class="{ me: msg.me }">
                  <div v-if="msg.type === 'text'" class="msg-text">{{ msg.content }}</div>
                  <div v-else-if="msg.type === 'image'" class="msg-image">
                    <img :src="imageUrl(msg.content)" alt="" />
                  </div>
                  <div v-else-if="msg.type === 'file'" class="msg-file">
                    <div class="msg-file-icon">{{ fileMeta(msg).ext }}</div>
                    <div class="flex-1 min-w-0">
                      <div class="text-sm font-semibold truncate">{{ fileMeta(msg).name }}</div>
                      <div class="text-xs" style="color:var(--text-mute)">文件附件 · {{ fileMeta(msg).size }}</div>
                    </div>
                    <button class="btn-ghost px-3 py-1 rounded-lg text-xs font-semibold" @click="downloadChatFile(msg)">下载</button>
                  </div>
                  <div v-else-if="msg.type === 'voice'" class="msg-voice" @click="playVoice(msg)">
                    <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><path d="M8 5v14l11-7z"/></svg>
                    <span class="voice-bars"><i></i><i></i><i></i><i></i></span>
                    <span>{{ voiceMeta(msg).duration }}"</span>
                  </div>
                  <div v-else-if="msg.type === 'job-card' || msg.type === 'resume-card'">
                    <ChatMessageCard :type="msg.type" :data="cardData(msg)" />
                  </div>
                  <div class="msg-meta">
                    <span class="msg-time">{{ msg.time }}</span>
                    <span
                      class="read-status"
                      :class="{ read: msg.isRead }"
                      :title="msg.isRead ? '已读' : '未读'"
                    >
                      <svg v-if="msg.isRead" class="read-check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="m5 13 4 4L19 7"/></svg>
                    </span>
                  </div>
                </div>
              </div>
              <!-- 对方正在输入提示 -->
              <div v-if="peerTyping" class="typing-hint">
                <span class="typing-dots"><i></i><i></i><i></i></span>
                对方正在输入...
              </div>
            </div>

            <!-- 输入区（会话结束后不可发送） -->
            <div v-if="activeContact.ended" class="chat-ended-notice">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/></svg>
              该对话已结束，无法继续发送消息。如需继续沟通，请点击右上角「重新开启」。
            </div>
            <div v-else class="chat-input-area">
              <div class="chat-input-tools">
                <EmojiPicker :disabled="imageSending" @pick="insertEmoji" />
                <ImageUpload label="发送图片" :context="activeId" :hint="false" :disabled="imageSending" @uploaded="sendImage" />
                <ChatFileUpload :disabled="imageSending" @uploaded="sendDocument" />
                <VoiceRecorder :disabled="imageSending" @uploaded="sendVoice" />
                <ChatCardPicker type="resume" :disabled="imageSending" @pick="sendCard" />
              </div>
              <div class="chat-input-row">
                <textarea
                  v-model="draft"
                  class="chat-input"
                  rows="1"
                  placeholder="输入消息，Enter 发送，Shift+Enter 换行"
                  @keydown.enter.prevent="send"
                  @input="onInput"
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
            <h3 class="text-xl font-bold mt-4">选择联系人开始沟通</h3>
            <p class="text-sm mt-2" style="color:var(--text-mute)">从左侧选择一位 HR 或候选人即可开始聊天</p>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElNotification } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { imageUrl, downloadFile } from '@/api/file'
import { audioUrl } from '@/api/boost'
import EmojiPicker from '@/components/EmojiPicker.vue'
import ChatFileUpload from '@/components/ChatFileUpload.vue'
import VoiceRecorder from '@/components/VoiceRecorder.vue'
import ChatCardPicker from '@/components/ChatCardPicker.vue'
import ChatMessageCard from '@/components/ChatMessageCard.vue'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { useChatWebSocket } from '@/composables/useChatWebSocket'
import { useUserStore } from '@/stores/user'
import { getSessions, getMessages, sendMessage, endSession, reopenSession } from '@/api/message'
import { getApplications } from '@/api/applications'
import { toDate } from '@/utils/format'

useScrollAnimations()
const user = useUserStore()
const route = useRoute()

const search = ref('')
const activeId = ref(null)
const draft = ref('')
const msgBox = ref(null)
const textareaRef = ref(null)
const peerTyping = ref(false)
let typingClearTimer = null

const contacts = reactive([])
const messages = reactive({})
// companyId -> 最新投递记录，用于补充职位信息
const applyCompanyMap = {}

function hashColor(str) {
  const palette = ['#5B4BE0', '#7C6BFF', '#f59e0b', '#22c55e', '#06b6d4', '#ec4899', '#8b5cf6']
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
  const a = s.companyId ? applyCompanyMap[s.companyId] : null
  const name = s.otherUserName || '招聘者'
  return {
    id: s.id,
    otherUserId,
    name,
    ended: Number(s.status) === 1,
    color: hashColor(name),
    online: false,
    time: fmtChatTime(s.lastMessageTime),
    preview: s.lastMessage || '',
    unread: s.unreadCount || 0,
    position: a && a.companyName ? `${a.companyName} · 招聘者` : '招聘者',
    job: a ? { title: a.jobTitle, company: a.companyName, city: a.city, salary: a.salary } : null,
  }
}

async function loadSessions() {
  try {
    const [sres, ares] = await Promise.all([
      getSessions({ pageNum: 1, pageSize: 100 }),
      getApplications({ pageNum: 1, pageSize: 1000 }).catch(() => null),
    ])
    const recs = (ares && ares.data && ares.data.records) || []
    recs.forEach((r) => {
      const prev = applyCompanyMap[r.companyId]
      if (!prev || new Date(r.applyTime || 0) > new Date(prev.applyTime || 0)) applyCompanyMap[r.companyId] = r
    })
    const list = (sres.data && sres.data.records) || []
    contacts.splice(0, contacts.length, ...list.map(normalizeSession))

    // 从职位卡片「沟通」跳转过来：把职位上下文挂到对应会话并优先选中
    let pending = null
    try {
      const raw = sessionStorage.getItem('chatJobContext')
      if (raw) pending = JSON.parse(raw)
    } catch { /* ignore */ }
    if (pending && pending.job) {
      const target = contacts.find(c => c.id === pending.sessionId)
      if (target) {
        target.job = pending.job
        target.position = `${pending.job.company} · 招聘者`
      }
    }

    const wantedId = Number(route.query.session) || (pending && pending.sessionId)
    const wanted = wantedId ? contacts.find(c => c.id === wantedId) : null
    if (wanted) {
      selectContact(wanted)
    } else if (activeId.value == null && contacts.length) {
      selectContact(contacts[0])
    }
    try { sessionStorage.removeItem('chatJobContext') } catch { /* ignore */ }
  } catch (e) {
    console.error('会话加载失败', e)
  }
}

async function loadMessages(c) {
  try {
    const res = await getMessages(c.id, { pageNum: 1, pageSize: 100 })
    const recs = (res.data && res.data.records) || []
    const cur = Number(user.userInfo?.id)
    const typeMap = { text: 'text', image: 'image', file: 'file', voice: 'voice', 'job-card': 'job-card', 'resume-card': 'resume-card' }
    messages[c.id] = recs.map((m) => ({
      id: m.id,
      me: Number(m.senderId) === cur,
      type: typeMap[m.type] || 'text',
      content: m.content,
      time: fmtChatTime(m.createTime),
      isRead: Number(m.isRead) === 1,
    }))
    c.unread = 0
  } catch (e) {
    console.error('消息记录加载失败', e)
  }
}

// ============ 实时通道：WebSocket 优先，断线/失败自动轮询兜底 ============
function appendRemoteMessage(m) {
  const sid = Number(m.sessionId) || Number(activeId.value)
  if (!sid || m.id == null) return
  if (!messages[sid]) messages[sid] = []
  // 同一条消息可能同时来自 WS 推送、轮询或本地回显，按 id 去重
  if (messages[sid].some((x) => x.id === m.id)) return
  const cur = Number(user.userInfo?.id)
  messages[sid].push({
    id: m.id,
    me: Number(m.senderId) === cur,
    type: ['text', 'image', 'file'].includes(m.type) ? m.type : 'text',
    content: m.content,
    time: fmtChatTime(m.createTime),
    isRead: Number(m.isRead) === 1,
  })
  const c = contacts.find((item) => item.id === sid)
  if (c && Number(m.senderId) !== cur) {
    if (sid !== activeId.value) c.unread = (c.unread || 0) + 1
    c.preview = m.type === 'image' ? '[图片]' : m.type === 'file' ? '[文件]' : (m.content || '')
    c.time = fmtChatTime(m.createTime)
  }
  if (sid === activeId.value) nextTick(scrollToBottom)
}

// WS 推送可能先于 HTTP 响应到达，本地回显也要按 id 去重
function pushLocalMessage(sid, msg) {
  if (!messages[sid]) messages[sid] = []
  if (msg.id != null && messages[sid].some((x) => x.id === msg.id)) return
  messages[sid].push(msg)
}

const chatWs = useChatWebSocket({
  sessionId: () => activeId.value,
  userId: () => user.userInfo?.id,
  onNewMessage: appendRemoteMessage,
  onTyping: (data) => {
    if (Number(data.userId) === Number(user.userInfo?.id)) return
    peerTyping.value = !!data.typing
    if (typingClearTimer) clearTimeout(typingClearTimer)
    if (peerTyping.value) typingClearTimer = setTimeout(() => { peerTyping.value = false }, 3000)
  },
})

function onInput() {
  autoGrow()
  chatWs.notifyTyping()
}

const filteredContacts = computed(() => {
  const q = search.value.trim().toLowerCase()
  if (!q) return contacts
  return contacts.filter(c => c.name.toLowerCase().includes(q) || (c.job && c.job.title.toLowerCase().includes(q)))
})

const activeContact = computed(() => contacts.find(c => c.id === activeId.value))

const currentMessages = computed(() => messages[activeId.value] || [])

watch(activeId, () => {
  nextTick(scrollToBottom)
})
watch(currentMessages, () => {
  nextTick(scrollToBottom)
})

function selectContact(c) {
  activeId.value = c.id
  c.unread = 0
  peerTyping.value = false
  if (typingClearTimer) { clearTimeout(typingClearTimer); typingClearTimer = null }
  if (!messages[c.id]) {
    loadMessages(c).then(() => nextTick(scrollToBottom))
  } else {
    nextTick(scrollToBottom)
  }
}

function scrollToBottom() {
  if (msgBox.value) msgBox.value.scrollTop = msgBox.value.scrollHeight
}

async function handleEndChat() {
  const c = activeContact.value
  if (!c || c.ended) return
  try {
    await endSession(c.id)
    c.ended = true
    ElNotification.success({ title: '已结束', message: '对话已结束，双方将无法继续发送消息' })
  } catch (e) {
    ElNotification.error({ title: '操作失败', message: e?.result?.message || '请稍后重试' })
  }
}

async function handleReopenChat() {
  const c = activeContact.value
  if (!c || !c.ended) return
  try {
    await reopenSession(c.id)
    c.ended = false
    ElNotification.success({ title: '已重新开启', message: '现在可以继续发送消息了' })
  } catch (e) {
    ElNotification.error({ title: '操作失败', message: e?.result?.message || '请稍后重试' })
  }
}

async function send() {
  const text = draft.value.trim()
  const c = activeContact.value
  if (!text || !c) return
  if (c.ended) {
    ElNotification.warning({ title: '对话已结束', message: '请重新开启后再发送消息' })
    return
  }
  draft.value = ''
  nextTick(() => {
    scrollToBottom()
    if (textareaRef.value) textareaRef.value.style.height = 'auto'
  })
  try {
    const res = await sendMessage(c.id, { content: text, type: 'text' })
    pushLocalMessage(c.id, { id: res?.data?.id, me: true, type: 'text', content: text, time: now(), isRead: false })
    chatWs.sendTyping(false)
    c.preview = text
    c.time = now()
  } catch (e) {
    console.error('发送失败', e)
    draft.value = text
  }
}

// ============ 表情与文件 ============
function insertEmoji(emoji) {
  const c = activeContact.value
  if (!c || c.ended) return
  const el = textareaRef.value
  const start = el ? el.selectionStart : draft.value.length
  const end = el ? el.selectionEnd : draft.value.length
  draft.value = draft.value.slice(0, start) + emoji + draft.value.slice(end)
  nextTick(() => {
    if (el) { el.focus(); el.setSelectionRange(start + emoji.length, start + emoji.length) }
    autoGrow()
  })
}

function parseFile(content) {
  try {
    const doc = typeof content === 'string' ? JSON.parse(content) : content
    if (doc && doc.url) {
      const name = doc.name || '文件'
      const ext = (name.split('.').pop() || 'FILE').toUpperCase().slice(0, 4)
      const size = doc.size ? (doc.size >= 1024 * 1024
        ? (doc.size / 1024 / 1024).toFixed(1) + 'MB'
        : Math.max(1, Math.round(doc.size / 1024)) + 'KB') : '文件附件'
      return { name, url: doc.url, ext, size }
    }
  } catch { /* 兼容旧版纯文本文件名 */ }
  const name = String(content || '文件')
  return { name, url: '', ext: (name.split('.').pop() || 'FILE').toUpperCase().slice(0, 4), size: '文件附件' }
}
function fileMeta(msg) { return parseFile(msg.content) }

async function downloadChatFile(msg) {
  const info = fileMeta(msg)
  if (!info.url) {
    ElNotification.warning({ title: '无法下载', message: '该消息为历史记录，暂无文件地址' })
    return
  }
  try {
    await downloadFile(info.url, info.name)
  } catch (e) {
    ElNotification.error({ title: '下载失败', message: e?.message || '请重试' })
  }
}

async function sendDocument(doc) {
  const contact = contacts.find((item) => item.id === activeId.value)
  if (!contact || contact.ended) return
  const content = JSON.stringify({ url: doc.url, name: doc.name, size: doc.size })
  try {
    const res = await sendMessage(contact.id, { content, type: 'file' })
    pushLocalMessage(contact.id, { id: res?.data?.id, me: true, type: 'file', content, time: now(), isRead: false })
    contact.preview = '[文件] ' + doc.name
    contact.time = now()
    await nextTick(scrollToBottom)
  } catch (e) {
    ElNotification.error({ title: '文件发送失败', message: e?.result?.message || '请重试' })
  }
}

async function sendVoice(voice) {
  const contact = contacts.find((item) => item.id === activeId.value)
  if (!contact || contact.ended) return
  const content = JSON.stringify({ url: voice.url, duration: voice.duration || 0, size: voice.size })
  try {
    const res = await sendMessage(contact.id, { content, type: 'voice' })
    pushLocalMessage(contact.id, { id: res?.data?.id, me: true, type: 'voice', content, time: now(), isRead: false })
    contact.preview = '[语音]'
    contact.time = now()
    await nextTick(scrollToBottom)
  } catch (e) {
    ElNotification.error({ title: '语音发送失败', message: e?.result?.message || '请重试' })
  }
}

async function sendCard(card) {
  const contact = contacts.find((item) => item.id === activeId.value)
  if (!contact || contact.ended) return
  const content = JSON.stringify(card.data || {})
  try {
    const res = await sendMessage(contact.id, { content, type: card.type })
    pushLocalMessage(contact.id, { id: res?.data?.id, me: true, type: card.type, content, time: now(), isRead: false })
    contact.preview = card.type === 'job-card' ? '[职位卡片]' : '[简历卡片]'
    contact.time = now()
    await nextTick(scrollToBottom)
  } catch (e) {
    ElNotification.error({ title: '卡片发送失败', message: e?.result?.message || '请重试' })
  }
}

function cardData(msg) {
  try { return JSON.parse(msg.content) } catch { return {} }
}
function voiceMeta(msg) {
  try {
    const v = JSON.parse(msg.content)
    return { url: v.url || '', duration: v.duration || 0 }
  } catch { return { url: '', duration: 0 } }
}
function playVoice(msg) {
  const v = voiceMeta(msg)
  if (!v.url) return
  const audio = new Audio(audioUrl(v.url))
  audio.play().catch(() => ElNotification.warning({ title: '播放失败', message: '语音加载失败，请重试' }))
}

const imageSending = ref(false)
async function sendImage(image, contactId) {
  const contact = contacts.find((item) => item.id === contactId)
  if (!contact || contact.ended) return
  imageSending.value = true
  try {
    const res = await sendMessage(contact.id, { content: image.url, type: 'image' })
    pushLocalMessage(contact.id, { id: res?.data?.id, me: true, type: 'image', content: image.url, time: now(), isRead: false })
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

function autoGrow() {
  const el = textareaRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 160) + 'px'
}

onMounted(loadSessions)
</script>

<style scoped>
.chat-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  height: calc(100vh - 220px);
  min-height: 560px;
  border-radius: 24px;
}
@media (max-width: 900px) {
  .chat-layout { grid-template-columns: 1fr; }
  .chat-sidebar { display: none; }
}

/* 左侧 */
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
.contact-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px 12px;
}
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
.contact-item.unread::after {
  content: '';
}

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

/* 右侧 */
.chat-main {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
.job-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 24px;
  background: color-mix(in srgb, var(--brand) 4%, transparent);
  border-bottom: 1px solid var(--line);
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
.msg-bubble:not(.me) {
  border-bottom-left-radius: 4px;
}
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
.msg-voice {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 8px 14px; border-radius: 999px;
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--text); cursor: pointer; min-width: 110px;
  transition: background .15s;
}
.msg-voice:hover { background: color-mix(in srgb, var(--brand) 22%, transparent); }
.voice-bars { display: inline-flex; align-items: center; gap: 2px; height: 12px; }
.voice-bars i { width: 2px; background: var(--brand); border-radius: 2px; animation: voice-wave 1s infinite ease-in-out; }
.voice-bars i:nth-child(1) { height: 6px; }
.voice-bars i:nth-child(2) { height: 11px; animation-delay: .15s; }
.voice-bars i:nth-child(3) { height: 8px; animation-delay: .3s; }
.voice-bars i:nth-child(4) { height: 12px; animation-delay: .45s; }
@keyframes voice-wave { 0%,100% { transform: scaleY(.5) } 50% { transform: scaleY(1) } }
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
/* 会话结束相关 */
.chat-ended-tag {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: var(--text-mute);
  background: color-mix(in srgb, var(--text-mute) 14%, transparent);
}
.chat-end-btn, .chat-reopen-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 12px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: background .2s, color .2s, border-color .2s;
  border: 1px solid transparent;
}
.chat-end-btn {
  color: #ef4444;
  background: color-mix(in srgb, #ef4444 10%, transparent);
  border-color: color-mix(in srgb, #ef4444 30%, transparent);
}
.chat-end-btn:hover { background: color-mix(in srgb, #ef4444 18%, transparent); }
.chat-reopen-btn {
  color: #22c55e;
  background: color-mix(in srgb, #22c55e 10%, transparent);
  border-color: color-mix(in srgb, #22c55e 30%, transparent);
}
.chat-reopen-btn:hover { background: color-mix(in srgb, #22c55e 18%, transparent); }
.chat-ended-notice {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 18px 16px;
  border-top: 1px solid var(--line);
  font-size: 13px;
  color: var(--text-mute);
  background: color-mix(in srgb, var(--text-mute) 5%, transparent);
}

.msg-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
}
.msg-time {
  font-size: 10px;
  opacity: .7;
}

/* 已读/未读状态：未读=灰色空心圆，已读=绿色描边圆+绿色对号 */
.read-status {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: transparent;
  border: 1.5px solid #9ca3af;
  color: #22c55e;
}
.read-status.read {
  border-color: #22c55e;
}
.read-check {
  width: 9px;
  height: 9px;
  stroke: #22c55e;
}

.chat-input-area {
  border-top: 1px solid var(--line);
  padding: 12px 16px;
}
.chat-input-tools {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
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
}
.chat-input:focus {
  border-color: var(--brand);
}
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
.chat-send-btn:disabled {
  opacity: .5;
  cursor: not-allowed;
}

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
}
.chat-icon-btn:hover {
  background: var(--bg-deep);
  color: var(--brand);
}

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

.empty-hint {
  text-align: center;
  padding: 32px;
  font-size: 14px;
  color: var(--text-mute);
}

/* 对方正在输入提示 */
.typing-hint {
  align-self: flex-start;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  color: var(--text-mute);
  background: color-mix(in srgb, var(--brand) 8%, transparent);
}
.typing-dots {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}
.typing-dots i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--brand);
  animation: typing-bounce 1.2s infinite ease-in-out;
}
.typing-dots i:nth-child(2) { animation-delay: .15s; }
.typing-dots i:nth-child(3) { animation-delay: .3s; }
@keyframes typing-bounce {
  0%, 60%, 100% { transform: translateY(0); opacity: .5; }
  30% { transform: translateY(-4px); opacity: 1; }
}
</style>
