<template>
  <div class="interviews-page min-h-screen">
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
        { label: '面经', to: '/interviews' },
        { label: '投递记录', to: '/applications' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 面试经验</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">面经分享</h1>
        <p class="text-lg" style="color:var(--text-soft)">学习前人经验，知己知彼，百战不殆</p>
      </section>

      <!-- 搜索 + 筛选 -->
      <section class="reveal glass-card p-5 mb-8">
        <div class="flex flex-col md:flex-row gap-3 mb-4">
          <div class="flex-1 relative">
            <svg class="w-5 h-5 absolute left-4 top-1/2 -translate-y-1/2" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:var(--text-mute)"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input v-model="search" class="search-input" placeholder="搜索公司、职位、问题..." />
          </div>
          <select v-model="companyFilter" class="filter-select">
            <option value="">全部公司</option>
            <option v-for="c in companies" :key="c" :value="c">{{ c }}</option>
          </select>
          <select v-model="typeFilter" class="filter-select">
            <option value="">全部类型</option>
            <option value="技术">技术面</option>
            <option value="hr">HR 面</option>
            <option value="manager">主管面</option>
            <option value="group">群面</option>
          </select>
        </div>

        <!-- 公司快捷筛选 -->
        <div class="flex flex-wrap items-center gap-2 pt-4" style="border-top:1px solid var(--line)">
          <span class="text-xs font-medium mr-2" style="color:var(--text-mute)">热门公司：</span>
          <button
            v-for="c in hotCompanies"
            :key="c"
            class="hot-tag"
            :class="{ active: companyFilter === c }"
            @click="companyFilter = companyFilter === c ? '' : c"
          >{{ c }}</button>
        </div>
      </section>

      <!-- 热门面经（顶部推荐） -->
      <section v-if="activeTab === 'all' && !search && !companyFilter && !typeFilter" class="mb-10">
        <div class="reveal flex items-center gap-2 mb-5">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:#ef4444"><path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.432-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z"/></svg>
          <h3 class="font-bold text-lg">热门面经</h3>
        </div>

        <div class="grid md:grid-cols-2 gap-5">
          <article
            v-for="post in hotPosts"
            :key="post.id"
            class="reveal hot-card glass-card p-6"
            @click="openDetail(post)"
          >
            <div class="flex items-start gap-3 mb-3">
              <div class="hot-logo" :style="{ background: post.color }">{{ post.company.charAt(0) }}</div>
              <div class="flex-1 min-w-0">
                <h4 class="font-bold truncate">{{ post.title }}</h4>
                <div class="text-xs mt-1" style="color:var(--text-mute)">{{ post.company }} · {{ post.position }} · {{ post.author }}</div>
              </div>
              <span class="hot-tag-2">HOT</span>
            </div>
            <p class="text-sm leading-relaxed line-clamp-3" style="color:var(--text-soft)">{{ post.summary }}</p>
            <div class="hot-footer">
              <div class="hot-tags">
                <span v-for="t in post.tags.slice(0, 3)" :key="t" class="hot-tag-mini">{{ t }}</span>
              </div>
              <div class="hot-stats">
                <span><svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>{{ post.views }}</span>
                <span><svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M7 10v12M15 5.88 14 10h5.87a2 1.5 0 0 1-1.44 2.83l-2.53.9M3 10l3 12h8.5l3-7H7"/></svg>{{ post.likes }}</span>
              </div>
            </div>
          </article>
        </div>
      </section>

      <!-- 分类 tabs -->
      <div class="reveal flex items-center gap-2 mb-6">
        <button
          v-for="t in tabs"
          :key="t.value"
          class="tab-btn"
          :class="{ active: activeTab === t.value }"
          @click="activeTab = t.value"
        >{{ t.label }}</button>
        <div class="flex-1"></div>
        <button class="magnetic btn-brand px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-1.5" @click="showShareModal = true">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M5 12h14M12 5v14"/></svg>
          分享面经
        </button>
      </div>

      <!-- 面经列表 -->
      <div class="flex flex-col gap-4">
        <article
          v-for="post in filteredPosts"
          :key="post.id"
          class="reveal post-card glass-card p-5"
          @click="openDetail(post)"
        >
          <div class="flex items-start gap-4">
            <div class="post-logo" :style="{ background: post.color }">{{ post.company.charAt(0) }}</div>
            <div class="flex-1 min-w-0">
              <div class="flex items-start justify-between gap-3 mb-1">
                <h3 class="font-bold truncate">{{ post.title }}</h3>
                <span class="type-chip" :class="'type-' + post.type">{{ typeLabel(post.type) }}</span>
              </div>
              <div class="text-xs mb-2" style="color:var(--text-mute)">{{ post.company }} · {{ post.position }} · {{ post.author }} · {{ post.date }}</div>
              <p class="text-sm line-clamp-2 mb-3" style="color:var(--text-soft)">{{ post.summary }}</p>

              <div class="post-footer">
                <div class="post-tags">
                  <span v-for="t in post.tags.slice(0, 4)" :key="t" class="post-tag">{{ t }}</span>
                </div>
                <div class="post-stats">
                  <span><svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>{{ post.views }}</span>
                  <span><svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M7 10v12M15 5.88 14 10h5.87a2 1.5 0 0 1-1.44 2.83l-2.53.9"/></svg>{{ post.likes }}</span>
                  <span><svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>{{ post.comments }}</span>
                </div>
              </div>
            </div>
          </div>
        </article>
      </div>

      <!-- 空状态 -->
      <div v-if="!filteredPosts.length" class="empty-state reveal">
        <div class="empty-icon">
          <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">没有找到匹配的面经</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">试试调整筛选条件</p>
        <button class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="clearFilters">清除筛选</button>
      </div>

      <!-- 详情弹窗 -->
      <transition name="modal">
        <div v-if="activePost" class="modal-overlay" @click.self="activePost = null">
          <div class="modal-card-detail glass">
            <div class="modal-header">
              <div class="flex items-start gap-3">
                <div class="post-logo w-12 h-12 text-xl" :style="{ background: activePost.color }">{{ activePost.company.charAt(0) }}</div>
                <div class="flex-1 min-w-0">
                  <h2 class="text-xl font-bold">{{ activePost.title }}</h2>
                  <div class="text-xs mt-1" style="color:var(--text-mute)">{{ activePost.company }} · {{ activePost.position }} · {{ activePost.author }} · {{ activePost.date }}</div>
                </div>
                <button class="modal-close" @click="activePost = null">&times;</button>
              </div>
            </div>

            <div class="modal-tags">
              <span v-for="t in activePost.tags" :key="t" class="post-tag">{{ t }}</span>
            </div>

            <div class="modal-content">
              <div v-for="(q, i) in activePost.questions" :key="i" class="qa-block">
                <div class="qa-q">
                  <span class="qa-num">Q{{ i + 1 }}</span>
                  <span>{{ q.q }}</span>
                </div>
                <div class="qa-a">{{ q.a }}</div>
              </div>
            </div>

            <div class="modal-footer">
              <div class="modal-stats">
                <span><svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>{{ activePost.views }} 阅读</span>
                <span><svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M7 10v12M15 5.88 14 10h5.87a2 1.5 0 0 1-1.44 2.83"/></svg>{{ activePost.likes }} 赞</span>
              </div>
              <div class="flex gap-2">
                <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-1.5" @click="likePost(activePost)">
                  <svg class="w-4 h-4" :fill="activePost.liked ? 'currentColor' : 'none'" :class="{ liked: activePost.liked }" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M7 10v12M15 5.88 14 10h5.87a2 1.5 0 0 1-1.44 2.83l-2.53.9M3 10l3 12h8.5l3-7H7"/></svg>
                  {{ activePost.liked ? '已赞' : '点赞' }}
                </button>
                <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-1.5">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
                  评论
                </button>
              </div>
            </div>
          </div>
        </div>
      </transition>

      <!-- 分享面经弹窗 -->
      <transition name="modal">
        <div v-if="showShareModal" class="modal-overlay" @click.self="showShareModal = false">
          <div class="modal-card-detail glass" style="max-width: 600px;">
            <div class="modal-header">
              <div class="flex items-start justify-between gap-3">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,var(--brand) 12%,transparent);color:var(--brand)">
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 20V10"/><path d="M12 10c0-3 2-5 5-5 0 3-2 5-5 5z"/><path d="M12 13c0-2.5-1.8-4.5-4.5-4.5 0 2.5 1.8 4.5 4.5 4.5z"/></svg>
                  </div>
                  <h2 class="text-xl font-bold">分享面经</h2>
                </div>
                <button class="modal-close" @click="showShareModal = false">&times;</button>
              </div>
            </div>

            <div class="flex flex-col gap-4">
              <div class="form-field">
                <label class="form-label">标题</label>
                <input class="form-input" v-model="shareForm.title" placeholder="如：字节跳动 Java 后端一面面经" />
              </div>
              <div class="grid grid-cols-2 gap-4">
                <div class="form-field">
                  <label class="form-label">公司</label>
                  <input class="form-input" v-model="shareForm.company" placeholder="如：字节跳动" />
                </div>
                <div class="form-field">
                  <label class="form-label">职位</label>
                  <input class="form-input" v-model="shareForm.position" placeholder="如：Java 后端开发" />
                </div>
              </div>
              <div class="grid grid-cols-2 gap-4">
                <div class="form-field">
                  <label class="form-label">面试类型</label>
                  <select class="form-input" v-model="shareForm.type">
                    <option value="技术">技术面</option>
                    <option value="hr">HR 面</option>
                    <option value="manager">主管面</option>
                    <option value="group">群面</option>
                  </select>
                </div>
                <div class="form-field">
                  <label class="form-label">面试结果</label>
                  <select class="form-input" v-model="shareForm.result">
                    <option value="pass">通过</option>
                    <option value="fail">未通过</option>
                    <option value="pending">进行中</option>
                  </select>
                </div>
              </div>
              <div class="form-field">
                <label class="form-label">标签（逗号分隔）</label>
                <input class="form-input" v-model="shareForm.tagsStr" placeholder="如：Java, Spring, MySQL" />
              </div>
              <div class="form-field">
                <label class="form-label">面经内容</label>
                <textarea class="form-input form-textarea" v-model="shareForm.content" rows="6" placeholder="详细描述面试过程、遇到的问题、心得体会等..."></textarea>
              </div>
            </div>

            <div class="flex justify-end gap-3 mt-6">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showShareModal = false">取消</button>
              <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="submitShare">发布面经</button>
            </div>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getInterviewExperiences, createInterviewExperience } from '@/api/interview'
