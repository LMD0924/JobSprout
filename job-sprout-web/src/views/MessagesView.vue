<template>
  <div class="messages-page min-h-screen">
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
        { label: '职位', to: '/jobs' },
        { label: '消息', to: '/messages' },
        { label: '投递记录', to: '/applications' },
      ]"
    />

    <div class="relative max-w-[1000px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal flex items-end justify-between mb-10 flex-wrap gap-4">
        <div>
          <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 消息中心</div>
          <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">系统通知</h1>
          <p class="text-lg" style="color:var(--text-soft)">面试通知、投递反馈、系统公告，一键掌握</p>
        </div>
        <div class="flex gap-2">
          <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold" @click="markAllRead">
            <svg class="w-4 h-4 inline -mt-0.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12"/></svg>
            全部已读
          </button>
          <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold" @click="clearAll">
            <svg class="w-4 h-4 inline -mt-0.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
            清空
          </button>
        </div>
      </section>

      <!-- 分类 tabs -->
      <div class="reveal flex flex-wrap items-center gap-2 mb-6">
        <button
          v-for="t in tabs"
          :key="t.value"
          class="tab-btn"
          :class="{ active: activeTab === t.value }"
          @click="activeTab = t.value"
        >
          {{ t.label }}
          <span v-if="countUnread(t.value)" class="tab-badge">{{ countUnread(t.value) }}</span>
        </button>
      </div>

      <!-- 消息列表 -->
      <div class="flex flex-col gap-3">
        <article
          v-for="msg in filteredMessages"
          :key="msg.id"
          class="reveal msg-card glass-card"
          :class="{ unread: !msg.read }"
          @click="openMessage(msg)"
        >
          <div class="msg-icon" :style="{ background: 'color-mix(in srgb,' + typeColor(msg.type) + ' 14%,transparent)', color: typeColor(msg.type) }">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="typeIcon(msg.type)"></svg>
          </div>
          <div class="flex-1 min-w-0">
            <div class="flex items-start justify-between gap-3 mb-1">
              <div class="flex items-center gap-2 min-w-0">
                <span v-if="!msg.read" class="unread-dot-sm"></span>
                <span class="font-bold text-sm truncate">{{ msg.title }}</span>
              </div>
              <span class="text-xs whitespace-nowrap" style="color:var(--text-mute)">{{ msg.time }}</span>
            </div>
            <p class="text-sm" style="color:var(--text-soft)">{{ msg.preview }}</p>
            <div v-if="msg.action" class="msg-action">
              {{ msg.action }}
              <svg class="w-3 h-3" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
            </div>
          </div>
          <button v-if="!msg.read" class="msg-mark-btn" @click.stop="markRead(msg)" title="标记已读">
            <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12"/></svg>
          </button>
        </article>
      </div>

      <!-- 空状态 -->
      <div v-if="!filteredMessages.length" class="empty-state reveal">
        <div class="empty-icon">
          <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><path d="M22 12h-6l-2 3h-4l-2-3H2"/><path d="M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"/></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">{{ activeTab === 'all' ? '暂无消息' : '该分类暂无消息' }}</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">新的消息会在这里显示</p>
      </div>

      <!-- 消息详情弹窗 -->
      <transition name="modal">
        <div v-if="activeMsg" class="modal-overlay" @click.self="activeMsg = null">
          <div class="modal-card glass">
            <div class="flex items-start justify-between gap-4 mb-4">
              <div class="flex items-center gap-3">
                <div class="msg-icon w-10 h-10" :style="{ background: 'color-mix(in srgb,' + typeColor(activeMsg.type) + ' 14%,transparent)', color: typeColor(activeMsg.type) }">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="typeIcon(activeMsg.type)"></svg>
                </div>
                <div>
                  <h3 class="text-lg font-bold">{{ activeMsg.title }}</h3>
                  <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ activeMsg.time }} · {{ typeLabel(activeMsg.type) }}</div>
                </div>
              </div>
              <button class="modal-close" @click="activeMsg = null">&times;</button>
            </div>
            <div class="modal-body">
              <p class="text-sm leading-relaxed mb-4" style="color:var(--text-soft)">{{ activeMsg.content }}</p>

              <div v-if="activeMsg.link" class="interview-info">
                <div class="interview-row">
                  <span class="text-xs" style="color:var(--text-mute)">相关链接</span>
                  <a :href="activeMsg.link" target="_blank" class="font-semibold text-sm" style="color:var(--brand)">点击查看</a>
                </div>
              </div>
            </div>
            <div class="flex justify-end gap-3 mt-4">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="activeMsg = null">关闭</button>
              <button v-if="activeMsg.action" class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="openLink(activeMsg)">{{ activeMsg.action }}</button>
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
import { getSystemMessages, markRead as markReadApi, markAllRead as markAllReadApi } from '@/api/message'
import { formatRelative } from '@/utils/format'

useScrollAnimations()

const tabs = [
  { label: '全部', value: 'all' },
  { label: '面试通知', value: 'interview' },
  { label: '投递反馈', value: 'application' },
  { label: '系统公告', value: 'system' },
  { label: '活动', value: 'activity' },
]

