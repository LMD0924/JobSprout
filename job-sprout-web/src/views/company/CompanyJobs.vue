<template>
  <div class="company-jobs-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="发布职位" action-to="/company/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '工作台', to: '/company/dashboard' },
        { label: '职位管理', to: '/company/jobs' },
        { label: '简历管理', to: '/company/resumes' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 企业中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">职位管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">发布、管理你的招聘职位，跟踪每个职位的招聘数据</p>
      </section>

      <section v-if="!canPublish" class="glass-card p-5 mb-6 flex flex-wrap items-center justify-between gap-4">
        <div><p class="font-bold">{{ company?.status === 0 ? '企业已被冻结' : '企业审核通过后才可发布职位' }}</p><p class="text-sm mt-2" style="color:var(--text-soft)">{{ company?.auditRemark }}</p></div>
        <router-link to="/company/profile" class="btn-ghost px-4 py-2 rounded-xl">完善企业资料 →</router-link>
      </section>
      <!-- ============ 统计卡 ============ -->
      <section class="reveal mb-6">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div v-for="s in stats" :key="s.label" class="stat-mini glass-card p-5">
            <div class="flex items-center justify-between mb-3">
              <div class="stat-icon" :style="{ background: 'color-mix(in srgb,' + s.color + ' 14%,transparent)', color: s.color }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
              </div>
            </div>
            <div class="text-3xl font-black">{{ s.value }}</div>
            <div class="text-sm mt-1" style="color:var(--text-mute)">{{ s.label }}</div>
          </div>
        </div>
      </section>

      <!-- ============ 工具条 ============ -->
      <section class="reveal mb-4 flex items-center justify-between gap-4">
        <div class="text-sm" style="color:var(--text-soft)">
          共 <span class="font-bold" style="color:var(--brand)">{{ filteredJobs.length }}</span> 个职位
        </div>
        <button class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-2" :disabled="!canPublish" @click="openPublishModal">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>
          发布职位
        </button>
      </section>

      <!-- ============ 筛选 ============ -->
      <section class="reveal mb-6">
        <div class="filter-bar glass-card p-4">
          <div class="flex flex-wrap items-center gap-3">
            <div class="search-input">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
              <input v-model="search" placeholder="搜索职位名称 / 技能标签" class="flex-1 bg-transparent outline-none text-sm" @input="onFilterChange" />
            </div>
            <div class="filter-tabs">
              <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value; onFilterChange()">
                {{ t.label }}
                <span class="tab-count">{{ t.count }}</span>
              </button>
            </div>
            <select v-model="filterCity" class="select-input" @change="onFilterChange">
              <option value="">全部城市</option>
              <option v-for="c in cities" :key="c" :value="c">{{ c }}</option>
            </select>
          </div>
        </div>
      </section>

      <!-- ============ 职位卡片列表 ============ -->
      <section v-if="pagedJobs.length" class="reveal mb-6 grid md:grid-cols-2 gap-5">
        <article v-for="job in pagedJobs" :key="job.id" class="job-manage-card glass-card p-5">
          <!-- 头部：状态 + 标题 + 薪资 -->
          <div class="job-head">
            <div class="flex items-center gap-2 min-w-0">
              <span class="job-status" :class="job.status">{{ statusLabel(job.status) }}</span>
              <h3 class="font-bold text-base truncate">{{ job.title }}</h3>
            </div>
            <div class="salary-text flex-shrink-0">{{ job.salary }}</div>
          </div>

          <div class="text-sm" style="color:var(--text-soft)">
            <span>{{ auditLabel(job.auditStatus) }}</span>
            <p v-if="Number(job.auditStatus) === 2" class="mt-2 whitespace-pre-wrap">未通过原因：{{ job.auditRemark || '' }}</p>
          </div>
          <!-- 元信息 -->
          <div class="job-meta">
            <div class="meta-item">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              {{ job.city }}
            </div>
            <div class="meta-item">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
              {{ job.experience }}
            </div>
            <div class="meta-item">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 1.5 9 1.5 12 0v-5"/></svg>
              {{ job.education }}
            </div>
          </div>

          <!-- 标签 -->
          <div class="job-tags">
            <span v-for="tag in job.tags" :key="tag" class="job-tag">{{ tag }}</span>
          </div>

          <!-- 数据 + 操作 -->
          <div class="job-foot">
            <div class="job-stats">
              <div class="job-stat">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                浏览 {{ job.views }}
              </div>
              <div class="job-stat">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
                投递 {{ job.applications }}
              </div>
              <div class="job-stat">{{ job.publishTime }}</div>
            </div>
            <div class="job-actions">
              <button class="btn-ghost px-3 rounded-xl text-xs" @click="viewDetail(job)">查看详情</button>
              <button class="action-btn" title="编辑并重新提交审核" :disabled="!canPublish" @click="openEditModal(job)">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"/></svg>
              </button>
              <button v-if="Number(job.rawStatus) === 1" class="btn-ghost px-3 rounded-xl text-xs" title="撤销发布" :disabled="operationIds.has(job.id)" @click="handleOffline(job)">撤销发布
              </button>
              <button v-else-if="Number(job.auditStatus) === 1 && canPublish" class="action-btn ok" title="重新上线" :disabled="operationIds.has(job.id)" @click="handleOnline(job)">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M5 12h14"/><path d="M12 5l7 7-7 7"/></svg>
              </button>
              <button class="action-btn" title="复制" :disabled="!canPublish || saving" @click="handleCopy(job)">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>
              </button>
              <button class="action-btn" title="查看投递" @click="viewApplications(job)">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
              </button>
            </div>
          </div>
        </article>
      </section>

      <!-- 空状态 -->
      <div v-else class="empty-state reveal">
        <div class="empty-icon">
          <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
        </div>
        <h3 class="text-xl font-bold mt-4">暂无匹配的职位</h3>
        <p class="text-sm mt-2" style="color:var(--text-mute)">调整筛选条件或发布新职位</p>
        <button class="btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="clearFilters">清除筛选</button>
      </div>

      <!-- 分页 -->
      <div v-if="totalPages > 1" class="reveal flex justify-center items-center gap-2 mt-10">
        <button class="page-btn" :disabled="page === 1" @click="page--">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m15 18-6-6 6-6"/></svg>
        </button>
        <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: page === p }" @click="page = p">{{ p }}</button>
        <button class="page-btn" :disabled="page === totalPages" @click="page++">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
        </button>
      </div>

      <!-- ============ 发布/编辑职位弹窗 ============ -->
      <GlassDialog v-model="showPublishModal" :title="editingJob ? '编辑职位' : '发布职位'" :close-on-click-modal="false">
            <div class="form-grid">
              <!-- 职位名称 -->
              <div class="form-field span-2">
                <label class="form-label">职位名称 <span class="req">*</span></label>
                <input v-model="form.title" class="form-input" placeholder="如：Java 后端开发工程师" />
              </div>

              <!-- 薪资范围 -->
              <div class="form-field">
                <label class="form-label">薪资下限 <span class="req">*</span></label>
                <input v-model.number="form.salaryMin" type="number" min="0" class="form-input" placeholder="如 20" />
              </div>
              <div class="form-field">
                <label class="form-label">薪资上限 <span class="req">*</span></label>
                <input v-model.number="form.salaryMax" type="number" min="0" class="form-input" placeholder="如 35" />
              </div>

              <!-- 城市 -->
              <div class="form-field">
                <label class="form-label">城市 <span class="req">*</span></label>
                <select v-model="form.city" class="form-input">
                  <option value="">请选择城市</option>
                  <option v-for="c in cities" :key="c" :value="c">{{ c }}</option>
                </select>
              </div>

              <!-- 经验要求 -->
              <div class="form-field">
                <label class="form-label">经验要求 <span class="req">*</span></label>
                <select v-model="form.experience" class="form-input">
                  <option value="">请选择经验</option>
                  <option v-for="e in experienceOptions" :key="e" :value="e">{{ e }}</option>
                </select>
              </div>

              <!-- 学历要求 -->
              <div class="form-field span-2">
                <label class="form-label">学历要求 <span class="req">*</span></label>
                <select v-model="form.education" class="form-input">
                  <option value="">请选择学历</option>
                  <option v-for="e in educationOptions" :key="e" :value="e">{{ e }}</option>
                </select>
              </div>

              <!-- 职位描述 -->
              <div class="form-field span-2">
                <label class="form-label">职位描述</label>
                <textarea v-model="form.description" class="form-input form-textarea" rows="3" placeholder="描述职位的核心职责与工作内容"></textarea>
              </div>

              <!-- 岗位职责 -->
              <div class="form-field span-2">
                <label class="form-label">岗位职责</label>
                <textarea v-model="form.responsibilities" class="form-input form-textarea" rows="4" placeholder="每行一条职责，如：&#10;负责核心业务系统的设计与开发&#10;参与技术方案评审与代码 Review"></textarea>
              </div>

              <!-- 任职要求 -->
              <div class="form-field span-2">
                <label class="form-label">任职要求</label>
                <textarea v-model="form.requirements" class="form-input form-textarea" rows="4" placeholder="每行一条要求，如：&#10;精通 Java 及 Spring 生态&#10;熟悉 MySQL、Redis 等存储中间件"></textarea>
              </div>

              <!-- 加分项 -->
              <div class="form-field span-2">
                <label class="form-label">加分项</label>
                <textarea v-model="form.bonus" class="form-input form-textarea" rows="3" placeholder="每行一条加分项，如：&#10;有大型分布式系统经验&#10;有开源项目或技术博客"></textarea>
              </div>

              <!-- 技能标签 -->
              <div class="form-field span-2">
                <label class="form-label">技能标签</label>
                <div class="tag-input-wrap">
                  <div class="tag-list">
                    <span v-for="t in form.tags" :key="t" class="tag-chip">
                      {{ t }}
                      <button type="button" class="tag-remove" @click="removeTag(t)">&times;</button>
                    </span>
                  </div>
                  <input v-model="tagInput" class="tag-input" placeholder="输入标签后回车添加" @keydown.enter.prevent="addTag" />
                </div>
              </div>
            </div>

            <!-- 操作 -->
            <div class="flex justify-end gap-3 mt-6 pt-4" style="border-top:1px solid var(--line)">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closePublishModal">取消</button>
              <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" :disabled="saving" @click="saveJob">
                {{ editingJob ? '保存修改' : '发布并提交审核' }}
              </button>
            </div>
      </GlassDialog>
      <GlassDialog v-model="detailOpen" title="职位详情与审核进度" width="760px">
        <div v-if="detail" class="space-y-5">
          <h3 class="text-2xl font-bold">{{ detail.title }}</h3>
          <p style="color:var(--brand)">{{ detail.salary }} · {{ auditLabel(detail.auditStatus) }} · {{ detail.status === 1 ? '已提交发布' : '已撤销发布' }}</p>
          <div class="p-4 rounded-xl" style="background:var(--card-soft)"><p class="font-semibold">审核说明</p><p class="mt-2 whitespace-pre-wrap" style="color:var(--text-soft)">{{ detail.auditRemark || (detail.auditStatus === 1 ? '审核已通过' : detail.auditStatus === 0 ? '等待管理员审核' : '') }}</p></div>
          <dl class="grid grid-cols-2 gap-4 text-sm"><div v-for="[key,label] in [['city','城市'],['location','工作地点'],['experience','经验'],['education','学历'],['nature','工作性质'],['hiringCount','招聘人数'],['tags','技能标签'],['publishTime','发布时间']]" :key="key"><dt style="color:var(--text-soft)">{{ label }}</dt><dd class="mt-1 min-h-5">{{ detail[key] ?? '' }}</dd></div></dl>
          <section v-for="[key,label] in [['description','职位描述'],['responsibilities','岗位职责'],['requirements','任职要求'],['bonus','加分项']]" :key="key"><h4 class="font-bold mb-2">{{ label }}</h4><p class="whitespace-pre-wrap leading-7" style="color:var(--text-soft)">{{ detail[key] }}</p></section>
        </div>
      </GlassDialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import GlassDialog from '@/components/GlassDialog.vue'
