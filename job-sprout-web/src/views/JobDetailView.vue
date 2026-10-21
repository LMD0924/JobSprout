<template>
  <div class="job-detail-page">
    <!-- Background decorations -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- Navigation Bar -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="返回职位列表"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '职位列表', to: '/jobs' },
        { label: '投递记录', to: '/applications' },
        { label: '消息', to: '/messages' },
      ]"
    />

    <!-- Main content -->
    <main class="job-detail-container">
      <!-- Job Header Card -->
      <section ref="headerRef" class="glass-card job-header reveal">
        <div class="header-top">
          <div class="company-logo">
            <img v-if="job.companyLogo" :src="imageUrl(job.companyLogo)" alt="企业 Logo" class="w-full h-full object-cover rounded-[inherit]" /><span v-else class="logo-text">{{ job.companyAbbr }}</span>
          </div>
          <div class="header-main">
            <h1 class="job-title">{{ job.title }}</h1>
            <div class="job-meta-row">
              <span class="salary">{{ job.salary }}</span>
              <span class="meta-tag">
                <svg class="meta-icon" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M17.657 16.657L13.414 20.9a2 2 0 01-2.828 0l-4.243-4.243a8 8 0 1111.314 0z" />
                  <circle cx="12" cy="10" r="3" stroke-linecap="round" stroke-linejoin="round" />
                </svg>
                {{ job.location }}
              </span>
              <span class="meta-tag">
                <svg class="meta-icon" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M21 13.255A23.931 23.931 0 0112 1a23.931 23.931 0 01-9 12.255" />
                  <path stroke-linecap="round" stroke-linejoin="round" d="M3 20a9 9 0 0118 0" />
                </svg>
                {{ job.experience }}
              </span>
              <span class="meta-tag">
                <svg class="meta-icon" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M12 14l9-5-9-5-9 5 9 5z" />
                  <path stroke-linecap="round" stroke-linejoin="round" d="M12 14l6.16-3.422a12.083 12.083 0 01.665 6.479A11.952 11.952 0 0012 20.055a11.952 11.952 0 00-6.824-2.998 12.078 12.078 0 01.665-6.479L12 14z" />
                </svg>
                {{ job.education }}
              </span>
            </div>
          </div>
          <button class="btn-brand apply-btn-top" :disabled="applying || !job.id" @click="handleApply">立即投递</button>
        </div>
        <div class="header-bottom">
          <div class="company-line">
            <span class="company-name">{{ job.company }}</span>
            <span class="dot">·</span>
            <span class="industry">{{ job.industry }}</span>
            <span class="dot">·</span>
            <span class="size">{{ job.companySize }}</span>
          </div>
          <span class="publish-time">发布于 {{ job.publishTime }}</span>
        </div>
      </section>

      <!-- Two column layout -->
      <div class="job-layout">
        <!-- Left column: job description + requirements -->
        <div class="left-column">
          <!-- Job Description -->
          <section ref="descRef" class="glass-card detail-section reveal">
            <h2 class="section-title">职位描述</h2>
            <div v-if="job.responsibilities.length" class="desc-block">
              <h3 class="block-title">岗位职责</h3>
              <ul class="block-list">
                <li v-for="(item, idx) in job.responsibilities" :key="`r-${idx}`">{{ item }}</li>
              </ul>
            </div>
            <div v-if="job.requirements.length" class="desc-block">
              <h3 class="block-title">任职要求</h3>
              <ul class="block-list">
                <li v-for="(item, idx) in job.requirements" :key="`q-${idx}`">{{ item }}</li>
              </ul>
            </div>
            <div v-if="job.bonus.length" class="desc-block">
              <h3 class="block-title">加分项</h3>
              <ul class="block-list">
                <li v-for="(item, idx) in job.bonus" :key="`b-${idx}`">{{ item }}</li>
              </ul>
            </div>
            <p v-if="!job.responsibilities.length && !job.requirements.length && !job.bonus.length" class="text-sm" style="color:var(--text-mute)">暂无详细职位描述，可直接咨询企业了解更多</p>
          </section>
        </div>

        <!-- Right column: company info + similar jobs -->
        <div class="right-column">
          <!-- Company Info Card -->
          <section ref="companyRef" class="glass-card company-card reveal">
            <div class="company-head">
              <div class="company-logo-lg">
                <img v-if="job.companyLogo" :src="imageUrl(job.companyLogo)" alt="企业 Logo" class="w-full h-full object-cover rounded-[inherit]" /><span v-else class="logo-text">{{ job.companyAbbr }}</span>
              </div>
              <div class="company-info-text">
                <h3 class="company-card-name">{{ job.company }}</h3>
                <p class="company-card-sub">{{ job.industry }}</p>
              </div>
            </div>
            <ul class="company-stats">
              <li>
                <span class="stat-label">所属行业</span>
                <span class="stat-value">{{ job.industry }}</span>
              </li>
              <li>
                <span class="stat-label">公司规模</span>
                <span class="stat-value">{{ job.companySize }}</span>
              </li>
              <li>
                <span class="stat-label">所在城市</span>
                <span class="stat-value">{{ job.location }}</span>
              </li>
            </ul>
            <button class="btn-ghost view-company-btn" @click="handleViewCompany">查看企业</button>
          </section>

          <!-- Similar Jobs -->
          <section ref="similarRef" class="glass-card similar-jobs-card reveal">
            <h3 class="similar-title">相似职位推荐</h3>
            <ul class="similar-list">
              <li
                v-for="sim in similarJobs"
                :key="sim.id"
                class="similar-item"
                @click="handleSimilarClick(sim)"
              >
                <div class="similar-item-top">
                  <span class="similar-job-title">{{ sim.title }}</span>
                  <span class="similar-salary">{{ sim.salary }}</span>
                </div>
                <div class="similar-item-bottom">
                  <span class="similar-company">{{ sim.company }}</span>
                  <span class="similar-meta">{{ sim.location }} · {{ sim.experience }}</span>
                </div>
              </li>
            </ul>
          </section>
        </div>
      </div>
    </main>

    <!-- Floating apply bar -->
    <div class="floating-apply-bar">
      <div class="bar-container">
        <div class="bar-salary">
          <span class="bar-salary-label">薪资</span>
          <span class="bar-salary-value">{{ job.salary }}</span>
        </div>
        <div class="bar-actions">
          <button class="btn-ghost bar-fav-btn" :disabled="favoriting || !job.id" :aria-pressed="job.isFavorited" @click="handleFavorite">
            <svg class="fav-icon" :fill="job.isFavorited ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
            </svg>
            {{ job.isFavorited ? '取消收藏' : '收藏' }}
          </button>
          <button class="btn-brand bar-apply-btn" :disabled="applying || !job.id" @click="handleApply">立即投递</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { imageUrl } from '@/api/file'
