<template>
  <div class="chat-monitor-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="返回前台" action-to="/home"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据看板', to: '/admin/dashboard' },
        { label: '用户管理', to: '/admin/users' },
        { label: '职位审核', to: '/admin/jobs' },
        { label: '聊天监控', to: '/admin/chat' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">聊天监控</h1>
        <p class="text-lg" style="color:var(--text-soft)">查看 HR 与学生沟通记录，处理违规举报</p>
      </section>

      <!-- 顶部统计 -->
      <div class="grid grid-cols-3 gap-4 mb-6">
        <div v-for="s in statsCards" :key="s.label" class="stat-mini glass-card p-5">
          <div class="flex items-center justify-between mb-2">
            <div class="w-10 h-10 rounded-xl flex items-center justify-center"
              :style="{ background: 'color-mix(in srgb,' + s.color + ' 14%,transparent)', color: s.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
            </div>
            <span v-if="s.trend !== undefined" class="trend up">
              <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
                <path d="m6 17 11-11M11 6h6v6" />
              </svg>
              {{ s.trend }}%
            </span>
          </div>
          <div class="text-3xl font-black" :style="{ color: s.color }">{{ s.value }}</div>
          <div class="text-sm mt-1" style="color:var(--text-mute)">{{ s.label }}</div>
        </div>
      </div>

      <!-- 顶部筛选 -->
      <div class="filter-bar glass-card p-4 mb-4">
        <div class="flex flex-wrap items-center gap-3">
          <div class="search-input">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" />
            </svg>
            <input v-model="searchQuery" placeholder="搜索 HR / 学生 / 企业" class="flex-1 bg-transparent outline-none text-sm" />
          </div>
          <div class="filter-tabs">
            <button v-for="t in statusTabs" :key="t.value" class="filter-tab"
              :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value">
              {{ t.label }}
              <span class="tab-count">{{ t.count }}</span>
            </button>
          </div>
          <div class="ml-auto flex gap-2">
            <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-2"
              @click="showSensitiveModal = true">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M12 2 4 6v6c0 5 3.5 9.5 8 10 4.5-.5 8-5 8-10V6Z" />
                <path d="M9 12h6M12 9v6" />
              </svg>
              敏感词配置
            </button>
            <button class="btn-brand px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-2"
              @click="exportRecords">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                <polyline points="7 10 12 15 17 10" /><line x1="12" x2="12" y1="15" y2="3" />
              </svg>
              导出记录
            </button>
          </div>
        </div>
      </div>

      <!-- 聊天主体 -->
      <div class="chat-layout reveal glass-card p-0 overflow-hidden">
        <!-- 左侧会话列表 -->
        <aside class="chat-sidebar">
          <div class="sidebar-header">
            <div>
              <h3 class="text-lg font-bold">会话列表</h3>
              <p class="text-xs" style="color:var(--text-mute)">{{ filteredConversations.length }} 个会话</p>
            </div>
            <button class="chat-icon-btn" title="刷新" @click="refreshList">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M3 12a9 9 0 0 1 15-6.7L21 8" /><path d="M21 3v5h-5" />
                <path d="M21 12a9 9 0 0 1-15 6.7L3 16" /><path d="M3 21v-5h5" />
              </svg>
            </button>
          </div>

          <div class="contact-list">
            <button v-for="c in filteredConversations" :key="c.id" class="contact-item"
              :class="{ active: activeId === c.id, reported: c.reported }"
              @click="selectConversation(c)">
              <div class="avatar-group">
                <div class="contact-avatar hr" :style="{ background: c.hrColor }">{{ c.hrName.charAt(0) }}</div>
                <div class="contact-avatar student" :style="{ background: c.studentColor }">{{ c.studentName.charAt(0) }}</div>
              </div>
              <div class="flex-1 min-w-0 text-left">
                <div class="flex items-center justify-between gap-2">
                  <span class="font-semibold text-sm truncate">{{ c.hrName }} ↔ {{ c.studentName }}</span>
                  <span class="text-[11px]" style="color:var(--text-mute)">{{ c.lastTime }}</span>
                </div>
                <div class="text-xs truncate mt-0.5" style="color:var(--text-mute)">{{ c.preview }}</div>
                <div class="flex items-center gap-1.5 mt-1">
                  <span v-if="c.sensitiveHits.length" class="report-tag"
                    style="background:color-mix(in srgb,#f59e0b 14%,transparent);color:#f59e0b">
                    <svg class="w-2.5 h-2.5" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
                      <path d="M12 2 4 6v6c0 5 3.5 9.5 8 10 4.5-.5 8-5 8-10V6Z" />
                    </svg>
                    敏感词
                  </span>
                  <span class="text-[11px]" style="color:var(--text-mute)">{{ c.messageCount }} 条</span>
                </div>
              </div>
            </button>
            <div v-if="!filteredConversations.length" class="empty-hint">{{ loading ? '正在加载会话…' : '没有匹配的会话' }}</div>
          </div>
        </aside>

        <!-- 右侧消息流 -->
        <main class="chat-main">
          <template v-if="activeConversation">
            <!-- 头部信息 + 操作 -->
            <div class="chat-header">
              <div class="flex items-center gap-3">
                <div class="contact-avatar hr" :style="{ background: activeConversation.hrColor }">
                  {{ activeConversation.hrName.charAt(0) }}
                </div>
                <div class="contact-avatar student" :style="{ background: activeConversation.studentColor }">
                  {{ activeConversation.studentName.charAt(0) }}
                </div>
                <div>
                  <div class="font-bold flex items-center gap-2">
                    {{ activeConversation.hrName }} ↔ {{ activeConversation.studentName }}
                    <span v-if="activeConversation.sensitiveHits.length" class="report-tag" style="background:color-mix(in srgb,#f59e0b 14%,transparent);color:#f59e0b">敏感词</span>
                  </div>
                  <div class="text-xs" style="color:var(--text-mute)">
                    {{ activeConversation.company || '在线沟通' }} · 共 {{ activeConversation.messageCount }} 条消息
                  </div>
                </div>
              </div>
              <div class="flex items-center gap-2">
                <button class="chat-icon-btn" title="导出本会话" @click="exportConversation(activeConversation)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                    <polyline points="7 10 12 15 17 10" /><line x1="12" x2="12" y1="15" y2="3" />
                  </svg>
                </button>
                <button class="chat-icon-btn" title="只读模式" disabled>
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z" /><circle cx="12" cy="12" r="3" />
                    <line x1="3" x2="21" y1="3" y2="21" />
                  </svg>
                </button>
              </div>
            </div>

            <!-- 敏感词风险提示 -->
            <div v-if="activeConversation.sensitiveHits.length" class="report-banner"
              style="background:color-mix(in srgb,#f59e0b 12%,transparent);border-color:color-mix(in srgb,#f59e0b 30%,transparent);color:#b45309">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M12 2 4 6v6c0 5 3.5 9.5 8 10 4.5-.5 8-5 8-10V6Z" />
                <path d="M9 12h6M12 9v6" />
              </svg>
              <div class="flex-1 min-w-0">
                <div class="text-sm font-semibold">该会话命中 {{ activeConversation.sensitiveHits.length }} 个敏感词：{{ activeConversation.sensitiveHits.join('、') }}</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">敏感词由本地规则实时检测，请人工复核聊天内容</div>
              </div>
            </div>

            <!-- 消息流 -->
            <div ref="msgBox" class="msg-list">
              <div v-for="(msg, i) in currentMessages" :key="i" class="msg-row" :class="{ me: msg.from === 'student' }">
                <div class="msg-avatar"
                  :style="{ background: msg.from === 'student' ? activeConversation.studentColor : activeConversation.hrColor }">
                  {{ msg.from === 'student' ? activeConversation.studentName.charAt(0) : activeConversation.hrName.charAt(0) }}
                </div>
                <div class="msg-bubble" :class="{ me: msg.from === 'student' }">
                  <div v-if="msg.type === 'text'" class="msg-text">{{ msg.content }}</div>
                  <div v-else-if="msg.type === 'image'" class="msg-image">
                    <img :src="msg.content" alt="图片消息" />
                  </div>
                  <div v-else-if="msg.type === 'file'" class="msg-file">
                    <div class="msg-file-icon" :style="{ background: msg.iconColor || '#ef4444' }">
                      {{ msg.icon || 'FILE' }}
                    </div>
                    <div class="flex-1 min-w-0">
                      <div class="text-sm font-semibold truncate">{{ msg.content }}</div>
                      <div class="text-xs" style="color:var(--text-mute)">{{ msg.meta || '文件附件' }}</div>
                    </div>
                    <button class="btn-ghost px-3 py-1 rounded-lg text-xs font-semibold" @click="downloadMonitorFile(msg)">下载</button>
                  </div>
                  <div class="msg-time">{{ msg.time }}</div>
                </div>
              </div>
            </div>

            <!-- 只读提示 -->
            <div class="readonly-hint">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <rect x="3" y="11" width="18" height="11" rx="2" /><path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
              管理员视角·只读模式，无法发送消息
            </div>
          </template>

          <div v-else class="chat-empty">
            <div class="chat-empty-icon">
              <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              </svg>
            </div>
            <h3 class="text-xl font-bold mt-4">选择会话查看记录</h3>
            <p class="text-sm mt-2" style="color:var(--text-mute)">从左侧选择一个会话即可查看完整聊天记录</p>
          </div>
        </main>
      </div>
    </div>

    <!-- 敏感词配置弹窗 -->
    <transition name="modal">
      <div v-if="showSensitiveModal" class="modal-overlay" @click.self="showSensitiveModal = false">
        <div class="modal-card glass">
          <div class="flex items-center justify-between mb-5">
            <div>
              <h3 class="text-lg font-bold">敏感词配置</h3>
              <p class="text-xs mt-1" style="color:var(--text-mute)">命中敏感词的会话将自动标记并提示审核</p>
            </div>
            <button class="modal-close" @click="showSensitiveModal = false">&times;</button>
          </div>

          <div class="flex gap-2 mb-4">
            <input class="form-input flex-1" v-model="newWord" placeholder="输入敏感词，回车添加"
              @keydown.enter.prevent="addWord" />
            <button class="btn-brand px-5 py-2 rounded-xl text-sm font-semibold" @click="addWord">添加</button>
          </div>

          <div class="word-chips">
            <span v-for="(w, i) in sensitiveWords" :key="w" class="word-chip">
              {{ w }}
              <button class="word-remove" @click="removeWord(i)">&times;</button>
            </span>
            <span v-if="!sensitiveWords.length" class="text-sm" style="color:var(--text-mute)">
              暂无敏感词，请添加
            </span>
          </div>

          <div class="mt-5 pt-4 border-t" style="border-color:var(--line)">
            <div class="flex items-center justify-between text-sm">
              <span style="color:var(--text-soft)">共 {{ sensitiveWords.length }} 个敏感词</span>
              <button class="btn-ghost px-4 py-2 rounded-xl text-xs font-semibold" @click="resetWords">恢复默认</button>
            </div>
          </div>

          <div class="flex justify-end gap-3 mt-5">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showSensitiveModal = false">关闭</button>
            <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveWords">保存配置</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, watch } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getChatSessions, getChatMessages } from '@/api/admin'
import { downloadFile } from '@/api/file'
import { toDate, formatRelative } from '@/utils/format'

useScrollAnimations()

const searchQuery = ref('')
const filterStatus = ref('all')
const activeId = ref(null)
const msgBox = ref(null)
const showSensitiveModal = ref(false)
const newWord = ref('')

// 敏感词（前端本地实时检测，不持久化，刷新恢复默认）
const defaultWords = ['微信', 'QQ', '支付宝', '转账', '红包', '私下联系', '面试包过', '保offer', '中介费']
const sensitiveWords = ref([...defaultWords])

const loading = ref(false)
const conversations = ref([])
const messagesMap = ref({})

function hashColor(str) {
  const palette = ['#5B4BE0', '#7C6BFF', '#f59e0b', '#22c55e', '#06b6d4', '#ec4899', '#8b5cf6', '#ef4444']
  let h = 0
  const text = String(str || '')
  for (let i = 0; i < text.length; i++) h = (h * 31 + text.charCodeAt(i)) % palette.length
  return palette[h]
}

function fmtTime(t) {
  const d = toDate(t)
  if (!d) return ''
  const pad = (n) => String(n).padStart(2, '0')
  const hm = pad(d.getHours()) + ':' + pad(d.getMinutes())
  if (d.toDateString() === new Date().toDateString()) return hm
  return pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + ' ' + hm
}

function isToday(t) {
  const d = toDate(t)
  return !!d && d.toDateString() === new Date().toDateString()
}

async function loadSessions() {
  loading.value = true
  try {
    const res = await getChatSessions({ page: 1, size: 100 })
    const list = (res.data && res.data.records) || []
    conversations.value = list.map((sess) => {
      let hr, st
      if (sess.user1Role === 'COMPANY') {
        hr = { id: sess.user1Id, name: sess.user1Name }
        st = { id: sess.user2Id, name: sess.user2Name }
      } else if (sess.user2Role === 'COMPANY') {
        hr = { id: sess.user2Id, name: sess.user2Name }
        st = { id: sess.user1Id, name: sess.user1Name }
      } else {
        hr = { id: sess.user1Id, name: sess.user1Name }
        st = { id: sess.user2Id, name: sess.user2Name }
      }
      return {
        id: sess.id,
        hrId: hr.id,
        hrName: hr.name || '企业用户',
        hrColor: hashColor(hr.name),
        studentId: st.id,
        studentName: st.name || '学生用户',
        studentColor: hashColor(st.name),
        company: sess.companyName || '',
        preview: sess.lastMessage || '暂无消息',
        lastTime: sess.lastMessageTime ? formatRelative(sess.lastMessageTime) : '',
        rawTime: sess.lastMessageTime,
        messageCount: sess.messageCount || 0,
        sensitiveHits: [],
        loaded: false,
      }
    })
  } catch (e) {
    console.error('加载会话失败', e)
    ElNotification.error({ title: '加载失败', message: '会话列表获取失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

async function loadMessages(c) {
  if (!c) return
  try {
    const res = await getChatMessages(c.id, { page: 1, size: 1000 })
    const list = (res.data && res.data.records) || []
    const msgs = list.map((m) => {
      const isHr = Number(m.senderId) === Number(c.hrId)
      let type = 'text'
      if (m.type === 'image') type = 'image'
      else if (m.type === 'file' || m.type === 'resume') type = 'file'
      let icon, iconColor, meta, content = m.content, url = ''
      if (type === 'file') {
        if (m.type === 'resume') {
          icon = '简历'; iconColor = '#5B4BE0'; meta = '简历附件'
        } else {
          try {
            const doc = JSON.parse(m.content)
            if (doc && doc.url) { content = doc.name || '文件'; url = doc.url }
          } catch { /* 兼容旧格式：纯文件名 */ }
          const ext = String(content || '').split('.').pop()
          icon = ext && ext.length <= 4 ? ext.toUpperCase() : 'FILE'
          iconColor = '#ef4444'; meta = '文件附件'
        }
      }
      return { from: isHr ? 'hr' : 'student', type, content, url, icon, iconColor, meta, time: fmtTime(m.createTime) }
    })
    messagesMap.value[c.id] = msgs
    c.messageCount = (res.data && res.data.total) || msgs.length
    c.sensitiveHits = detectSensitive(msgs)
    c.loaded = true
  } catch (e) {
    console.error('加载消息失败', e)
    messagesMap.value[c.id] = []
  }
}

function detectSensitive(msgs) {
  const text = (msgs || []).filter((m) => m.type === 'text').map((m) => m.content || '').join('\n')
  const hits = []
  sensitiveWords.value.forEach((w) => {
    if (w && text.includes(w) && !hits.includes(w)) hits.push(w)
  })
  return hits
}

function rescanAll() {
  conversations.value.forEach((c) => {
    if (c.loaded) c.sensitiveHits = detectSensitive(messagesMap.value[c.id] || [])
  })
}

// 统计卡片
const statsCards = computed(() => [
  { label: '总会话', value: conversations.value.length, color: '#5B4BE0',
    icon: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>' },
  { label: '风险会话', value: conversations.value.filter((c) => c.sensitiveHits.length).length, color: '#f59e0b',
    icon: '<path d="M12 2 4 6v6c0 5 3.5 9.5 8 10 4.5-.5 8-5 8-10V6Z"/><path d="M9 12h6M12 9v6"/>' },
  { label: '今日活跃', value: conversations.value.filter((c) => isToday(c.rawTime)).length, color: '#22c55e',
    icon: '<path d="M22 12h-4l-3 9L9 3l-3 9H2"/>' },
])

// 状态 tab
const statusTabs = computed(() => [
  { label: '全部', value: 'all', count: conversations.value.length },
  { label: '正常', value: 'normal', count: conversations.value.filter((c) => !c.sensitiveHits.length).length },
  { label: '风险', value: 'risk', count: conversations.value.filter((c) => c.sensitiveHits.length).length },
])

// 过滤后的会话
const filteredConversations = computed(() => {
  let result = [...conversations.value]
  const q = searchQuery.value.trim().toLowerCase()
  if (q) {
    result = result.filter((c) =>
      (c.hrName || '').toLowerCase().includes(q) ||
      (c.studentName || '').toLowerCase().includes(q) ||
      (c.company || '').toLowerCase().includes(q))
  }
  if (filterStatus.value === 'normal') result = result.filter((c) => !c.sensitiveHits.length)
  if (filterStatus.value === 'risk') result = result.filter((c) => c.sensitiveHits.length)
  return result
})

const activeConversation = computed(() => conversations.value.find((c) => c.id === activeId.value))
const currentMessages = computed(() => messagesMap.value[activeId.value] || [])

watch(activeId, () => { nextTick(scrollToBottom) })

function selectConversation(c) {
  activeId.value = c.id
  if (!c.loaded) loadMessages(c)
  nextTick(scrollToBottom)
}

function scrollToBottom() {
  if (msgBox.value) msgBox.value.scrollTop = msgBox.value.scrollHeight
}

async function refreshList() {
  await loadSessions()
  const cur = conversations.value.find((c) => c.id === activeId.value)
  if (cur) await loadMessages(cur)
  ElNotification.success({ title: '刷新成功', message: '会话列表已更新' })
}

function exportRecords() { ElNotification.info({ title: '暂未开放', message: '记录导出功能暂未开放' }) }
function exportConversation() { ElNotification.info({ title: '暂未开放', message: '本会话导出功能暂未开放' }) }

async function downloadMonitorFile(msg) {
  if (!msg.url) {
    ElNotification.warning({ title: '无法下载', message: '该消息为历史记录，暂无文件地址' })
    return
  }
  try {
    await downloadFile(msg.url, msg.content)
  } catch (e) {
    ElNotification.error({ title: '下载失败', message: e?.message || '请重试' })
  }
}

function addWord() {
  const w = newWord.value.trim()
  if (!w) return
  if (sensitiveWords.value.includes(w)) { ElNotification.warning({ title: '提示', message: '该敏感词已存在' }); return }
  sensitiveWords.value.push(w)
  newWord.value = ''
  rescanAll()
}

function removeWord(i) {
  const removed = sensitiveWords.value[i]
  sensitiveWords.value.splice(i, 1)
  rescanAll()
  ElNotification.info({ title: '已移除', message: '敏感词「' + removed + '」已删除' })
}

function resetWords() {
  sensitiveWords.value = [...defaultWords]
  rescanAll()
  ElNotification.success({ title: '已重置', message: '敏感词列表已恢复默认' })
}

function saveWords() {
  showSensitiveModal.value = false
  rescanAll()
  ElNotification.success({ title: '已生效', message: '敏感词已用于本次会话检测（共 ' + sensitiveWords.value.length + ' 个）' })
}

onMounted(() => {
  loadSessions()
  nextTick(scrollToBottom)
})
</script>

<style scoped>
/* 统计卡片 */
.stat-mini { transition: transform .3s; }
.stat-mini:hover { transform: translateY(-2px); }

/* 趋势 */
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

/* 聊天布局 */
.chat-layout {
  display: grid;
  grid-template-columns: 360px 1fr;
  height: calc(100vh - 480px);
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
  border: 1px solid transparent;
}
.contact-item:hover { background: var(--bg-deep); }
.contact-item.active {
  background: color-mix(in srgb, var(--brand) 10%, transparent);
  border-color: color-mix(in srgb, var(--brand) 24%, transparent);
}
.contact-item.reported.active {
  background: color-mix(in srgb, #ef4444 10%, transparent);
  border-color: color-mix(in srgb, #ef4444 28%, transparent);
}

/* 头像组：HR + 学生 */
.avatar-group {
  position: relative;
  width: 44px;
  height: 44px;
  flex-shrink: 0;
}
.contact-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 13px;
  position: absolute;
  border: 2px solid var(--glass-bg-strong);
}
.contact-avatar.hr { top: 0; left: 0; z-index: 2; }
.contact-avatar.student { bottom: 0; right: 0; z-index: 1; }

/* 举报标签 */
.report-tag {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 1px 7px;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 600;
  background: color-mix(in srgb, #ef4444 12%, transparent);
  color: #ef4444;
}

/* 未读徽章 */
.unread-badge {
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 9px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  display: inline-flex;
  align-items: center;
  justify-content: center;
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
  gap: 12px;
}
.chat-header .contact-avatar {
  position: static;
  width: 36px;
  height: 36px;
  font-size: 14px;
}

/* 举报信息条 */
.report-banner {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 24px;
  background: color-mix(in srgb, #ef4444 8%, transparent);
  border-bottom: 1px solid color-mix(in srgb, #ef4444 20%, transparent);
  color: #ef4444;
}

/* 操作按钮条 */
.action-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border-bottom: 1px solid var(--line);
  background: var(--bg-deep);
}
.action-bar.resolved {
  background: color-mix(in srgb, #22c55e 8%, transparent);
  color: #22c55e;
}
.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all .15s;
}
.action-btn.warn { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.action-btn.ban { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.action-btn.ignore { background: color-mix(in srgb, #969AB0 14%, transparent); color: var(--text-soft); }
.action-btn:hover { filter: brightness(1.1); }

/* 消息流 */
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
.message-bubble,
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
.msg-file-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  color: #fff;
  font-weight: bold;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.msg-time {
  font-size: 10px;
  margin-top: 4px;
  opacity: .7;
}

/* 只读提示 */
.readonly-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  border-top: 1px solid var(--line);
  font-size: 12px;
  color: var(--text-mute);
  background: var(--bg-deep);
}

/* 图标按钮 */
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
.chat-icon-btn:hover:not(:disabled) {
  background: var(--bg-deep);
  color: var(--brand);
}
.chat-icon-btn:disabled {
  opacity: .5;
  cursor: not-allowed;
}

/* 空状态 */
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
  max-width: 560px;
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

/* 表单输入 */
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

/* 敏感词 chips */
.word-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 12px;
  border-radius: 12px;
  background: var(--bg-deep);
  min-height: 96px;
  align-content: flex-start;
}
.word-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px 6px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 500;
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
  border: 1px solid color-mix(in srgb, var(--brand) 24%, transparent);
}
.word-remove {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  background: color-mix(in srgb, var(--brand) 18%, transparent);
  color: var(--brand);
  cursor: pointer;
  transition: all .15s;
}
.word-remove:hover {
  background: #ef4444;
  color: #fff;
}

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