import { confirmDialog } from '@/utils/dialog'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import {
  getCompanyJobs,
  getCompanyInfo,
  getCompanyJobDetail,
  createCompanyJob,
  updateCompanyJob,
  toggleJobStatus,
} from '@/api/company'
import { formatDate } from '@/utils/format'

useScrollAnimations()
const router = useRouter()

// ============ 筛选状态 ============
const search = ref('')
const filterStatus = ref('')
const filterCity = ref('')
const page = ref(1)
const pageSize = 6
const loading = ref(false)
const saving = ref(false)
const company = ref(null)
const canPublish = computed(() => company.value?.status === 1 && company.value?.auditStatus === 1)
const detail = ref(null)
const detailOpen = ref(false)
const operationIds = ref(new Set())
function auditLabel(status) { return { 0: '待审核', 1: '审核通过', 2: '审核未通过' }[status] || '' }
async function viewDetail(job) {
  try {
    detail.value = (await getCompanyJobDetail(job.id)).data
    detailOpen.value = true
  } catch (e) { ElNotification.error({ title: '详情加载失败', message: e.message }) }
}
async function loadCompany() {
  try { company.value = (await getCompanyInfo()).data }
  catch (e) { ElNotification.error({ title: '企业认证信息加载失败', message: e.message }) }
}
function requireApproved() {
  if (canPublish.value) return true
  ElNotification.warning({ title: '暂不能发布职位', message: company.value?.auditRemark || '请先完善企业资料并通过审核。' })
  return false
}

