<template>
  <div class="gs-wrap" ref="root">
    <button class="gs-trigger theme-toggle" title="全局搜索 (Ctrl+K)" @click.stop="open = !open">
      <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
        <circle cx="11" cy="11" r="7"/><path d="m21 21-4.35-4.35"/>
      </svg>
    </button>

    <transition name="dropdown">
      <div v-if="open" class="gs-panel glass" @click.stop>
        <div class="gs-input-wrap">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="7"/><path d="m21 21-4.35-4.35"/></svg>
          <input v-model="keyword" ref="inputEl" class="gs-input" placeholder="搜索职位、公司、面经…" @input="onInput" />
          <span v-if="loading" class="gs-loading">搜索中…</span>
        </div>

        <div v-if="!keyword.trim()" class="gs-hint">
          <p class="font-semibold mb-1">全局搜索</p>
          <p class="text-xs" style="color:var(--text-mute)">输入关键词，跨职位、面经、公司一站式查找。按 Esc 关闭。</p>
          <div class="gs-quick mt-3 flex flex-wrap gap-2">
            <button v-for="q in quickWords" :key="q" class="gs-chip" @click="keyword = q; doSearch()">{{ q }}</button>
          </div>
        </div>

        <div v-else class="gs-results">
          <div v-for="group in groupedResults" :key="group.key" class="gs-group" v-show="group.items.length">
            <div class="gs-group-title">{{ group.label }} <span>({{ group.items.length }})</span></div>
            <router-link v-for="item in group.items" :key="item.id" :to="item.to" class="gs-item" @click="close">
              <span class="gs-item-icon" :style="{ color: group.color }">
                <svg v-if="group.key === 'jobs'" class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="2" y="7" width="20" height="14" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              </span>
              <span class="min-w-0 flex-1">
                <span class="block truncate text-sm font-medium">{{ item.title }}</span>
                <span class="block truncate text-xs" style="color:var(--text-mute)">{{ item.sub }}</span>
              </span>
              <svg class="w-4 h-4 flex-shrink-0" style="color:var(--text-mute)" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
            </router-link>
          </div>
          <div v-if="totalResults === 0 && !loading" class="gs-empty">没有找到相关内容，换个关键词试试</div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { getJobList } from '@/api/jobs'
import { getInterviewExperiences } from '@/api/interview'

const root = ref(null)
const inputEl = ref(null)
const open = ref(false)
const keyword = ref('')
const loading = ref(false)
const results = ref({ jobs: [], experiences: [] })
const quickWords = ['Java', '前端', '产品经理', '数据分析']
let timer = null

const groupedResults = computed(() => [
  { key: 'jobs', label: '职位', color: '#7c6bff', items: results.value.jobs },
  { key: 'experiences', label: '面经', color: '#22c55e', items: results.value.experiences },
])
const totalResults = computed(() => groupedResults.value.reduce((s, g) => s + g.items.length, 0))

function onInput() {
  clearTimeout(timer)
  timer = setTimeout(doSearch, 320)
}

async function doSearch() {
  const kw = keyword.value.trim()
  if (!kw) { results.value = { jobs: [], experiences: [] }; return }
  loading.value = true
  const [jobsRes, expRes] = await Promise.allSettled([
    getJobList({ keyword: kw, pageNum: 1, pageSize: 6 }),
    getInterviewExperiences({ keyword: kw, pageNum: 1, pageSize: 6 }),
  ])
  const jobList = (jobsRes.value?.data?.records || jobsRes.value?.data?.list || [])
  results.value.jobs = jobList.map((j) => ({
    id: 'j' + j.id,
    title: j.title || '职位',
    sub: [j.companyName, j.city, j.salary].filter(Boolean).join(' · '),
    to: `/jobs/${j.id}`,
  }))
  const expList = (expRes.value?.data?.records || expRes.value?.data?.list || [])
  results.value.experiences = expList.map((e) => ({
    id: 'e' + e.id,
    title: `${e.companyName || ''} ${e.jobTitle || '面经'}`.trim(),
    sub: (e.experienceContent || '').slice(0, 50),
    to: '/experience-community',
  }))
  loading.value = false
}

function close() { open.value = false; keyword.value = '' }
function onDocClick(e) { if (root.value && !root.value.contains(e.target)) close() }
function onKeydown(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); open.value = true }
  if (e.key === 'Escape') close()
}
watch(open, async (v) => { if (v) { await nextTick(); inputEl.value?.focus() } })
onMounted(() => { document.addEventListener('click', onDocClick); document.addEventListener('keydown', onKeydown) })
onBeforeUnmount(() => { document.removeEventListener('click', onDocClick); document.removeEventListener('keydown', onKeydown); clearTimeout(timer) })
</script>

<style scoped>
.gs-wrap { position: relative; display: inline-flex; }
.gs-trigger { display: inline-flex; align-items: center; justify-content: center; }
.gs-panel {
  position: absolute; top: calc(100% + 12px); right: 0;
  width: 440px; max-width: calc(100vw - 32px);
  border-radius: 18px; padding: 14px; z-index: 40;
  box-shadow: 0 24px 60px -12px var(--shadow-strong, rgba(0,0,0,.35));
}
.gs-input-wrap {
  display: flex; align-items: center; gap: 8px;
  padding: 9px 12px; border-radius: 12px;
  background: var(--bg-deep, rgba(128,128,128,.1)); color: var(--text-mute);
}
.gs-input { flex: 1; border: none; background: transparent; outline: none; color: var(--text); font-size: 14px; }
.gs-input::placeholder { color: var(--text-mute); }
.gs-loading { font-size: 11px; color: var(--brand); white-space: nowrap; }
.gs-hint { padding: 14px 6px 6px; font-size: 14px; color: var(--text); }
.gs-chip { padding: 4px 12px; border-radius: 999px; font-size: 12px; background: var(--bg-deep); color: var(--text-soft); border: 1px solid var(--glass-border); cursor: pointer; transition: all .15s; }
.gs-chip:hover { color: var(--brand); border-color: var(--brand); }
.gs-results { max-height: 420px; overflow-y: auto; padding-top: 8px; }
.gs-group { margin-bottom: 8px; }
.gs-group-title { font-size: 11px; font-weight: 700; color: var(--text-mute); padding: 6px 8px; text-transform: uppercase; letter-spacing: .05em; }
.gs-group-title span { font-weight: 400; }
.gs-item { display: flex; align-items: center; gap: 10px; padding: 9px 8px; border-radius: 10px; text-decoration: none; color: var(--text); transition: background .15s; }
.gs-item:hover { background: var(--bg-deep); }
.gs-item-icon { flex-shrink: 0; display: inline-flex; }
.gs-empty { text-align: center; padding: 30px 10px; font-size: 13px; color: var(--text-mute); }
.dropdown-enter-active, .dropdown-leave-active { transition: opacity .18s, transform .18s; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(-8px); }
</style>