const activeTab = ref('all')
const activeMsg = ref(null)

const typeIcons = {
  interview: '<path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/>',
  application: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>',
  system: '<path d="M12 2v6m0 12v6M2 12h6m8 0h6"/><circle cx="12" cy="12" r="10"/>',
  activity: '<path d="m13 2-3 11h6l-3 9"/>',
}

const typeColors = {
  interview: '#f59e0b',
  application: '#5B4BE0',
  system: '#06b6d4',
  activity: '#ec4899',
}

const typeLabels = {
  interview: '面试通知',
  application: '投递反馈',
  system: '系统公告',
  activity: '活动消息',
}

function typeIcon(t) { return typeIcons[t] || typeIcons.system }
function typeColor(t) { return typeColors[t] || typeColors.system }
function typeLabel(t) { return typeLabels[t] || '消息' }

const messages = ref([])

async function loadMessages() {
  try {
    const res = await getSystemMessages({ pageNum: 1, pageSize: 100 })
    const list = (res.data && res.data.records) || []
    messages.value = list.map((n) => ({
      id: n.id,
      type: n.type || "system",
      title: n.title || "系统通知",
      content: n.content || "",
      preview: (n.content || "").replace(/\s+/g, " ").slice(0, 48),
      link: n.link || "",
      time: n.createTime ? formatRelative(n.createTime) : "",
      read: n.isRead === 1,
      action: n.link ? "查看详情" : "",
    }))
  } catch (e) {
    console.error("加载消息失败", e)
  }
}

const filteredMessages = computed(() => {
  if (activeTab.value === "all") return messages.value
  return messages.value.filter((m) => m.type === activeTab.value)
})

function countUnread(type) {
  if (type === "all") return messages.value.filter((m) => !m.read).length
  return messages.value.filter((m) => m.type === type && !m.read).length
}

function openMessage(msg) {
  activeMsg.value = msg
  if (!msg.read) {
    msg.read = true
    markReadApi(msg.id).catch(() => {})
  }
}

function openLink(msg) {
  if (msg && msg.link) window.open(msg.link, "_blank")
}

async function markRead(msg) {
  msg.read = true
  try { await markReadApi(msg.id) } catch (e) { console.error(e) }
  ElNotification({ title: "已标记", message: "消息已标为已读", type: "success" })
}

async function markAllRead() {
  messages.value.forEach((m) => { m.read = true })
  try { await markAllReadApi() } catch (e) { console.error(e) }
  ElNotification({ title: "操作成功", message: "全部消息已标记为已读", type: "success" })
}

function clearAll() {
  ElNotification({ title: "暂未开放", message: "消息删除功能暂未开放，可使用“全部已读”", type: "info" })
}

onMounted(() => { loadMessages() })
</script>

<style scoped>
.tab-btn {
  display: flex;
  align-items: center;
  gap: 6px;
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
.tab-btn:hover { border-color: var(--brand); color: var(--brand); }
.tab-btn.active {
  background: var(--brand);
  color: #fff;
  border-color: transparent;
}
.tab-badge {
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}
.tab-btn.active .tab-badge { background: rgba(255,255,255,.3); }

.msg-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 18px 20px;
  cursor: pointer;
  transition: transform .3s, border-color .3s;
}
.msg-card:hover {
  transform: translateY(-2px);
  border-color: color-mix(in srgb, var(--brand) 25%, var(--glass-border));
}
.msg-card.unread {
  border-left: 3px solid var(--brand);
}

.msg-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.unread-dot-sm {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--brand);
  display: inline-block;
  flex-shrink: 0;
}

.msg-action {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 12px;
  font-weight: 600;
  color: var(--brand);
}

.msg-mark-btn {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-mute);
  cursor: pointer;
  transition: all .15s;
  flex-shrink: 0;
}
.msg-mark-btn:hover {
  background: color-mix(in srgb, var(--brand) 10%, transparent);
  color: var(--brand);
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  backdrop-filter: blur(8px);
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-card {
  width: 100%;
  max-width: 560px;
  padding: 28px;
  border-radius: 24px;
}
.modal-close {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-mute);
  cursor: pointer;
  transition: all .15s;
}
.modal-close:hover { background: var(--bg-deep); color: var(--text); }

.modal-body {
  font-size: 14px;
  line-height: 1.6;
  color: var(--text);
}

.interview-info {
  padding: 16px;
  border-radius: 14px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
}
.interview-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
}
.interview-row:not(:last-child) {
  border-bottom: 1px solid var(--line);
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-mute);
}
.empty-icon {
  width: 96px;
  height: 96px;
  border-radius: 28px;
  background: var(--bg-deep);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.modal-enter-active { transition: all .25s; }
.modal-leave-active { transition: all .18s; }
.modal-enter-from, .modal-leave-to { opacity: 0; }
.modal-enter-from .modal-card, .modal-leave-to .modal-card { transform: scale(.96); }
</style>
