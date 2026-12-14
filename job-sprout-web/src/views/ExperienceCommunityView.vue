<template>
  <div class="exp-community-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="浏览职位"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '职位', to: '/jobs' },
        { label: '面经分享', to: '/interviews' },
        { label: '面经社区', to: '/experience-community' },
        { label: '投递记录', to: '/applications' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-8">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 面经社区</div>
        <div class="flex flex-col md:flex-row md:items-end justify-between gap-5">
          <div>
            <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">面经社区</h1>
            <p class="text-lg" style="color:var(--text-soft)">真实面试经验，助你从容应对每一场面试</p>
          </div>
          <button class="magnetic btn-brand px-5 py-3 rounded-xl text-sm font-semibold flex items-center justify-center gap-2 flex-shrink-0" @click="openShare">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14" /></svg>
            分享面经
          </button>
        </div>
      </section>

      <!-- 搜索 + 标签云 -->
      <section class="reveal glass-card p-5 mb-8">
        <div class="relative">
          <svg class="w-5 h-5 absolute left-4 top-1/2 -translate-y-1/2" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:var(--text-mute)"><circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" /></svg>
          <input v-model="search" class="search-input" placeholder="搜索公司、职位、标签或面经内容..." />
          <button v-if="search" class="clear-search" aria-label="清除搜索" @click="search = ''">×</button>
        </div>
        <div v-if="tagCloud.length" class="flex flex-wrap items-center gap-2 pt-4 mt-4" style="border-top:1px solid var(--line)">
          <span class="text-xs font-medium mr-2 flex items-center gap-1" style="color:var(--text-mute)">
            <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20.59 13.41 12 22l-9-9V3h10l7.59 7.59a2 2 0 0 1 0 2.82z" /><line x1="7" y1="7" x2="7.01" y2="7" /></svg>
            标签筛选
          </span>
          <button class="cloud-tag" :class="{ active: !activeTag }" @click="activeTag = ''">全部</button>
          <button v-for="t in tagCloud" :key="t.tag" class="cloud-tag" :class="{ active: activeTag === t.tag }" @click="activeTag = activeTag === t.tag ? '' : t.tag">
            {{ t.tag }} <span class="cloud-count">{{ t.count }}</span>
          </button>
        </div>
      </section>

      <!-- 列表标题 -->
      <div class="reveal flex items-center justify-between mb-5">
        <h2 class="font-bold text-lg">全部面经 <span class="text-sm font-normal" style="color:var(--text-mute)">共 {{ filteredPosts.length }} 篇</span></h2>
        <button class="text-xs font-semibold px-3 py-1.5 rounded-lg" style="color:var(--brand);background:color-mix(in srgb,var(--brand) 10%,transparent)" @click="loadList">刷新</button>
      </div>

      <!-- 加载态 -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-20 glass-card rounded-2xl" style="color:var(--text-mute)">
        <div class="loading-ring"></div>
        <p class="mt-4 text-sm">面经加载中...</p>
      </div>

      <!-- 错误态 -->
      <div v-else-if="loadError" class="empty-state reveal glass-card rounded-2xl">
        <div class="empty-icon">
          <svg class="w-14 h-14" fill="none" stroke="currentColor" stroke-width="1.4" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10" /><line x1="12" y1="8" x2="12" y2="12" /><line x1="12" y1="16" x2="12.01" y2="16" /></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">加载失败</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">网络异常，请稍后重试</p>
        <button class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="loadList">重新加载</button>
      </div>

      <template v-else>
        <!-- 面经卡片列表 -->
        <div class="flex flex-col gap-4">
          <article v-for="post in filteredPosts" :key="post.id" class="reveal exp-card glass-card p-5 md:p-6">
            <div class="flex items-start gap-4">
              <div class="exp-logo" :style="{ background: hashColor(post.company) }">{{ post.company.charAt(0) }}</div>
              <div class="flex-1 min-w-0">
                <div class="flex flex-col md:flex-row md:items-start justify-between gap-2">
                  <div class="min-w-0">
                    <h3 class="font-bold text-lg truncate">{{ post.position }}面经</h3>
                    <div class="text-xs mt-1 flex flex-wrap items-center gap-x-2 gap-y-1" style="color:var(--text-mute)">
                      <span>{{ post.company }}</span><span>·</span><span>{{ post.author }}</span><span>·</span><span>{{ post.time }}</span>
                    </div>
                  </div>
                  <div class="flex items-center gap-2 flex-shrink-0">
                    <div class="stars" :title="post.rating ? `评分 ${post.rating} / 5` : '暂无评分'">
                      <svg v-for="n in 5" :key="n" class="w-4 h-4" :fill="n <= post.rating ? '#f59e0b' : 'none'" stroke="#f59e0b" stroke-width="1.6" viewBox="0 0 24 24"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z" /></svg>
                    </div>
                    <span class="text-xs font-bold" style="color:#f59e0b">{{ post.rating ? post.rating + '.0' : '—' }}</span>
                  </div>
                </div>

                <!-- 内容摘要 / 展开全文 -->
                <div class="mt-4">
                  <p class="exp-content text-sm leading-relaxed" :class="{ 'clamp-3': !post.expanded, 'is-expanded': post.expanded }" style="color:var(--text-soft)">{{ post.content || '（作者暂未填写面经内容）' }}</p>
                  <button v-if="post.content.length > 90" class="link-btn mt-1" @click="expandContent(post)">
                    {{ post.expanded ? '收起' : '展开全文' }}
                    <svg class="w-3 h-3 inline -mt-0.5 transition-transform" :class="{ 'rotate-180': post.expanded }" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m6 9 6 6 6-6" /></svg>
                  </button>
                </div>

                <!-- 标签 -->
                <div v-if="post.tags.length" class="flex flex-wrap gap-2 mt-3">
                  <button v-for="tag in post.tags" :key="tag" class="post-tag" :class="{ active: activeTag === tag }" @click="activeTag = activeTag === tag ? '' : tag"># {{ tag }}</button>
                </div>

                <!-- 操作栏 -->
                <div class="exp-footer mt-4 pt-4 flex flex-wrap items-center justify-between gap-3" style="border-top:1px solid var(--line)">
                  <div class="flex items-center gap-1">
                    <button class="stat-action" :class="{ liked: post.liked }" :disabled="post.likeLoading" @click="toggleLike(post)">
                      <svg class="w-4 h-4" :fill="post.liked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M7 10v11M15 5.9 14 10h5.9a2 1.5 0 0 1-1.5 2.8L15.9 14H4V10h5l1-5.5z" /></svg>
                      {{ post.liked ? '已赞' : '点赞' }} {{ post.likeCount }}
                    </button>
                    <button class="stat-action" :class="{ active: post.commentsOpen }" @click="toggleComments(post)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" /></svg>
                      评论 {{ post.commentCount }}
                    </button>
                    <span class="stat-static">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" /><circle cx="12" cy="12" r="3" /></svg>
                      {{ post.viewCount }} 浏览
                    </span>
                  </div>
                  <span class="text-[11px]" style="color:var(--text-mute)">发布于 {{ post.time }}</span>
                </div>

                <!-- 评论区 -->
                <div v-if="post.commentsOpen" class="comment-panel mt-4">
                  <div v-if="post.commentLoading" class="text-center py-4 text-xs" style="color:var(--text-mute)">评论加载中...</div>
                  <template v-else>
                    <div v-if="!post.comments.length" class="text-center py-4 text-xs" style="color:var(--text-mute)">还没有评论，来说说你的看法吧</div>
                    <div v-for="c in post.comments" :key="c.id || c.time + c.content" class="comment-item">
                      <div class="comment-avatar">{{ c.author.charAt(0) }}</div>
                      <div class="min-w-0 flex-1">
                        <div class="flex items-center justify-between gap-2">
                          <span class="text-xs font-semibold">{{ c.author }}</span>
                          <span class="text-[11px]" style="color:var(--text-mute)">{{ c.time }}</span>
                        </div>
                        <p class="text-sm mt-1 leading-relaxed" style="color:var(--text-soft)">{{ c.content }}</p>
                      </div>
                    </div>
                    <div class="comment-compose mt-3 flex gap-2">
                      <input v-model="post.commentDraft" class="form-input flex-1" placeholder="写下你的评论，按回车发送..." @keyup.enter="submitComment(post)" />
                      <button class="btn-brand px-4 rounded-xl text-xs font-semibold flex-shrink-0" :disabled="post.commentSubmitting" @click="submitComment(post)">发送</button>
                    </div>
                  </template>
                </div>
              </div>
            </div>
          </article>
        </div>

        <!-- 空状态 -->
        <div v-if="!filteredPosts.length" class="empty-state reveal glass-card rounded-2xl">
          <div class="empty-icon">
            <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" /></svg>
          </div>
          <h3 class="text-xl font-bold mt-4">{{ posts.length ? '没有找到匹配的面经' : '还没有面经' }}</h3>
          <p class="text-sm mt-2" style="color:var(--text-mute)">{{ posts.length ? '试试调整搜索词或筛选标签' : '成为第一个分享面试经验的人吧' }}</p>
          <button v-if="posts.length" class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="clearFilters">清除筛选</button>
          <button v-else class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="openShare">分享面经</button>
        </div>
      </template>
    </div>

    <!-- 发布面经对话框 -->
    <el-dialog
      v-model="shareVisible"
      title="分享面经"
      width="600px"
      class="exp-dialog"
      modal-class="exp-dialog-modal"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="flex flex-col gap-4">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div class="form-field">
            <label class="form-label">公司名 <span class="req">*</span></label>
            <input v-model="shareForm.companyName" class="form-input" placeholder="如：字节跳动" />
          </div>
          <div class="form-field">
            <label class="form-label">职位 <span class="req">*</span></label>
            <input v-model="shareForm.jobTitle" class="form-input" placeholder="如：Java 后端开发" />
          </div>
        </div>
        <div class="form-field">
          <label class="form-label">面经内容 <span class="req">*</span></label>
          <textarea v-model="shareForm.content" class="form-input form-textarea" rows="6" placeholder="详细描述面试流程、遇到的问题和心得体会..."></textarea>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4 items-center">
          <div class="form-field">
            <label class="form-label mb-2 block">难度评分</label>
            <el-rate v-model="shareForm.rating" :max="5" />
          </div>
          <div class="form-field flex items-center justify-between gap-3 md:pt-6">
            <div>
              <label class="form-label mb-0">匿名发布</label>
              <p class="text-[11px] mt-1" style="color:var(--text-mute)">开启后将显示为「匿名用户」</p>
            </div>
            <el-switch v-model="shareForm.isAnonymous" />
          </div>
        </div>
        <div class="form-field">
          <label class="form-label">标签（逗号分隔）</label>
          <input v-model="shareForm.tagsStr" class="form-input" placeholder="如：Java, Spring, 一面" />
        </div>
      </div>
      <template #footer>
        <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="shareVisible = false">取消</button>
        <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" :disabled="submitting" @click="submitShare">
          {{ submitting ? '发布中...' : '发布面经' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getInterviewExperiences, createInterviewExperience } from '@/api/interview'
import { toggleExpLike, getExpComments, postExpComment, viewExp } from '@/api/boost'
import { formatRelative } from '@/utils/format'

useScrollAnimations()

const loading = ref(true)
const loadError = ref(false)
const search = ref('')
const activeTag = ref('')
const posts = ref([])
const viewedIds = new Set()

const shareVisible = ref(false)
const submitting = ref(false)
const shareForm = reactive({
  companyName: '',
  jobTitle: '',
  content: '',
  rating: 4,
  tagsStr: '',
  isAnonymous: false,
})

function num(v, fallback = 0) {
  const n = Number(v)
  return Number.isFinite(n) ? n : fallback
}

function splitTags(t) {
  if (Array.isArray(t)) return t.map((x) => String(x).trim()).filter(Boolean)
  if (!t) return []
  return String(t).split(/[,，;；、]/).map((s) => s.trim()).filter(Boolean)
}

function hashColor(str) {
  const palette = ['#5B4BE0', '#7C6BFF', '#f59e0b', '#22c55e', '#06b6d4', '#ec4899', '#8b5cf6']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return palette[h]
}

function normalizePost(e) {
  const anonymous = e.isAnonymous === 1 || e.isAnonymous === true || e.isAnonymous === '1'
  const content = e.experienceContent || e.content || ''
  return {
    id: e.id,
    company: e.companyName || e.company || '未知公司',
    position: e.jobTitle || e.position || '相关岗位',
    rating: Math.min(5, Math.max(0, num(e.rating))),
    content,
    tags: splitTags(e.tags),
    author: anonymous ? '匿名用户' : (e.authorName || e.nickname || e.userName || '匿名用户'),
    time: formatRelative(e.createTime || e.createdAt),
    likeCount: Math.max(0, num(e.likeCount ?? e.likes)),
    commentCount: Math.max(0, num(e.commentCount ?? e.comments)),
    viewCount: Math.max(0, num(e.viewCount ?? e.views)),
    liked: Boolean(e.liked ?? e.isLiked),
    expanded: false,
    commentsOpen: false,
    commentsLoaded: false,
    comments: [],
    commentDraft: '',
    commentLoading: false,
    commentSubmitting: false,
    likeLoading: false,
  }
}

function toArray(d) {
  if (Array.isArray(d)) return d
  if (d && Array.isArray(d.records)) return d.records
  if (d && Array.isArray(d.list)) return d.list
  return []
}

async function loadList() {
  loading.value = true
  loadError.value = false
  try {
    const res = await getInterviewExperiences({ page: 1, size: 100 })
    posts.value = toArray(res && res.data).map(normalizePost)
  } catch (e) {
    console.error('面经加载失败', e)
    loadError.value = true
    ElNotification.error({ title: '加载失败', message: e?.result?.message || '面经列表加载失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

const filteredPosts = computed(() => {
  let r = posts.value
  const q = search.value.trim().toLowerCase()
  if (q) {
    r = r.filter((p) => [p.company, p.position, p.author, p.content, ...p.tags]
      .some((v) => String(v || '').toLowerCase().includes(q)))
  }
  if (activeTag.value) r = r.filter((p) => p.tags.includes(activeTag.value))
  return r
})

const tagCloud = computed(() => {
  const map = new Map()
  posts.value.forEach((p) => p.tags.forEach((t) => map.set(t, (map.get(t) || 0) + 1)))
  return [...map.entries()].sort((a, b) => b[1] - a[1]).slice(0, 14).map(([tag, count]) => ({ tag, count }))
})

function clearFilters() {
  search.value = ''
  activeTag.value = ''
}

// 浏览数：展开全文即视为进入详情，每篇每次会话只计数一次
function recordView(post) {
  if (viewedIds.has(post.id)) return
  viewedIds.add(post.id)
  post.viewCount += 1
  viewExp(post.id).catch((e) => console.error('浏览数上报失败', e))
}

function expandContent(post) {
  post.expanded = !post.expanded
  if (post.expanded) recordView(post)
}

async function toggleLike(post) {
  if (post.likeLoading) return
  post.likeLoading = true
  try {
    const res = await toggleExpLike(post.id)
    const d = res && res.data
    let liked
    let count
    if (typeof d === 'boolean') {
      liked = d
      count = post.likeCount + (liked ? 1 : -1)
    } else if (d && typeof d === 'object') {
      liked = d.liked ?? d.isLiked ?? !post.liked
      count = num(d.likeCount ?? d.likes ?? d.count, post.likeCount + (liked ? 1 : -1))
    } else {
      liked = !post.liked
      count = post.likeCount + (liked ? 1 : -1)
    }
    post.liked = Boolean(liked)
    post.likeCount = Math.max(0, count)
  } catch (e) {
    console.error('点赞失败', e)
    ElNotification.error({ title: '操作失败', message: e?.result?.message || '点赞失败，请稍后重试' })
  } finally {
    post.likeLoading = false
  }
}

function normalizeComment(c) {
  return {
    id: c.id,
    author: c.authorName || c.userName || c.nickname || '匿名用户',
    content: c.content || c.comment || '',
    time: formatRelative(c.createTime || c.createdAt),
  }
}

async function loadComments(post) {
  post.commentLoading = true
  try {
    const res = await getExpComments(post.id)
    post.comments = toArray(res && res.data).map(normalizeComment)
    post.commentsLoaded = true
  } catch (e) {
    console.error('评论加载失败', e)
    ElNotification.error({ title: '加载失败', message: e?.result?.message || '评论加载失败，请稍后重试' })
  } finally {
    post.commentLoading = false
  }
}

async function toggleComments(post) {
  post.commentsOpen = !post.commentsOpen
  if (post.commentsOpen && !post.commentsLoaded) await loadComments(post)
}

async function submitComment(post) {
  const content = String(post.commentDraft || '').trim()
  if (!content) {
    ElNotification.warning({ title: '请输入评论内容' })
    return
  }
  post.commentSubmitting = true
  try {
    const res = await postExpComment(post.id, { content })
    const d = res && res.data
    if (d && typeof d === 'object' && (d.content || d.comment)) {
      post.comments.unshift(normalizeComment(d))
    } else {
      await loadComments(post)
    }
    post.commentCount += 1
    post.commentDraft = ''
    ElNotification.success({ title: '评论成功' })
  } catch (e) {
    console.error('评论发布失败', e)
    ElNotification.error({ title: '评论失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    post.commentSubmitting = false
  }
}

function openShare() {
  Object.assign(shareForm, { companyName: '', jobTitle: '', content: '', rating: 4, tagsStr: '', isAnonymous: false })
  shareVisible.value = true
}

async function submitShare() {
  if (!shareForm.companyName.trim()) {
    ElNotification.warning({ title: '请填写公司名' })
    return
  }
  if (!shareForm.jobTitle.trim()) {
    ElNotification.warning({ title: '请填写职位' })
    return
  }
  if (!shareForm.content.trim()) {
    ElNotification.warning({ title: '请填写面经内容' })
    return
  }
  submitting.value = true
  try {
    await createInterviewExperience({
      companyName: shareForm.companyName.trim(),
      jobTitle: shareForm.jobTitle.trim(),
      experienceContent: shareForm.content.trim(),
      rating: shareForm.rating,
      tags: splitTags(shareForm.tagsStr).join(','),
      isAnonymous: shareForm.isAnonymous ? 1 : 0,
    })
    shareVisible.value = false
    ElNotification.success({ title: '发布成功', message: '面经已提交，审核通过后将对外展示' })
    await loadList()
  } catch (e) {
    console.error('面经发布失败', e)
    ElNotification.error({ title: '发布失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    submitting.value = false
  }
}

onMounted(loadList)
</script>

<style scoped>
.search-input {
  width: 100%;
  padding: 12px 44px 12px 44px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  font-size: 14px;
  color: var(--text);
  outline: none;
}
.search-input:focus { border-color: var(--brand); }
.clear-search {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  width: 22px;
  height: 22px;
  border-radius: 50%;
  font-size: 16px;
  line-height: 1;
  color: var(--text-mute);
  background: var(--card-soft);
}
.clear-search:hover { color: var(--text); }

.cloud-tag {
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.cloud-tag:hover { border-color: var(--brand); color: var(--brand); }
.cloud-tag.active { background: var(--brand); color: #fff; border-color: transparent; }
.cloud-count { opacity: .65; font-size: 11px; margin-left: 2px; }

.exp-card { transition: transform .3s, border-color .3s; }
.exp-card:hover { transform: translateY(-2px); border-color: color-mix(in srgb, var(--brand) 22%, var(--glass-border)); }
.exp-logo {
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
.stars { display: flex; align-items: center; gap: 1px; }

.exp-content { white-space: pre-wrap; overflow-wrap: anywhere; }
.clamp-3 {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.link-btn {
  color: var(--brand);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}
.link-btn:hover { text-decoration: underline; }

.post-tag {
  padding: 3px 9px;
  border-radius: 7px;
  font-size: 11px;
  background: var(--bg-deep);
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.post-tag:hover, .post-tag.active { background: color-mix(in srgb, var(--brand) 14%, transparent); color: var(--brand); }

.stat-action, .stat-static {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 10px;
  border-radius: 9px;
  font-size: 12px;
  color: var(--text-mute);
}
button.stat-action { cursor: pointer; transition: all .15s; }
button.stat-action:hover { background: var(--bg-deep); color: var(--text-soft); }
.stat-action.active { color: var(--brand); background: color-mix(in srgb, var(--brand) 10%, transparent); }
.stat-action.liked { color: #ef4444; }
.stat-action:disabled { opacity: .6; cursor: wait; }

.comment-panel {
  padding: 14px;
  border-radius: 14px;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
}
.comment-item { display: flex; gap: 10px; padding: 10px 0; }
.comment-item + .comment-item { border-top: 1px solid var(--line); }
.comment-avatar {
  width: 30px;
  height: 30px;
  border-radius: 10px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, var(--brand), var(--accent));
}
.comment-compose .form-input { padding: 9px 14px; font-size: 13px; }

.form-field { display: flex; flex-direction: column; }
.form-label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 8px; color: var(--text); }
.form-label .req { color: #ef4444; }
.form-textarea { resize: vertical; line-height: 1.6; }

.empty-state { text-align: center; padding: 70px 20px; color: var(--text-mute); }
.empty-icon {
  width: 88px;
  height: 88px;
  border-radius: 26px;
  background: var(--bg-deep);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.loading-ring {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 3px solid var(--card-border);
  border-top-color: var(--brand);
  animation: spin .8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

:deep(.exp-dialog) {
  border-radius: 20px !important;
  background: var(--glass-bg-strong) !important;
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border) !important;
  box-shadow: var(--glass-shadow);
}
:deep(.exp-dialog .el-dialog__header) { padding: 20px 24px 10px; margin-right: 0; }
:deep(.exp-dialog .el-dialog__title) { font-weight: 800; color: var(--text); }
:deep(.exp-dialog .el-dialog__body) { padding: 8px 24px 12px; }
:deep(.exp-dialog .el-dialog__footer) { padding: 8px 24px 20px; }
:deep(.exp-dialog-modal) { backdrop-filter: blur(6px); }

@media (max-width: 640px) {
  .exp-logo { width: 40px; height: 40px; font-size: 17px; border-radius: 12px; }
  :deep(.exp-dialog) { width: calc(100% - 24px) !important; margin: 12px !important; }
}
</style>