import { ref, reactive, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getJobDetail, getRecommendedJobs, applyJob, favoriteJob, unfavoriteJob } from '@/api/jobs'
import { formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const headerRef = ref(null)
const descRef = ref(null)
const companyRef = ref(null)
const similarRef = ref(null)

useScrollAnimations()

const job = reactive({
  id: '',
  title: '',
  company: '',
  companyAbbr: '',
  salary: '面议',
  location: '—',
  experience: '—',
  education: '—',
  industry: '—',
  companySize: '—',
  publishTime: '',
  color: '#5B4BE0',
  responsibilities: [],
  requirements: [],
  bonus: [],
})

const similarJobs = ref([])
const applying = ref(false)
const favoriting = ref(false)

// 后端职责/要求/加分项可能是 JSON 数组字符串，也可能是换行/分号分隔的文本
function parseList(v) {
  if (Array.isArray(v)) return v
  if (v === null || v === undefined || v === '') return []
  const s = String(v).trim()
  try {
    const p = JSON.parse(s)
    if (Array.isArray(p)) return p
  } catch {
    // 不是 JSON，按文本处理
  }
  return s
    .split(/\r?\n|；|;/)
    .map(x => x.replace(/^\s*\d+[.、)]\s*/, '').trim())
    .filter(Boolean)
}

function fillJob(j) {
  const company = j.companyName || '企业'
  Object.assign(job, {
    id: j.id,
    companyId: j.companyId,
    isFavorited: Boolean(j.isFavorited),
    title: j.title || '未命名职位',
    company,
    companyLogo: j.companyLogo,
    companyAbbr: company.charAt(0),
    salary: j.salary || (j.salaryMin && j.salaryMax ? `${j.salaryMin}-${j.salaryMax}K` : '面议'),
    location: j.city || j.location || '—',
    experience: j.experience || '—',
    education: j.education || '—',
    industry: j.industry || '—',
    companySize: j.scale || '—',
    publishTime: formatDate(j.publishTime || j.createTime),
    color: j.color || '#5B4BE0',
    responsibilities: parseList(j.responsibilities).length
      ? parseList(j.responsibilities)
      : (j.description ? [j.description] : []),
    requirements: parseList(j.requirements),
    bonus: parseList(j.bonus),
  })
}