import { formatDate } from '@/utils/format'

useScrollAnimations()

const search = ref('')
const companyFilter = ref('')
const typeFilter = ref('')
const activeTab = ref('all')
const activePost = ref(null)
const showShareModal = ref(false)
const shareForm = reactive({
  title: '',
  company: '',
  position: '',
  type: '技术',
  result: 'pass',
  tagsStr: '',
  content: '',
})

const tabs = [
  { label: '全部', value: 'all' },
  { label: '技术面', value: '技术' },
  { label: 'HR 面', value: 'hr' },
  { label: '主管面', value: 'manager' },
  { label: '群面', value: 'group' },
]

const companies = computed(() => [...new Set(allPosts.map((p) => p.company).filter(Boolean))])
const hotCompanies = computed(() => companies.value.slice(0, 5))

function hashColor(str) {
  const palette = ['#5B4BE0', '#7C6BFF', '#f59e0b', '#22c55e', '#06b6d4', '#ec4899', '#8b5cf6']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return palette[h]
}

function inferType(tags, content) {
  const text = (tags || []).join(' ') + ' ' + (content || '')
  if (/HR/i.test(text)) return 'hr'
  if (/群面/.test(text)) return 'group'
  if (/主管|总监|leader|经理/i.test(text)) return 'manager'
  return '技术'
}