const cities = ['北京', '上海', '深圳', '杭州', '广州', '成都', '南京', '武汉']
const experienceOptions = ['应届', '1-3年', '3-5年', '5-10年', '不限']
const educationOptions = ['大专', '本科', '硕士', '博士', '不限']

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

function parseList(v) {
  if (Array.isArray(v)) return v
  if (v === null || v === undefined || v === '') return []
  const s = String(v).trim()
  try {
    const p = JSON.parse(s)
    if (Array.isArray(p)) return p
  } catch {
    // 非 JSON，按换行文本处理
  }
  return s.split(/\r?\n|；|;/).map(x => x.replace(/^\s*\d+[.、)]\s*/, '').trim()).filter(Boolean)
}

// auditStatus: 0待审 1通过 2拒绝；status: 1在招 0下架
function composeStatus(j) {
  if (Number(j.status) === 0) return 'offline'
  if (Number(j.auditStatus) === 0) return 'pending'
  if (Number(j.auditStatus) === 2) return 'rejected'
  return Number(j.status) === 1 ? 'active' : 'offline'
}

function normalizeJob(j) {
  return {
    id: j.id,
    title: j.title || '未命名职位',
    salary: j.salary || (j.salaryMin && j.salaryMax ? `${j.salaryMin}-${j.salaryMax}K` : '面议'),
    salaryMin: j.salaryMin ?? '',
    salaryMax: j.salaryMax ?? '',
    city: j.city || j.location || '',
    experience: j.experience || '',
    education: j.education || '',
    description: j.description || '',
    responsibilities: parseList(j.responsibilities),
    requirements: parseList(j.requirements),
    bonus: parseList(j.bonus),
    tags: parseTags(j.tags),
    status: composeStatus(j),
    auditStatus: j.auditStatus,
    auditRemark: j.auditRemark,
    rawStatus: j.status,
    views: 0,
    applications: j.applyCount ?? 0,
    publishTime: formatDate(j.publishTime || j.createTime),
    color: j.color,
  }
}