async function loadDetail(id) {
  try {
    const res = await getJobDetail(id)
    fillJob(res.data || {})
  } catch (e) {
    console.error('职位详情加载失败', e)
    ElNotification.error({ title: '加载失败', message: '职位详情加载失败，请稍后重试' })
  }
}

async function loadSimilar(id) {
  try {
    const res = await getRecommendedJobs()
    const list = Array.isArray(res.data) ? res.data : []
    similarJobs.value = list
      .filter(j => String(j.id) !== String(id))
      .slice(0, 4)
      .map(j => ({
        id: j.id,
        title: j.title,
        company: j.companyName || '企业',
        salary: j.salary || '面议',
        location: j.city || j.location || '—',
        experience: j.experience || '—',
      }))
  } catch (e) {
    console.error('推荐职位加载失败', e)
  }
}

async function handleApply() {
  if (applying.value) return
  applying.value = true
  try {
    await applyJob(route.params.id, {})
    ElNotification.success({ title: '投递成功', message: `已投递「${job.title}」- ${job.company}` })
  } catch (e) {
    console.error('投递失败', e)
    ElNotification.error({ title: '投递失败', message: e?.result?.message || e?.message || '请稍后重试' })
  } finally { applying.value = false }
}

function handleViewCompany() {
  if (job.companyId) router.push(`/companies/${job.companyId}`)
}

async function handleFavorite() {
  if (favoriting.value) return
  favoriting.value = true
  try {
    const next = !job.isFavorited
    await (next ? favoriteJob(job.id) : unfavoriteJob(job.id))
    job.isFavorited = next
    ElNotification.success({ title: next ? '已收藏' : '已取消收藏', message: job.title })
  } catch (e) {
    ElNotification.error({ title: '操作失败', message: e.message })
  } finally { favoriting.value = false }
}

function handleSimilarClick(sim) {
  router.push(`/jobs/${sim.id}`)
}

watch(
  () => route.params.id,
  (id) => {
    if (!id) return
    loadDetail(id)
    loadSimilar(id)
    window.scrollTo({ top: 0, behavior: 'instant' })
  },
  { immediate: true },
)
</script>

<style scoped>
.job-detail-page {
  position: relative;
  min-height: 100vh;
  width: 100%;
  overflow-x: hidden;
}

/* Background decorations */
.bg-grid,
.bg-glow {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.bg-grid {
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
  background-size: 56px 56px;
  mask-image: radial-gradient(ellipse at center, #000 0%, transparent 75%);
  -webkit-mask-image: radial-gradient(ellipse at center, #000 0%, transparent 75%);
}

.bg-glow {
  position: fixed;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.45;
  z-index: 0;
  pointer-events: none;
}

.bg-glow.g1 {
  width: 520px;
  height: 520px;
  top: -160px;
  right: -120px;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.55), transparent 70%);
}

.bg-glow.g2 {
  width: 600px;
  height: 600px;
  bottom: -200px;
  left: -160px;
  background: radial-gradient(circle, rgba(168, 85, 247, 0.4), transparent 70%);
}

/* Main container */
.job-detail-container {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 144px 24px 140px;
}

@media (min-width: 768px) {
  .job-detail-container {
    padding: 144px 40px 96px;
  }
}

/* Reveal animation default state */
.reveal {
  opacity: 0;
  transform: translateY(24px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}

.reveal.is-visible,
.reveal.show {
  opacity: 1;
  transform: translateY(0);
}

/* Job Header Card */
.job-header {
  padding: 28px 32px;
  margin-bottom: 24px;
}

.header-top {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.company-logo,
.company-logo-lg {
  flex-shrink: 0;
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 22px;
  letter-spacing: 0.5px;
}

.company-logo-lg {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  font-size: 20px;
}

.logo-text {
  user-select: none;
}

.header-main {
  flex: 1;
  min-width: 0;
}

.job-title {
  margin: 0 0 12px;
  font-size: 28px;
  font-weight: 700;
  color: var(--text);
  line-height: 1.3;
  letter-spacing: 0.5px;
}

.job-meta-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 18px;
}

.salary {
  font-size: 22px;
  font-weight: 700;
  color: #fb923c;
  background: rgba(251, 146, 60, 0.12);
  padding: 4px 12px;
  border-radius: 8px;
}

.meta-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--text-soft);
  font-size: 14px;
}