function normalizePost(e) {
  const tags = e.tags ? e.tags.split(/[,，;；]/).map((t) => t.trim()).filter(Boolean) : []
  const company = e.companyName || '未知公司'
  const position = e.jobTitle || '相关岗位'
  const content = e.experienceContent || ''
  return {
    id: e.id,
    company,
    position,
    title: `${company} ${position}面经`,
    author: e.authorName || '匿名用户',
    date: formatDate(e.createTime),
    color: hashColor(company),
    type: inferType(tags, content),
    hot: false,
    summary: content.replace(/\s+/g, ' ').slice(0, 80) + (content.length > 80 ? '...' : ''),
    tags: tags.length ? tags : ['面经'],
    views: 0,
    likes: 0,
    comments: 0,
    liked: false,
    rating: e.rating,
    questions: [{ q: '面经分享', a: content || '（暂无内容）' }],
  }
}

async function loadExperiences() {
  try {
    const res = await getInterviewExperiences({ page: 1, size: 100 })
    const list = (res.data && res.data.records) || []
    allPosts.splice(0, allPosts.length, ...list.map(normalizePost))
  } catch (e) {
    console.error('面经加载失败', e)
  }
}
onMounted(loadExperiences)

function typeLabel(t) {
  const m = { 技术: '技术面', hr: 'HR 面', manager: '主管面', group: '群面' }
  return m[t] || t
}

const allPosts = reactive([])

const hotPosts = computed(() => allPosts.slice(0, 4))

const filteredPosts = computed(() => {
  let r = allPosts
  if (activeTab.value !== 'all') r = r.filter(p => p.type === activeTab.value)
  if (companyFilter.value) r = r.filter(p => p.company === companyFilter.value)
  if (typeFilter.value) r = r.filter(p => p.type === typeFilter.value)
  if (search.value) {
    const q = search.value.toLowerCase()
    r = r.filter(p =>
      p.title.toLowerCase().includes(q) ||
      p.company.toLowerCase().includes(q) ||
      p.position.toLowerCase().includes(q) ||
      p.tags.some(t => t.toLowerCase().includes(q))
    )
  }
  return r
})

function openDetail(post) {
  activePost.value = post
}

