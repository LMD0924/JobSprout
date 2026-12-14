<template>
  <div class="cc-wrap" ref="root">
    <button type="button" class="chat-icon-btn" title="发送卡片" @click.stop="open = !open">
      <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
        <rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 10h18M8 15h4"/>
      </svg>
    </button>
    <transition name="dropdown">
      <div v-if="open" class="cc-panel glass" @click.stop>
        <div class="cc-title">发送{{ type === 'job' ? '职位' : '简历' }}卡片</div>
        <div v-if="loading" class="cc-loading">加载中…</div>
        <div v-else-if="!items.length" class="cc-empty">暂无可发送的{{ type === 'job' ? '职位' : '简历' }}</div>
        <div v-else class="cc-list">
          <button v-for="item in items" :key="item.id" class="cc-item" @click="pick(item)">
            <span class="cc-item-icon">
              <svg v-if="type === 'job'" class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="2" y="7" width="20" height="14" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
              <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
            </span>
            <span class="min-w-0 flex-1 text-left">
              <span class="block truncate text-sm font-medium">{{ item.title }}</span>
              <span class="block truncate text-xs" style="color:var(--text-mute)">{{ item.sub }}</span>
            </span>
          </button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { getCompanyJobs } from '@/api/company'
import { getMyResume } from '@/api/resume'

const props = defineProps({
  type: { type: String, default: 'job' }, // 'job' | 'resume'
  disabled: Boolean,
})
const emit = defineEmits(['pick'])
const root = ref(null)
const open = ref(false)
const loading = ref(false)
const items = ref([])

async function load() {
  loading.value = true
  try {
    if (props.type === 'job') {
      const res = await getCompanyJobs({ pageNum: 1, pageSize: 30 })
      const list = res?.data?.records || res?.data?.list || []
      items.value = list.map((j) => ({
        id: j.id,
        title: j.title || '职位',
        sub: [j.salary, j.city, j.status === 1 ? '招聘中' : ''].filter(Boolean).join(' · '),
        raw: { jobId: j.id, title: j.title, salary: j.salary, company: j.companyName, city: j.city },
      }))
    } else {
      const res = await getMyResume()
      const list = Array.isArray(res?.data) ? res.data : (res?.data?.records || (res?.data ? [res.data] : []))
      items.value = list.map((r) => ({
        id: r.id,
        title: r.realName || '我的简历',
        sub: [r.education, r.school, r.major].filter(Boolean).join(' · '),
        raw: { resumeId: r.id, name: r.realName || '我的简历', education: r.education, school: r.school },
      }))
    }
  } catch { items.value = [] }
  loading.value = false
}
function pick(item) {
  emit('pick', { type: props.type === 'job' ? 'job-card' : 'resume-card', data: item.raw })
  open.value = false
}
function onDocClick(e) { if (root.value && !root.value.contains(e.target)) open.value = false }
onMounted(() => { document.addEventListener('click', onDocClick); load() })
onBeforeUnmount(() => document.removeEventListener('click', onDocClick))
</script>

<style scoped>
.cc-wrap { position: relative; display: inline-flex; }
.chat-icon-btn { width: 36px; height: 36px; border-radius: 10px; border: none; display: flex; align-items: center; justify-content: center; color: var(--text-soft); background: transparent; cursor: pointer; transition: all .15s; }
.chat-icon-btn:hover:not(:disabled) { background: var(--bg-deep); color: var(--brand); }
.cc-panel { position: absolute; bottom: calc(100% + 10px); left: 0; width: 280px; max-width: calc(100vw - 32px); padding: 12px; border-radius: 14px; z-index: 30; box-shadow: 0 18px 50px -12px var(--shadow-strong, rgba(0,0,0,.3)); }
.cc-title { font-size: 12px; font-weight: 700; color: var(--text-mute); padding: 2px 4px 10px; }
.cc-loading, .cc-empty { font-size: 12px; color: var(--text-mute); text-align: center; padding: 16px; }
.cc-list { max-height: 260px; overflow-y: auto; }
.cc-item { width: 100%; display: flex; align-items: center; gap: 10px; padding: 8px; border-radius: 9px; border: none; background: transparent; color: var(--text); cursor: pointer; transition: background .15s; }
.cc-item:hover { background: var(--bg-deep); }
.cc-item-icon { color: var(--brand); display: inline-flex; flex-shrink: 0; }
.dropdown-enter-active, .dropdown-leave-active { transition: opacity .18s, transform .18s; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(8px); }
</style>