.meta-icon {
  width: 16px;
  height: 16px;
  color: var(--text-soft);
}

.apply-btn-top {
  flex-shrink: 0;
  padding: 10px 24px;
  font-size: 14px;
}

.header-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--line);
}

.company-line {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-soft);
  font-size: 14px;
}

.company-name {
  color: var(--text);
  font-weight: 600;
}

.dot {
  color: var(--text-soft);
}

.publish-time {
  color: var(--text-soft);
  font-size: 13px;
}

/* Two column layout */
.job-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
}

@media (min-width: 900px) {
  .job-layout {
    grid-template-columns: 2fr 1fr;
    align-items: start;
  }
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 24px;
  min-width: 0;
}

/* Detail section */
.detail-section {
  padding: 28px 32px;
}

.section-title {
  margin: 0 0 24px;
  font-size: 20px;
  font-weight: 700;
  color: var(--text);
  padding-left: 12px;
  border-left: 3px solid #6366f1;
}

.desc-block {
  margin-bottom: 28px;
}

.desc-block:last-child {
  margin-bottom: 0;
}

.block-title {
  margin: 0 0 14px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text);
}

.block-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.block-list li {
  position: relative;
  padding-left: 20px;
  margin-bottom: 10px;
  color: var(--text-soft);
  font-size: 14px;
  line-height: 1.7;
}

.block-list li::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 10px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #6366f1;
}

.block-list li:last-child {
  margin-bottom: 0;
}

/* Company card */
.company-card {
  padding: 24px;
}

.company-head {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 20px;
}

.company-info-text {
  min-width: 0;
}

.company-card-name {
  margin: 0 0 4px;
  font-size: 16px;
  font-weight: 700;
  color: var(--text);
}

.company-card-sub {
  margin: 0;
  font-size: 13px;
  color: var(--text-soft);
}

.company-stats {
  margin: 0 0 20px;
  padding: 0;
  list-style: none;
}

.company-stats li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--line);
}

.company-stats li:last-child {
  border-bottom: none;
}

.stat-label {
  color: var(--text-soft);
  font-size: 13px;
}

.stat-value {
  color: var(--text);
  font-size: 13px;
  font-weight: 500;
}

.view-company-btn {
  width: 100%;
  padding: 10px 16px;
  font-size: 14px;
}

/* Similar jobs */
.similar-jobs-card {
  padding: 24px;
}

.similar-title {
  margin: 0 0 18px;
  font-size: 16px;
  font-weight: 700;
  color: var(--text);
}

.similar-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.similar-item {
  padding: 14px 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s ease, transform 0.2s ease;
  border: 1px solid transparent;
}

.similar-item:hover {
  background: rgba(255, 255, 255, 0.04);
  border-color: var(--text-soft);
  transform: translateY(-1px);
}

.similar-item-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.similar-job-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.similar-salary {
  font-size: 13px;
  color: #fb923c;
  font-weight: 600;
  white-space: nowrap;
}

.similar-item-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.similar-company {
  font-size: 12px;
  color: var(--text-soft);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.similar-meta {
  font-size: 12px;
  color: var(--text-soft);
  white-space: nowrap;
}

/* Floating apply bar */
.floating-apply-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 50;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  border-top: 1px solid var(--line);
  padding: 14px 24px;
}

.bar-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.bar-salary {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.bar-salary-label {
  font-size: 13px;
  color: var(--text-soft);
}

.bar-salary-value {
  font-size: 22px;
  font-weight: 700;
  color: #fb923c;
}

.bar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-fav-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  font-size: 14px;
}

.fav-icon {
  width: 16px;
  height: 16px;
}

.bar-apply-btn {
  padding: 10px 28px;
  font-size: 14px;
}

/* Responsive */
@media (max-width: 640px) {
  .job-header {
    padding: 20px;
  }

  .header-top {
    flex-wrap: wrap;
  }

  .apply-btn-top {
    order: 3;
    width: 100%;
    margin-top: 4px;
  }

  .job-title {
    font-size: 22px;
  }

  .salary {
    font-size: 18px;
  }

  .detail-section,
  .company-card,
  .similar-jobs-card {
    padding: 20px;
  }

  .bar-salary-value {
    font-size: 18px;
  }

  .bar-fav-btn span,
  .bar-fav-btn {
    font-size: 13px;
  }
}
</style>