function likePost(post) {
  if (post.liked) {
    post.liked = false
    post.likes--
  } else {
    post.liked = true
    post.likes++
    ElNotification({ title: '已点赞', message: '感谢你的支持', type: 'success' })
  }
}

function clearFilters() {
  search.value = ''
  companyFilter.value = ''
  typeFilter.value = ''
  activeTab.value = 'all'
}

async function submitShare() {
  if (!shareForm.company.trim()) {
    ElNotification({ title: '请填写公司', message: '公司不能为空', type: 'warning' })
    return
  }
  if (!shareForm.position.trim()) {
    ElNotification({ title: '请填写岗位', message: '面试岗位不能为空', type: 'warning' })
    return
  }
  if (!shareForm.content.trim()) {
    ElNotification({ title: '请填写内容', message: '面经内容不能为空', type: 'warning' })
    return
  }
  const tags = shareForm.tagsStr.split(/[,，]/).map(t => t.trim()).filter(Boolean)
  try {
    await createInterviewExperience({
      companyName: shareForm.company.trim(),
      jobTitle: shareForm.position.trim(),
      experienceContent: shareForm.content.trim(),
      tags: tags.join(','),
      rating: shareForm.result === 'pass' ? 5 : 3,
    })
    showShareModal.value = false
    Object.assign(shareForm, { title: '', company: '', position: '', type: '技术', result: 'pass', tagsStr: '', content: '' })
    ElNotification({ title: '发布成功', message: '面经已提交，审核通过后将对外展示', type: 'success' })
  } catch (e) {
    console.error('面经发布失败', e)
    ElNotification.error({ title: '发布失败', message: e?.result?.message || '请稍后重试' })
  }
}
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
}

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
.hot-tag:hover { border-color: var(--brand); color: var(--brand); }
.hot-tag.active { background: var(--brand); color: #fff; border-color: transparent; }

.tab-btn {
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
.tab-btn.active { background: var(--brand); color: #fff; border-color: transparent; }

.hot-card {
  cursor: pointer;
  transition: transform .3s, border-color .3s;
}
.hot-card:hover {
  transform: translateY(-3px);
  border-color: color-mix(in srgb, var(--brand) 25%, var(--glass-border));
}
.hot-logo {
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
.hot-tag-2 {
  padding: 2px 8px;
  border-radius: 6px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  font-weight: bold;
}
.hot-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}
.hot-tags { display: flex; gap: 4px; flex-wrap: wrap; }
.hot-tag-mini {
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 11px;
  background: var(--bg-deep);
  color: var(--text-soft);
}
.hot-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--text-mute);
}
.hot-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.post-card {
  cursor: pointer;
  transition: transform .3s, border-color .3s;
}
.post-card:hover {
  transform: translateY(-2px);
  border-color: color-mix(in srgb, var(--brand) 20%, var(--glass-border));
}
.post-logo {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 20px;
  flex-shrink: 0;
}
.type-chip {
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}
.type-技术 { background: color-mix(in srgb, #5B4BE0 15%, transparent); color: #5B4BE0; }
.type-hr { background: color-mix(in srgb, #ec4899 15%, transparent); color: #ec4899; }
.type-manager { background: color-mix(in srgb, #f59e0b 15%, transparent); color: #f59e0b; }
.type-group { background: color-mix(in srgb, #06b6d4 15%, transparent); color: #06b6d4; }

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.post-tags { display: flex; gap: 4px; flex-wrap: wrap; }
.post-tag {
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 11px;
  background: var(--bg-deep);
  color: var(--text-soft);
}
.post-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--text-mute);
}
.post-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.line-clamp-3 {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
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

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.5);
  backdrop-filter: blur(8px);
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-card-detail {
  width: 100%;
  max-width: 720px;
  max-height: 85vh;
  overflow-y: auto;
  padding: 28px;
  border-radius: 24px;
}
.modal-header {
  margin-bottom: 16px;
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
  flex-shrink: 0;
}
.modal-close:hover { background: var(--bg-deep); color: var(--text); }

.modal-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.modal-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.qa-block {
  padding: 16px;
  border-radius: 14px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
}
.qa-q {
  display: flex;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 8px;
  color: var(--text);
}
.qa-num {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  background: var(--brand);
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qa-a {
  font-size: 13px;
  line-height: 1.6;
  color: var(--text-soft);
  padding-left: 32px;
}

.modal-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
}
.modal-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--text-mute);
}
.modal-stats span {
  display: flex;
  align-items: center;
  gap: 6px;
}
svg.liked { color: #ef4444; }

.modal-enter-active { transition: all .25s; }
.modal-leave-active { transition: all .18s; }
.modal-enter-from, .modal-leave-to { opacity: 0; }
.modal-enter-from .modal-card-detail, .modal-leave-to .modal-card-detail { transform: scale(.96); }
</style>