const jobs = ref([])

async function loadJobs() {
  loading.value = true
  try {
    const records = []
    let nextPage = 1
    while (true) {
      const { data } = await getCompanyJobs({ page: nextPage, pageSize: 100 })
      const batch = Array.isArray(data) ? data : (data?.records || [])
      records.push(...batch)
      if (Array.isArray(data) || !batch.length || records.length >= Number(data?.total || 0)) break
      nextPage++
    }
    jobs.value = records.map(normalizeJob)
  } catch (e) {
    console.error('企业职位加载失败', e)
    ElNotification.error({ title: '加载失败', message: '职位列表加载失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

onMounted(() => { loadJobs(); loadCompany() })

// ============ 统计卡 ============
const stats = computed(() => [
  { label: '在招', value: jobs.value.filter(j => j.status === 'active').length, color: '#22c55e', icon: '<path d="M20 6h-4V4a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v2H4a2 2 0 0 0-2 2v11a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2zM10 4h4v2h-4z"/>' },
  { label: '已下线', value: jobs.value.filter(j => j.status === 'offline' || j.status === 'rejected').length, color: '#94a3b8', icon: '<path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>' },
  { label: '审核中', value: jobs.value.filter(j => j.status === 'pending').length, color: '#f59e0b', icon: '<circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>' },
  { label: '总职位', value: jobs.value.length, color: '#5B4BE0', icon: '<path d="M3 3h7v7H3zM14 3h7v7h-7zM14 14h7v7h-7zM3 14h7v7H3z"/>' },
])

// ============ 状态 Tabs ============
const statusTabs = computed(() => [
  { label: '全部', value: '', count: jobs.value.length },
  { label: '在招', value: 'active', count: jobs.value.filter(j => j.status === 'active').length },
  { label: '审核中', value: 'pending', count: jobs.value.filter(j => j.status === 'pending').length },
  { label: '已下线', value: 'offline', count: jobs.value.filter(j => j.status === 'offline').length },
  { label: '未通过', value: 'rejected', count: jobs.value.filter(j => j.status === 'rejected').length },
])

// ============ 过滤 + 分页 ============
const filteredJobs = computed(() => {
  let r = jobs.value.filter(j => {
    if (search.value) {
      const q = search.value.toLowerCase()
      const matchTitle = j.title.toLowerCase().includes(q)
      const matchTag = j.tags.some(t => t.toLowerCase().includes(q))
      if (!matchTitle && !matchTag) return false
    }
    if (filterStatus.value && j.status !== filterStatus.value) return false
    if (filterCity.value && j.city !== filterCity.value) return false
    return true
  })
  return [...r].sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredJobs.value.length / pageSize)))
const pagedJobs = computed(() => {
  const start = (page.value - 1) * pageSize
  return filteredJobs.value.slice(start, start + pageSize)
})

function onFilterChange() { page.value = 1 }

function clearFilters() {
  search.value = ''
  filterStatus.value = ''
  filterCity.value = ''
  page.value = 1
}

function statusLabel(s) {
  return { active: '在招', pending: '审核中', offline: '已下线', rejected: '未通过' }[s] || s
}

// ============ 职位操作 ============
async function handleOffline(job) {
  if (operationIds.value.has(job.id)) return
  try { await confirmDialog(`确认撤销「${job.title}」的发布吗？职位将下架，历史投递仍会保留。`, '撤销发布') }
  catch { return }
  operationIds.value.add(job.id)
  try {
    await toggleJobStatus(job.id, 0)
    ElNotification.success({ title: '已撤销发布', message: `「${job.title}」已下架，历史投递已保留` })
    loadJobs()
  } catch (e) {
    console.error('下线失败', e)
    ElNotification.error({ title: '操作失败', message: e?.message || '职位下线失败' })
  } finally { operationIds.value.delete(job.id) }
}

async function handleOnline(job) {
  if (operationIds.value.has(job.id)) return
  operationIds.value.add(job.id)
  try {
    await toggleJobStatus(job.id, 1)
    ElNotification.success({ title: '已重新上线', message: `「${job.title}」已重新上线` })
    loadJobs()
  } catch (e) {
    console.error('上线失败', e)
    ElNotification.error({ title: '操作失败', message: e?.message || '职位上线失败' })
  } finally { operationIds.value.delete(job.id) }
}

async function handleCopy(job) {
  if (!requireApproved() || saving.value) return
  saving.value = true
  try {
    await createCompanyJob(buildPayload(job, job.title + '（副本）'))
    ElNotification.success({ title: '复制成功', message: `已复制「${job.title}」，新职位进入审核` })
    loadJobs()
  } catch (e) {
    console.error('复制失败', e)
    ElNotification.error({ title: '复制失败', message: e?.message || '请稍后重试' })
  } finally { saving.value = false }
}

function viewApplications() {
  router.push('/company/resumes')
}

// ============ 发布/编辑弹窗 ============
const showPublishModal = ref(false)
const editingJob = ref(null)
const tagInput = ref('')

const form = ref(createEmptyForm())

function createEmptyForm() {
  return {
    title: '',
    salaryMin: '',
    salaryMax: '',
    city: '',
    experience: '',
    education: '',
    description: '',
    responsibilities: '',
    requirements: '',
    bonus: '',
    tags: [],
  }
}

function resetForm() {
  form.value = createEmptyForm()
  tagInput.value = ''
  editingJob.value = null
}

function openPublishModal() {
  if (!requireApproved()) return
  resetForm()
  showPublishModal.value = true
}

function openEditModal(job) {
  if (!requireApproved()) return
  form.value = {
    title: job.title,
    salaryMin: job.salaryMin ?? '',
    salaryMax: job.salaryMax ?? '',
    city: job.city,
    experience: job.experience,
    education: job.education,
    description: job.description,
    responsibilities: Array.isArray(job.responsibilities) ? job.responsibilities.join('\n') : (job.responsibilities || ''),
    requirements: Array.isArray(job.requirements) ? job.requirements.join('\n') : (job.requirements || ''),
    bonus: Array.isArray(job.bonus) ? job.bonus.join('\n') : (job.bonus || ''),
    tags: [...job.tags],
  }
  editingJob.value = job
  tagInput.value = ''
  showPublishModal.value = true
}

function closePublishModal() {
  showPublishModal.value = false
  resetForm()
}

function addTag() {
  const t = tagInput.value.trim()
  if (!t) return
  if (!form.value.tags.includes(t)) form.value.tags.push(t)
  tagInput.value = ''
}

function removeTag(t) {
  form.value.tags = form.value.tags.filter(x => x !== t)
}

function buildPayload(source, title) {
  const min = Number(source.salaryMin)
  const max = Number(source.salaryMax)
  const toLines = (v) => Array.isArray(v)
    ? v
    : String(v || '').split('\n').map(s => s.trim()).filter(Boolean)
  const tags = Array.isArray(source.tags) ? source.tags : parseTags(source.tags)
  return {
    title: (title ?? source.title ?? '').trim(),
    salary: `${source.salaryMin}-${source.salaryMax}K`,
    salaryMin: Number.isFinite(min) ? min : undefined,
    salaryMax: Number.isFinite(max) ? max : undefined,
    city: source.city,
    experience: source.experience,
    education: source.education,
    description: (source.description || '').trim(),
    responsibilities: toLines(source.responsibilities).join('\n'),
    requirements: toLines(source.requirements).join('\n'),
    bonus: toLines(source.bonus).join('\n'),
    tags: tags.join(','),
    nature: '全职',
  }
}

async function saveJob() {
  if (saving.value || !requireApproved()) return
  if (!form.value.title.trim()) { ElNotification.warning({ title: '请填写职位名称' }); return }
  if (!form.value.salaryMin || !form.value.salaryMax) { ElNotification.warning({ title: '请填写完整薪资范围' }); return }
  if (!form.value.city) { ElNotification.warning({ title: '请选择城市' }); return }
  if (!form.value.experience) { ElNotification.warning({ title: '请选择经验要求' }); return }
  if (!form.value.education) { ElNotification.warning({ title: '请选择学历要求' }); return }

  saving.value = true
  try {
    const payload = buildPayload(form.value)
    if (editingJob.value) {
      await updateCompanyJob(editingJob.value.id, payload)
      ElNotification.success({ title: '保存成功', message: `「${payload.title}」已更新并重新提交审核` })
    } else {
      await createCompanyJob(payload)
      ElNotification.success({ title: '发布成功', message: `「${payload.title}」已提交审核` })
    }
    closePublishModal()
    loadJobs()
  } catch (e) {
    console.error('职位保存失败', e)
    ElNotification.error({ title: '保存失败', message: e?.message || '请稍后重试' })
  } finally { saving.value = false }
}
</script>

<style scoped>
/* ============ 统计小卡 ============ */
.stat-mini { transition: transform .3s, box-shadow .3s; }
.stat-mini:hover { transform: translateY(-3px); box-shadow: 0 16px 40px -16px var(--shadow-strong); }
.stat-icon {
  display: flex; align-items: center; justify-content: center;
  width: 40px; height: 40px;
  border-radius: 12px;
}

/* ============ 筛选栏 ============ */
.filter-bar { border-radius: 18px; }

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
  color: var(--text-mute);
}
.search-input input { color: var(--text); }
.search-input input::placeholder { color: var(--text-mute); }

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
  border: none;
  background: transparent;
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
  color: var(--text-mute);
}
.filter-tab.active .tab-count {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
}

.select-input {
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  font-size: 13px;
  border: none;
  outline: none;
  cursor: pointer;
  color: var(--text);
}

/* ============ 职位卡片 ============ */
.job-manage-card {
  display: flex;
  flex-direction: column;
  gap: 14px;
  transition: transform .4s cubic-bezier(.16,1,.3,1), box-shadow .4s, border-color .4s;
}
.job-manage-card:hover {
  transform: translateY(-4px);
  border-color: color-mix(in srgb, var(--brand) 30%, var(--glass-border));
  box-shadow: 0 20px 50px -12px var(--shadow-strong);
}

.job-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.salary-text {
  font-size: 18px;
  font-weight: 800;
  color: var(--brand);
}
html.dark .salary-text { color: var(--accent); }

.job-status {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}
.job-status::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
}
.job-status.active { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.job-status.active::before { background: #22c55e; }
.job-status.pending { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.job-status.pending::before { background: #f59e0b; }
.job-status.offline { background: var(--bg-deep); color: var(--text-mute); }
.job-status.offline::before { background: var(--text-mute); }
.job-status.rejected { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.job-status.rejected::before { background: #ef4444; }

.job-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-soft);
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 24px;
}
.job-tag {
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
  background: var(--bg-deep);
  color: var(--text-soft);
}

.job-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-top: 14px;
  border-top: 1px solid var(--line);
  flex-wrap: wrap;
}
.job-stats {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}
.job-stat {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-mute);
}

.job-actions {
  display: flex;
  gap: 4px;
}
.action-btn {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-soft);
  background: var(--bg-deep);
  border: none;
  cursor: pointer;
  transition: all .15s;
}
.action-btn:hover { background: color-mix(in srgb, var(--brand) 12%, transparent); color: var(--brand); }
.action-btn.ok:hover { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.action-btn.warn:hover { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }

/* ============ 空状态 ============ */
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

/* ============ 分页 ============ */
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

/* ============ 弹窗 ============ */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-card {
  width: 100%;
  max-width: 640px;
  border-radius: 22px;
  padding: 28px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: 0 24px 60px -12px rgba(0,0,0,.2);
  max-height: 88vh;
  overflow-y: auto;
}
.modal-close {
  font-size: 24px;
  line-height: 1;
  color: var(--text-mute);
  cursor: pointer;
  background: transparent;
  border: none;
}
.modal-close:hover { color: var(--brand); }

/* ============ 表单 ============ */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.form-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.form-field.span-2 { grid-column: 1 / -1; }
.form-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-soft);
}
.form-label .req { color: #ef4444; }
.form-input {
  width: 100%;
  padding: 10px 14px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid transparent;
  outline: none;
  font-size: 14px;
  color: var(--text);
  transition: border-color .15s, box-shadow .15s;
  font-family: inherit;
}
.form-input:focus {
  border-color: var(--brand);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand) 14%, transparent);
}
.form-input::placeholder { color: var(--text-mute); }
.form-textarea {
  resize: vertical;
  min-height: 80px;
  line-height: 1.6;
}
html.dark .form-input {
  background: var(--bg-deep);
  border-color: var(--card-border);
}

/* 标签输入 */
.tag-input-wrap {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 10px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid transparent;
  transition: border-color .15s;
}
.tag-input-wrap:focus-within { border-color: var(--brand); }
.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 4px;
}
.tag-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
}
.tag-remove {
  border: none;
  background: transparent;
  color: inherit;
  cursor: pointer;
  font-size: 14px;
  line-height: 1;
  padding: 0;
}
.tag-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  font-size: 14px;
  color: var(--text);
}
.tag-input::placeholder { color: var(--text-mute); }

/* ============ 弹窗动画 ============ */
.modal-enter-active,
.modal-leave-active { transition: opacity .25s; }
.modal-enter-from,
.modal-leave-to { opacity: 0; }
.modal-enter-active .modal-card,
.modal-leave-active .modal-card { transition: transform .25s cubic-bezier(.16,1,.3,1); }
.modal-enter-from .modal-card,
.modal-leave-to .modal-card { transform: scale(.95) translateY(10px); }

@media (max-width: 640px) {
  .form-grid { grid-template-columns: 1fr; }
  .form-field.span-2 { grid-column: 1; }
  .job-foot { flex-direction: column; align-items: flex-start; }
}
</style>
