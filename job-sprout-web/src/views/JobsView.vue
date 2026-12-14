<template>
  <div class="jobs-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- 导航栏 -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="我的简历"
      action-to="/resume"
      :links="[
        { label: '首页', to: '/home' },
        { label: '职位', to: '/jobs' },
        { label: '投递记录', to: '/applications' },
        { label: '面经', to: '/interviews' },
      ]"
    />

    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 职位广场</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">发现你的下一份工作</h1>
        <p class="text-lg" style="color:var(--text-soft)">精选优质岗位，一键投递，开启你的职业旅程</p>
      </section>

      <!-- 搜索栏 -->
      <section class="reveal glass-card p-6 mb-8">
        <div class="flex flex-col md:flex-row gap-3">
          <div class="flex-1 relative">
            <svg class="w-5 h-5 absolute left-4 top-1/2 -translate-y-1/2" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:var(--text-mute)"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input
              v-model="search"
              class="search-input"
              placeholder="搜索职位、公司、技能..."
            />
          </div>
          <select v-model="cityFilter" class="filter-select">
            <option value="">全部城市</option>
            <option v-for="c in cities" :key="c" :value="c">{{ c }}</option>
          </select>
          <select v-model="salaryFilter" class="filter-select">
            <option value="">薪资不限</option>
            <option value="0-10">10K 以下</option>
            <option value="10-20">10-20K</option>
            <option value="20-30">20-30K</option>
            <option value="30-999">30K 以上</option>
          </select>
          <select v-model="expFilter" class="filter-select">
            <option value="">经验不限</option>
            <option value="应届">应届</option>
            <option value="1-3">1-3 年</option>
            <option value="3-5">3-5 年</option>
            <option value="5+">5 年以上</option>
          </select>
        </div>

        <!-- 热门标签 -->
        <div class="flex flex-wrap items-center gap-2 mt-4 pt-4" style="border-top:1px solid var(--line)">
          <span class="text-xs font-medium mr-2" style="color:var(--text-mute)">热门：</span>
          <button
            v-for="tag in hotTags"
            :key="tag"
            class="hot-tag"
            :class="{ active: activeTag === tag }"
            @click="toggleTag(tag)"
          >{{ tag }}</button>
        </div>
      </section>

      <!-- 结果统计 -->
      <div class="reveal flex items-center justify-between mb-6">
        <div class="text-sm" style="color:var(--text-soft)">
          共找到 <span class="font-bold" style="color:var(--brand)">{{ filteredJobs.length }}</span> 个职位
        </div>
        <div class="flex items-center gap-2">
          <span class="text-xs" style="color:var(--text-mute)">排序：</span>
          <select v-model="sortBy" class="filter-select text-xs py-1.5">
            <option value="newest">最新发布</option>
            <option value="salary">薪资优先</option>
            <option value="hot">热度优先</option>
          </select>
        </div>
      </div>

      <!-- 职位列表 -->
      <div class="grid md:grid-cols-2 gap-5">
        <article
          v-for="job in pagedJobs"
          :key="job.id"
          class="reveal job-list-card cursor-pointer"
          :class="{ hot: job.hot }"
          @click="goDetail(job.id)"
        >
          <div class="job-list-header">
            <div class="job-logo" :style="{ background: job.color }"><img v-if="job.companyLogo" :src="imageUrl(job.companyLogo)" alt="企业 Logo" class="w-full h-full object-cover rounded-[inherit]" /><span v-else>{{ job.company.charAt(0) }}</span></div>
            <div class="flex-1 min-w-0">
              <h3 class="font-bold text-base truncate">{{ job.title }}</h3>
              <div class="text-xs mt-1" style="color:var(--text-mute)">{{ job.company }} · {{ job.nature }}</div>
            </div>
            <div class="text-right">
              <div class="salary-text">{{ job.salary }}</div>
              <div v-if="job.hot" class="hot-badge">HOT</div>
            </div>
          </div>

          <div class="job-list-tags">
            <span v-for="tag in job.tags" :key="tag" class="job-tag">{{ tag }}</span>
          </div>

          <div class="job-list-meta">
            <div class="meta-item">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              {{ job.city }}
            </div>
            <div class="meta-item">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
              {{ job.exp }}
            </div>
            <div class="meta-item">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
              招 {{ job.hiring }} 人
            </div>
          </div>

          <div class="job-list-footer">
            <div class="text-xs" style="color:var(--text-mute)">{{ formatRelative(job.publishTime) }} 发布</div>
            <div class="flex gap-2">
              <button class="btn-ghost px-4 py-2 rounded-lg text-xs font-semibold" @click.stop="toggleFav(job)">
                <svg class="w-3.5 h-3.5" :class="{ filled: job.faved }" :fill="job.faved ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
                收藏
              </button>
              <button class="btn-chat px-4 py-2 rounded-lg text-xs font-semibold" @click.stop="chatWithCompany(job)">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
                沟通
              </button>
              <button class="magnetic btn-brand px-4 py-2 rounded-lg text-xs font-semibold" @click.stop="apply(job)">立即投递</button>
            </div>
          </div>
        </article>
      </div>

      <!-- 空状态 -->
      <div v-if="!filteredJobs.length" class="empty-state reveal">
        <div class="empty-icon">
          <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">没有找到匹配的职位</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">试试调整筛选条件或清除标签</p>
        <button class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="clearFilters">清除筛选</button>
      </div>

      <!-- 分页 -->
      <Pagination v-model:page="page" v-model:page-size="pageSize" :total="filteredJobs.length" />
    </div>
  </div>
</template>

<script setup>
import { imageUrl } from '@/api/file'
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import Pagination from '@/components/Pagination.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getJobList, applyJob, favoriteJob, unfavoriteJob } from '@/api/jobs'
import { createSessionWithCompany } from '@/api/message'
import { formatRelative } from '@/utils/format'

const router = useRouter()
useScrollAnimations()

const search = ref('')
const cityFilter = ref('')
const salaryFilter = ref('')
const expFilter = ref('')
const activeTag = ref('')
const sortBy = ref('newest')
const page = ref(1)
const pageSize = ref(8)
const loading = ref(false)

const allJobs = ref([])

// 城市与热门标签从真实职位数据动态聚合，不再写死
const cities = computed(() => {
  const s = new Set()
  allJobs.value.forEach(j => { if (j.city && j.city !== '不限') s.add(j.city) })
  return [...s].slice(0, 20)
})

const hotTags = computed(() => {
  const m = new Map()
  allJobs.value.forEach(j => j.tags.forEach(t => m.set(t, (m.get(t) || 0) + 1)))
  return [...m.entries()].sort((a, b) => b[1] - a[1]).slice(0, 8).map(e => e[0])
})

function parseTags(t) {
  if (Array.isArray(t)) return t
  if (!t) return []
  try {
    const v = JSON.parse(t)
    return Array.isArray(v) ? v : String(t).split(/[,，、]/).filter(Boolean)
  } catch {
    return String(t).split(/[,，、]/).filter(Boolean)
  }
}

function hashColor(str) {
  const palette = ['#5B4BE0', '#7C6BFF', '#f59e0b', '#22c55e', '#06b6d4', '#ec4899', '#8b5cf6', '#ef4444', '#0ea5e9', '#f97316']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return palette[h]
}

function normalizeJob(j) {
  const tags = parseTags(j.tags)
  return {
    id: j.id,
    companyId: j.companyId,
    title: j.title || '未命名职位',
    companyLogo: j.companyLogo,
    company: j.companyName || '企业',
    nature: j.nature || j.type || '全职',
    color: j.color || hashColor(j.companyName || j.title),
    salary: j.salary || (j.salaryMin && j.salaryMax ? `${j.salaryMin}-${j.salaryMax}K` : '面议'),
    salaryMin: j.salaryMin ?? null,
    salaryMax: j.salaryMax ?? null,
    city: j.city || j.location || '不限',
    exp: j.experience || '不限',
    hiring: j.hiringCount ?? 0,
    tags,
    publishTime: j.publishTime || j.createTime,
    hot: j.hot === 1 || j.hot === true,
    faved: j.isFavorited === true,
  }
}

async function loadJobs() {
  loading.value = true
  try {
    const res = await getJobList({ page: 1, pageSize: 1000 })
    const d = res.data
    const list = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    allJobs.value = list.map(normalizeJob)
  } catch (e) {
    console.error('职位列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '职位列表加载失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

function salaryFloor(job) {
  if (typeof job.salaryMin === 'number') return job.salaryMin
  const m = String(job.salary || '').match(/\d+/)
  return m ? parseInt(m[0], 10) : 0
}

const filteredJobs = computed(() => {
  let r = allJobs.value.filter(j => {
    if (search.value) {
      const q = search.value.toLowerCase()
      const match = j.title.toLowerCase().includes(q) || j.company.toLowerCase().includes(q) || j.tags.some(t => t.toLowerCase().includes(q))
      if (!match) return false
    }
    if (cityFilter.value && j.city !== cityFilter.value) return false
    if (expFilter.value && !j.exp.includes(expFilter.value)) return false
    if (salaryFilter.value) {
      const [min, max] = salaryFilter.value.split('-').map(Number)
      const floor = salaryFloor(j)
      if (floor < min || floor > max) return false
    }
    if (activeTag.value && !j.tags.includes(activeTag.value)) return false
    return true
  })

  if (sortBy.value === 'salary') {
    r = [...r].sort((a, b) => salaryFloor(b) - salaryFloor(a))
  } else if (sortBy.value === 'hot') {
    r = [...r].sort((a, b) => (b.hot ? 1 : 0) - (a.hot ? 1 : 0))
  } else {
    r = [...r].sort((a, b) => new Date(b.publishTime || 0) - new Date(a.publishTime || 0))
  }
  return r
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredJobs.value.length / pageSize.value)))
const pagedJobs = computed(() => filteredJobs.value.slice((page.value - 1) * pageSize.value, page.value * pageSize.value))

function toggleTag(tag) {
  activeTag.value = activeTag.value === tag ? '' : tag
  page.value = 1
}

async function toggleFav(job) {
  try {
    if (job.faved) {
      await unfavoriteJob(job.id)
      job.faved = false
      ElNotification({ title: '已取消收藏', message: job.title, type: 'info' })
    } else {
      await favoriteJob(job.id)
      job.faved = true
      ElNotification({ title: '已收藏', message: job.title, type: 'success' })
    }
  } catch (e) {
    console.error('收藏操作失败', e)
    ElNotification.error({ title: '操作失败', message: '收藏操作失败，请稍后重试' })
  }
}

async function apply(job) {
  try {
    await applyJob(job.id, {})
    ElNotification({ title: '投递成功', message: `已投递「${job.title}」- ${job.company}`, type: 'success' })
  } catch (e) {
    console.error('投递失败', e)
    ElNotification.error({ title: '投递失败', message: e?.result?.message || e?.message || '请稍后重试' })
  }
}

async function chatWithCompany(job) {
  if (!job.companyId) {
    ElNotification.error({ title: '无法沟通', message: '该职位未关联企业' })
    return
  }
  try {
    const res = await createSessionWithCompany(job.companyId)
    const session = res.data
    // 把职位上下文交给聊天页展示（无需投递即可沟通）
    try {
      sessionStorage.setItem('chatJobContext', JSON.stringify({
        sessionId: session.id,
        job: { title: job.title, company: job.company, city: job.city, salary: job.salary },
      }))
    } catch { /* sessionStorage 不可用时忽略 */ }
    router.push({ path: '/chat', query: { session: session.id } })
  } catch (e) {
    console.error('建立会话失败', e)
    const msg = e?.result?.message || e?.response?.data?.message || e?.message
    if (e?.response?.status === 401 || msg?.includes('登录')) {
      ElNotification.warning({ title: '请先登录', message: '登录后再与企业沟通' })
      router.push({ path: '/login', query: { redirect: '/jobs' } })
    } else {
      ElNotification.error({ title: '沟通失败', message: msg || '请稍后重试' })
    }
  }
}

function clearFilters() {
  search.value = ''
  cityFilter.value = ''
  salaryFilter.value = ''
  expFilter.value = ''
  activeTag.value = ''
  page.value = 1
}

function goDetail(id) {
  router.push(`/jobs/${id}`)
}

onMounted(loadJobs)
</script>

<style scoped>
.search-input {
  width: 100%;
  padding: 12px 16px 12px 44px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  font-size: 14px;
  color: var(--text);
  outline: none;
  transition: border-color .2s;
}
.search-input:focus { border-color: var(--brand); }

.filter-select {
  padding: 12px 16px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  font-size: 14px;
  color: var(--text);
  outline: none;
  cursor: pointer;
  transition: border-color .2s;
}
.filter-select:hover { border-color: var(--brand); }

.hot-tag {
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.hot-tag:hover {
  border-color: var(--brand);
  color: var(--brand);
}
.hot-tag.active {
  background: var(--brand);
  color: #fff;
  border-color: transparent;
}

.btn-chat {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  border: 1px solid color-mix(in srgb, var(--brand) 35%, transparent);
  color: var(--brand);
  transition: all .2s;
}
.btn-chat:hover {
  background: color-mix(in srgb, var(--brand) 16%, transparent);
  border-color: var(--brand);
  transform: translateY(-1px);
}

.job-list-card {
  position: relative;
  padding: 24px;
  border-radius: 20px;
  background: var(--glass-bg);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
  transition: transform .4s cubic-bezier(.16,1,.3,1), box-shadow .4s, border-color .4s;
  will-change: transform;
}
.job-list-card:hover {
  transform: translateY(-4px);
  border-color: color-mix(in srgb, var(--brand) 30%, var(--glass-border));
  box-shadow: 0 20px 50px -12px var(--shadow-strong);
}
.job-list-card.hot::before {
  content: '';
  position: absolute;
  top: 0; right: 0;
  width: 80px;
  height: 80px;
  background: radial-gradient(circle at top right, color-mix(in srgb, var(--brand) 20%, transparent), transparent 70%);
  border-top-right-radius: 20px;
  pointer-events: none;
}

.job-list-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}
.job-logo {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 18px;
  flex-shrink: 0;
}
.salary-text {
  font-size: 16px;
  font-weight: 800;
  color: var(--brand);
}
html.dark .salary-text { color: var(--accent); }
.hot-badge {
  display: inline-block;
  margin-top: 4px;
  padding: 1px 8px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  font-weight: bold;
}

.job-list-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 14px;
}
.job-tag {
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
}

.job-list-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-mute);
}

.job-list-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14px;
  border-top: 1px solid var(--line);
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

.page-btn {
  min-width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  color: var(--text);
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all .15s;
}
.page-btn:hover:not(:disabled) {
  border-color: var(--brand);
  color: var(--brand);
}
.page-btn.active {
  background: var(--brand);
  color: #fff;
  border-color: transparent;
}
.page-btn:disabled {
  opacity: .4;
  cursor: not-allowed;
}

svg.filled { color: #ef4444; }
</style>
