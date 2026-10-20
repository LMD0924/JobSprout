<template>
  <div class="home-page min-h-screen">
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
        { label: '个人信息', to: '/profile' },
        { label: '投递记录', to: '/applications' },
        { label: '消息', to: '/messages' },
      ]"
    />

    <div class="relative max-w-[1440px] mx-auto px-6 md:px-10 pt-36 pb-24">

      <!-- ============ 欢迎区 ============ -->
      <section class="reveal mb-16">
        <div class="inline-flex items-center gap-2.5 px-4 py-2 rounded-full text-xs font-medium mb-8 glass">
          <span class="pulse-dot"></span>
          <span style="color:var(--text-soft)">{{ today }} · 你有 {{ pendingCount }} 个待处理事项</span>
        </div>

        <h1 class="text-[40px] md:text-[64px] font-black leading-[1.08] tracking-tight mb-6">
          <span class="block">
            {{ greeting }}，<span class="grad-text">{{ user.userInfo?.nickname || user.userInfo?.username || '职芽用户' }}</span>
          </span>
          <span class="block" style="color:var(--text-soft);font-weight:800;">
            <TypeWriter
              :texts="[
                '开启今天的求职旅程',
                '让每一颗职芽都找到生长的土壤',
                '从简历到 offer，陪你走好每一步',
              ]"
              :type-speed="80"
              :pause-time="2200"
            />
          </span>
        </h1>

        <p class="text-lg leading-relaxed mb-10 max-w-2xl reveal" style="color:var(--text-soft)">
          查看你的求职数据、投递进度与推荐职位。职芽陪你走好每一步。
        </p>

        <div class="flex flex-wrap items-center gap-3 reveal">
          <router-link to="/jobs" class="magnetic btn-brand px-6 py-3 rounded-2xl text-sm font-semibold">浏览职位</router-link>
          <router-link to="/resume" class="btn-ghost px-6 py-3 rounded-2xl text-sm font-semibold">我的简历</router-link>
          <button class="btn-ghost px-6 py-3 rounded-2xl text-sm font-semibold" @click="refreshData">
            <svg class="inline-block w-4 h-4 mr-1.5 -mt-0.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M23 4v6h-6M1 20v-6h6"/><path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/></svg>
            刷新数据
          </button>
        </div>
      </section>

      <!-- ============ 核心数据 ============ -->
      <section class="mb-20">
        <div class="grid grid-cols-2 lg:grid-cols-4 gap-5">
          <div v-for="s in stats" :key="s.label" class="reveal glass-card p-7">
            <div class="flex items-center justify-between mb-5">
              <div class="w-12 h-12 rounded-2xl flex items-center justify-center" :style="{ background: `color-mix(in srgb, ${s.accent} 15%, transparent)`, color: s.accent }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
              </div>
              <span v-if="s.trend" class="text-xs font-semibold px-2.5 py-1 rounded-full" :style="{ color: s.trendColor, background: `color-mix(in srgb, ${s.trendColor} 12%, transparent)` }">
                {{ s.trend }}
              </span>
            </div>
            <div class="text-3xl md:text-4xl font-black counter mb-2" :data-target="s.value">0</div>
            <div class="text-sm mb-4" style="color:var(--text-mute)">{{ s.label }}</div>
            <div v-if="s.bars && s.bars.length" class="mini-bars">
              <span v-for="(h, i) in s.bars" :key="i" class="mini-bar" :style="{ height: h + '%', background: s.accent, opacity: .25 + i * 0.1 }"></span>
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 快捷入口 ============ -->
      <section class="mb-20">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-5">
          <button v-for="q in quickActions" :key="q.label" class="reveal glass-card quick-action p-6 text-left" @click="q.action">
            <div class="w-11 h-11 rounded-2xl flex items-center justify-center mb-4" :style="{ background: `color-mix(in srgb, ${q.color} 15%, transparent)`, color: q.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="q.icon"></svg>
            </div>
            <div class="text-base font-bold mb-1">{{ q.label }}</div>
            <div class="text-xs" style="color:var(--text-mute)">{{ q.desc }}</div>
          </button>
        </div>
      </section>

      <!-- ============ 管理员 & 企业入口 ============ -->
      <section class="mb-20">
        <div class="grid md:grid-cols-2 gap-5">
          <router-link to="/company/dashboard" class="reveal admin-entry glass-card p-8 flex items-center gap-6" style="--entry-color:#06b6d4">
            <div class="admin-entry-icon" style="background:color-mix(in srgb,#06b6d4 14%,transparent);color:#06b6d4">
              <svg class="w-7 h-7" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 21h18M5 21V7l8-4v18M19 21V11l-6-4"/><circle cx="12" cy="9" r="1"/><circle cx="12" cy="13" r="1"/><circle cx="12" cy="17" r="1"/></svg>
            </div>
            <div class="flex-1">
              <div class="text-xl font-black mb-1">企业工作台</div>
              <div class="text-sm" style="color:var(--text-soft)">职位管理 · 简历筛选 · 面试安排 · Offer 发放</div>
            </div>
            <div class="admin-entry-arrow" style="color:#06b6d4">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
            </div>
          </router-link>
          <router-link to="/admin/dashboard" class="reveal admin-entry glass-card p-8 flex items-center gap-6">
            <div class="admin-entry-icon">
              <svg class="w-7 h-7" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M3 3h7v9H3zM14 3h7v5h-7zM14 12h7v9h-7zM3 16h7v5H3z"/>
              </svg>
            </div>
            <div class="flex-1">
              <div class="text-xl font-black mb-1">管理后台</div>
              <div class="text-sm" style="color:var(--text-soft)">数据看板 · 用户管理 · 职位审核 · 系统配置</div>
            </div>
            <div class="admin-entry-arrow">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
            </div>
          </router-link>
        </div>

        <!-- 企业端快捷导航 -->
        <div class="reveal mt-4 flex flex-wrap gap-2.5">
          <router-link v-for="item in companyNav" :key="item.path" :to="item.path"
            class="company-nav-chip glass-card px-4 py-2.5 flex items-center gap-2 text-sm font-medium"
            :style="{ '--chip-color': item.color }">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="item.icon"></svg>
            <span>{{ item.label }}</span>
          </router-link>
        </div>
      </section>

      <!-- ============ 求职进度看板 ============ -->
      <section class="mb-20">
        <div class="flex items-end justify-between mb-8 reveal">
          <div>
            <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 求职进度</div>
            <h2 class="text-3xl md:text-4xl font-black tracking-tight">我的投递看板</h2>
          </div>
          <router-link to="/applications" class="text-sm font-semibold" style="color:var(--brand)">查看全部 →</router-link>
        </div>

        <div class="grid grid-cols-2 md:grid-cols-4 gap-5">
          <div v-for="col in kanban" :key="col.key" class="reveal glass-card p-5">
            <div class="flex items-center justify-between mb-4">
              <div class="flex items-center gap-2">
                <span class="w-2.5 h-2.5 rounded-full" :style="{ background: col.color }"></span>
                <span class="text-sm font-bold">{{ col.title }}</span>
              </div>
              <span class="text-xs font-semibold" :style="{ color: col.color }">{{ col.items.length }}</span>
            </div>
            <div class="flex flex-col gap-3">
              <div v-for="item in col.items" :key="item.id" class="kanban-item">
                <div class="flex items-center gap-2.5">
                  <div class="w-9 h-9 rounded-xl flex items-center justify-center text-white font-bold text-xs flex-shrink-0" :style="{ background: item.logoBg }">{{ item.logo }}</div>
                  <div class="min-w-0 flex-1">
                    <div class="text-sm font-semibold truncate">{{ item.title }}</div>
                    <div class="text-xs truncate" style="color:var(--text-mute)">{{ item.company }}</div>
                  </div>
                </div>
                <div class="text-xs mt-2" style="color:var(--text-mute)">{{ item.time }}</div>
              </div>
              <div v-if="col.items.length === 0" class="text-xs text-center py-6 rounded-xl" style="color:var(--text-mute);background:color-mix(in srgb,var(--text-mute) 8%,transparent)">
                暂无
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 图表区 ============ -->
      <section class="mb-20">
        <div class="flex items-end justify-between mb-8 reveal">
          <div>
            <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 数据分析</div>
            <h2 class="text-3xl md:text-4xl font-black tracking-tight">求职趋势与职位分布</h2>
          </div>
        </div>

        <div class="grid lg:grid-cols-[1.6fr_1fr] gap-5">
          <div class="reveal glass-card p-7">
            <div class="flex items-center justify-between mb-5">
              <div>
                <h3 class="text-lg font-bold">求职趋势</h3>
                <p class="text-xs mt-1" style="color:var(--text-mute)">近 7 个月我的投递与录用</p>
              </div>
              <div class="flex items-center gap-4 text-xs" style="color:var(--text-soft)">
                <span class="flex items-center gap-1.5"><i class="dot dot-blue"></i>投递</span>
                <span class="flex items-center gap-1.5"><i class="dot dot-violet"></i>录用</span>
              </div>
            </div>
            <div ref="lineChartRef" class="w-full h-[300px]"></div>
          </div>

          <div class="reveal glass-card p-7">
            <div class="mb-5">
              <h3 class="text-lg font-bold">职位分布</h3>
              <p class="text-xs mt-1" style="color:var(--text-mute)">按投递状态统计</p>
            </div>
            <div ref="pieChartRef" class="w-full h-[300px]"></div>
          </div>
        </div>
      </section>

      <!-- ============ 推荐职位 ============ -->
      <section class="mb-20">
        <div class="flex items-end justify-between mb-8 reveal">
          <div>
            <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 智能推荐</div>
            <h2 class="text-3xl md:text-4xl font-black tracking-tight">为你推荐</h2>
          </div>
          <router-link to="/jobs" class="text-sm font-semibold" style="color:var(--brand)">更多 →</router-link>
        </div>

        <div class="grid lg:grid-cols-3 gap-5">
          <div v-for="job in recommendedJobs" :key="job.id" class="reveal glass-card job-card-big p-6" @click="goDetail(job.id)">
            <div class="flex items-start justify-between mb-5">
              <div class="w-14 h-14 rounded-2xl flex items-center justify-center text-white font-bold text-lg" :style="{ background: job.logoBg }"><img v-if="job.companyLogo" :src="imageUrl(job.companyLogo)" alt="企业 Logo" class="w-full h-full object-cover rounded-[inherit]" /><span v-else>{{ job.logo }}</span></div>
              <span class="text-xs px-3 py-1 rounded-full font-medium" :style="{ color: job.tagColor, background: job.tagBg }">{{ job.tag }}</span>
            </div>
            <h3 class="text-xl font-bold mb-2">{{ job.title }}</h3>
            <p class="text-sm mb-5" style="color:var(--text-mute)">{{ job.meta }}</p>
            <div class="flex flex-wrap gap-1.5 mb-6">
              <span v-for="t in job.tags" :key="t" class="text-xs px-2.5 py-1 rounded-lg" style="background:color-mix(in srgb,var(--text-mute) 12%,transparent);color:var(--text-soft)">{{ t }}</span>
            </div>
            <div class="flex items-end justify-between pt-5" style="border-top:1px solid var(--card-border)">
              <div class="text-2xl font-black" style="color:var(--brand)">{{ job.salary }}</div>
              <div class="text-xs" style="color:var(--text-mute)">
                <template v-if="job.match != null">匹配度 <b :style="{ color: job.match >= 90 ? '#10b981' : 'var(--brand)' }">{{ job.match }}%</b></template>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 技能 + 雷达 ============ -->
      <section class="mb-20">
        <div class="grid lg:grid-cols-[1.4fr_1fr] gap-5">
          <div class="reveal glass-card p-7">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h3 class="text-lg font-bold">我的技能</h3>
                <p class="text-xs mt-1" style="color:var(--text-mute)">简历中已标注的技能标签</p>
              </div>
              <router-link to="/profile/skills" class="text-sm font-semibold" style="color:var(--brand)">编辑 →</router-link>
            </div>
            <div class="flex flex-wrap gap-3">
              <span v-for="skill in skills" :key="skill.name" class="skill-tag"
                    :style="{ fontSize: skill.size + 'px', background: `color-mix(in srgb, ${skill.color} 12%, transparent)`, color: skill.color, borderColor: `color-mix(in srgb, ${skill.color} 25%, transparent)` }">
                {{ skill.name }}
              </span>
            </div>
          </div>

          <div v-if="false" class="reveal glass-card p-7">
            <div class="mb-5">
              <h3 class="text-lg font-bold">能力雷达</h3>
              <p class="text-xs mt-1" style="color:var(--text-mute)">综合能力评估</p>
            </div>
            <div ref="radarChartRef" class="w-full h-[260px]"></div>
          </div>
        </div>
      </section>

      <!-- ============ 最新职位 + 动态 ============ -->
      <section class="mb-20">
        <div class="grid lg:grid-cols-[1.5fr_1fr] gap-5">
          <div class="reveal glass-card p-7">
            <div class="flex items-center justify-between mb-6">
              <h3 class="text-lg font-bold">最新职位</h3>
              <router-link to="/jobs" class="text-sm font-semibold" style="color:var(--brand)">全部 →</router-link>
            </div>
            <div class="flex flex-col gap-3.5">
              <div v-for="job in latestJobs" :key="job.id" class="job-row" @click="goDetail(job.id)">
                <div class="w-12 h-12 rounded-2xl flex items-center justify-center text-white font-bold flex-shrink-0" :style="{ background: job.logoBg }"><img v-if="job.companyLogo" :src="imageUrl(job.companyLogo)" alt="企业 Logo" class="w-full h-full object-cover rounded-[inherit]" /><span v-else>{{ job.logo }}</span></div>
                <div class="flex-1 min-w-0">
                  <div class="flex items-center gap-2">
                    <span class="font-bold truncate">{{ job.title }}</span>
                    <span class="text-xs px-2 py-0.5 rounded-full" :style="{ color: job.tagColor, background: job.tagBg }">{{ job.tag }}</span>
                  </div>
                  <div class="text-xs mt-1 truncate" style="color:var(--text-mute)">{{ job.meta }}</div>
                </div>
                <div class="text-right flex-shrink-0">
                  <div class="font-black" style="color:var(--brand)">{{ job.salary }}</div>
                  <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ job.time }}</div>
                </div>
              </div>
            </div>
          </div>

          <div class="reveal glass-card p-7">
            <h3 class="text-lg font-bold mb-6">平台动态</h3>
            <div class="flex flex-col gap-4">
              <div v-for="(a, i) in activities" :key="i" class="activity-row">
                <div class="activity-dot" :style="{ background: a.color, color: a.color }"></div>
                <div class="flex-1">
                  <div class="text-sm">{{ a.text }}</div>
                  <div class="text-xs mt-1" style="color:var(--text-mute)">{{ a.time }}</div>
                </div>
              </div>
            </div>

            <div class="divider my-6"></div>

            <h3 class="text-lg font-bold mb-4">热门企业</h3>
            <div class="flex flex-col gap-3.5">
              <div v-for="(c, i) in hotCompanies" :key="c.name" class="company-rank">
                <div class="flex items-center gap-3 flex-1 min-w-0">
                  <span class="text-xs font-bold w-5 text-center" :style="{ color: i < 3 ? 'var(--brand)' : 'var(--text-mute)' }">{{ i + 1 }}</span>
                  <span class="text-sm font-semibold truncate">{{ c.name }}</span>
                </div>
                <div class="flex items-center gap-3 w-32">
                  <div class="flex-1 h-1.5 rounded-full overflow-hidden" style="background:color-mix(in srgb,var(--text-mute) 15%,transparent)">
                    <div class="h-full rounded-full" :style="{ width: c.percent + '%', background: c.color }"></div>
                  </div>
                  <span class="text-xs font-bold w-8 text-right" style="color:var(--text-soft)">{{ c.count }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 学习 + 每日一句 ============ -->
      <section class="grid lg:grid-cols-[1fr_1.6fr] gap-5">
        <div class="reveal glass-card p-7">
          <h3 class="text-lg font-bold mb-6">学习提升</h3>
          <div class="flex flex-col gap-3">
            <router-link v-for="l in learning" :key="l.title" to="#" class="learn-row">
              <div class="w-11 h-11 rounded-2xl flex items-center justify-center flex-shrink-0" :style="{ background: `color-mix(in srgb, ${l.color} 12%, transparent)`, color: l.color }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="l.icon"></svg>
              </div>
              <div class="flex-1 min-w-0">
                <div class="text-sm font-bold truncate">{{ l.title }}</div>
                <div class="text-xs mt-0.5 truncate" style="color:var(--text-mute)">{{ l.desc }}</div>
              </div>
              <svg class="w-4 h-4 flex-shrink-0" style="color:var(--text-mute)" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
            </router-link>
          </div>
        </div>

        <div class="reveal glass-card p-8">
          <div class="flex items-center justify-between mb-6">
            <h3 class="text-lg font-bold">每日一句</h3>
            <span class="text-xs" style="color:var(--text-mute)">{{ today }}</span>
          </div>
          <div class="quote-block">
            <svg class="w-9 h-9 mb-4" style="color:var(--brand);opacity:.35" fill="currentColor" viewBox="0 0 24 24"><path d="M9.983 3v7.391c0 5.704-3.731 9.57-8.983 10.609l-.995-2.151c2.432-.917 3.995-3.638 3.995-5.849h-4v-10h9.983zm14.017 0v7.391c0 5.704-3.748 9.571-9 10.609l-.996-2.151c2.433-.917 3.996-3.638 3.996-5.849h-3.983v-10h9.983z"/></svg>
            <p class="text-xl leading-relaxed font-medium mb-5">{{ quote.text }}</p>
            <p class="text-sm" style="color:var(--text-mute)">— {{ quote.author }}</p>
          </div>
        </div>
      </section>

    </div>
  </div>
</template>

<script setup>
import { imageUrl } from '@/api/file'
import { ref, reactive, onMounted, onBeforeUnmount, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import NavBar from '@/components/NavBar.vue'
import TypeWriter from '@/components/TypeWriter.vue'
import * as echarts from 'echarts'
import { getApplications, getApplicationStats } from '@/api/applications'
import { getJobList } from '@/api/jobs'
import { getMyResume } from '@/api/resume'
import { toDate, formatRelative } from '@/utils/format'

const router = useRouter()
const user = useUserStore()

// 滚动动画（reveal + counter + magnetic）
useScrollAnimations()

// ============ 企业端快捷导航 ============
const companyNav = [
  { path: '/company/dashboard', label: '工作台', color: '#06b6d4', icon: '<rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/>' },
  { path: '/company/jobs', label: '职位管理', color: '#f59e0b', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { path: '/company/resumes', label: '简历管理', color: '#ec4899', icon: '<path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><rect x="8" y="2" width="8" height="4" rx="1"/>' },
  { path: '/company/interviews', label: '面试管理', color: '#8b5cf6', icon: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>' },
  { path: '/company/chat', label: '在线沟通', color: '#14b8a6', icon: '<path d="M3 12c0-3.9 4-7 9-7s9 3.1 9 7-4 7-9 7c-1.4 0-2.7-.2-3.9-.7L3 21l1.3-3.6C3.5 16.2 3 14.2 3 12z"/>' },
]

// ============ 顶部信息 ============
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
})
const today = computed(() => {
  const d = new Date()
  const w = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
  return `${d.getMonth() + 1}月${d.getDate()}日 ${w}`
})
const pendingCount = ref(0)
function refreshData() { loadHome() }

// ============ 快捷操作 ============
const quickActions = computed(() => {
  const base = [
    { label: '投递记录', desc: '查看已投递职位', color: '#5B4BE0', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/><path d="m9 15 2 2 4-4"/>', action: () => router.push('/applications') },
    { label: '面试安排', desc: '查看面试日程', color: '#7C6BFF', icon: '<rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/>', action: () => router.push('/interviews') },
    { label: '简历优化', desc: '提升简历竞争力', color: '#f59e0b', icon: '<circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/>', action: () => router.push('/resume') },
    { label: '收藏职位', desc: '查看已收藏', color: '#3b82f6', icon: '<path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>', action: () => router.push('/jobs') },
  ]
  // 管理员额外显示后台管理入口
  if (user.role === 'admin') {
    base.unshift({ label: '后台管理', desc: '进入管理控制台', color: '#ef4444', icon: '<path d="M3 3h7v9H3zM14 3h7v5h-7zM14 12h7v9h-7zM3 16h7v5H3z"/>', action: () => router.push('/admin/dashboard') })
  }
  return base
})

// ============ 核心数据（个人真实数据） ============
// ============ 核心数据（个人真实数据） ============
const stats = ref([])
const kanban = reactive([
  { key: 'applied', title: '已投递', color: '#5B4BE0', items: [] },
  { key: 'interview', title: '面试中', color: '#f59e0b', items: [] },
  { key: 'offer', title: '已录用', color: '#10b981', items: [] },
  { key: 'rejected', title: '未通过', color: '#ef4444', items: [] },
])
const recommendedJobs = ref([])
const skills = ref([])
const latestJobs = ref([])
const activities = ref([])
const hotCompanies = ref([])

const STATUS_CN = { 0: '待筛选', 1: '已查看', 2: '面试邀约', 3: '已拒绝', 4: '已录用' }
const STATUS_COLOR = { 0: '#5B4BE0', 1: '#7C6BFF', 2: '#f59e0b', 3: '#ef4444', 4: '#10b981' }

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

function normalizeJobCard(j, mode) {
  const company = j.companyName || '企业'
  const logo = company.charAt(0)
  const logoBg = j.color || hashColor(company)
  const tags = parseTags(j.tags).slice(0, 3)
  const salary = j.salary || (j.salaryMin && j.salaryMax ? `${j.salaryMin}-${j.salaryMax}K` : '面议')
  const city = j.city || j.location || '不限'
  const tag = { label: '在招', color: 'var(--brand)', bg: 'color-mix(in srgb,var(--brand) 12%,transparent)' }
  if (mode === 'recommend') {
    return { id: j.id, companyLogo: j.companyLogo, logo, logoBg, tag: tag.label, tagColor: tag.color, tagBg: tag.bg, title: j.title || '未命名职位', meta: `${company} · ${city} · ${j.nature || '全职'}`, tags, salary, match: null }
  }
  return { id: j.id, companyLogo: j.companyLogo, logo, logoBg, tag: tag.label, tagColor: tag.color, tagBg: tag.bg, title: j.title || '未命名职位', meta: `${company} · ${city}`, salary, time: formatRelative(j.publishTime || j.createTime) }
}

function toKanbanItem(a) {
  const company = a.companyName || '企业'
  return { id: a.id, logo: company.charAt(0), logoBg: hashColor(company), title: a.jobTitle || '职位', company, time: formatRelative(a.updateTime || a.applyTime) }
}

// 图表数据
let chartData = { pieData: [], months: [], applyCnt: [], hireCnt: [] }
function buildCharts(apps) {
  const count = {}
  apps.forEach((a) => { const k = Number(a.status); count[k] = (count[k] || 0) + 1 })
  const pieData = [0, 1, 2, 4, 3]
    .map((k) => (count[k] ? { value: count[k], name: STATUS_CN[k], itemStyle: { color: STATUS_COLOR[k] } } : null))
    .filter(Boolean)
  const now = new Date()
  const months = []
  for (let i = 6; i >= 0; i--) months.push(new Date(now.getFullYear(), now.getMonth() - i, 1))
  const keyOf = (d) => d.getFullYear() + '-' + d.getMonth()
  const applyCnt = months.map(() => 0)
  const hireCnt = months.map(() => 0)
  apps.forEach((a) => {
    const d = toDate(a.applyTime)
    if (!d) return
    const idx = months.findIndex((m) => keyOf(m) === keyOf(d))
    if (idx >= 0) {
      applyCnt[idx]++
      if (Number(a.status) === 4) hireCnt[idx]++
    }
  })
  chartData = { pieData, months: months.map((d) => `${d.getMonth() + 1}月`), applyCnt, hireCnt }
}
function updateCharts() {
  if (lineChart) lineChart.setOption({ xAxis: { data: chartData.months }, series: [{ data: chartData.applyCnt }, { data: chartData.hireCnt }] })
  if (pieChart) pieChart.setOption({ series: [{ data: chartData.pieData }] })
}

async function loadHome() {
  try {
    const [ares, jres, rres, sres] = await Promise.all([
      getApplications({ pageNum: 1, pageSize: 1000 }).catch(() => null),
      getJobList({ page: 1, pageSize: 20 }).catch(() => null),
      getMyResume().catch(() => null),
      getApplicationStats().catch(() => null),
    ])
    const apps = (ares && ares.data && ares.data.records) || []
    const count = {}
    apps.forEach((a) => { const k = Number(a.status); count[k] = (count[k] || 0) + 1 })

    // 看板
    const cols = { applied: [], interview: [], offer: [], rejected: [] }
    apps.forEach((a) => {
      const st = Number(a.status)
      const item = toKanbanItem(a)
      if (st === 4) cols.offer.push(item)
      else if (st === 3) cols.rejected.push(item)
      else if (st === 2) cols.interview.push(item)
      else cols.applied.push(item)
    })
    kanban.forEach((col) => { col.items = cols[col.key].slice(0, 4) })

    // 职位
    const jobs = (jres && jres.data && jres.data.records) || []
    recommendedJobs.value = jobs.slice(0, 3).map((j) => normalizeJobCard(j, 'recommend'))
    latestJobs.value = jobs.slice(0, 4).map((j) => normalizeJobCard(j, 'latest'))

    // 技能（来自简历）
    const skillPalette = ['#5B4BE0', '#7C6BFF', '#5B4BE0', '#A78BFA', '#10b981', '#3b82f6', '#f59e0b', '#3b82f6', '#7C6BFF']
    const sk = rres && rres.data ? parseTags(rres.data.skills) : []
    skills.value = sk.map((name, i) => ({ name, size: 13 + (i % 3), color: skillPalette[i % skillPalette.length] }))

    // 热门企业（按在招职位数聚合）
    const companyCount = {}
    jobs.forEach((j) => { const c = j.companyName || '企业'; companyCount[c] = (companyCount[c] || 0) + 1 })
    const ranked = Object.entries(companyCount).map(([name, count]) => ({ name, count })).sort((a, b) => b.count - a.count).slice(0, 6)
    const maxCount = ranked.length ? ranked[0].count : 1
    ranked.forEach((c) => { c.percent = Math.round((c.count / maxCount) * 100); c.color = hashColor(c.name) })
    hotCompanies.value = ranked

    // 平台动态（由投递记录生成）
    activities.value = apps
      .slice()
      .sort((a, b) => new Date(b.updateTime || b.applyTime || 0) - new Date(a.updateTime || a.applyTime || 0))
      .slice(0, 4)
      .map((a) => ({
        text: `你投递的「${a.jobTitle || '职位'}」当前状态：${STATUS_CN[Number(a.status)] || '处理中'}`,
        time: formatRelative(a.updateTime || a.applyTime),
        color: STATUS_COLOR[Number(a.status)] || '#5B4BE0',
      }))

    // 统计卡片（个人）
    const st = (sres && sres.data) || {}
    const jobTotal = (jres && jres.data && typeof jres.data.total === 'number') ? jres.data.total : jobs.length
    stats.value = [
      { label: '我的投递', value: st.total ?? apps.length, accent: '#5B4BE0', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/><path d="m9 15 2 2 4-4"/>' },
      { label: '面试邀约', value: st.interview ?? (count[2] || 0), accent: '#f59e0b', icon: '<rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/>' },
      { label: '已录用', value: st.hired ?? (count[4] || 0), accent: '#10b981', icon: '<circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/>' },
      { label: '在招职位', value: jobTotal, accent: '#3b82f6', icon: '<rect x="2" y="7" width="20" height="14" rx="2"/><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>' },
    ]

    // 待处理
    pendingCount.value = (st.pending || 0) + (st.viewed || 0)

    // 图表
    buildCharts(apps)
    updateCharts()
  } catch (e) {
    console.error('首页数据加载失败', e)
  }
}


const learning = [
  { title: 'Java 面试高频考点', desc: '32 节课 · 8.5 小时', color: '#5B4BE0', icon: '<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>' },
  { title: '前端工程化实战', desc: '24 节课 · 6.2 小时', color: '#7C6BFF', icon: '<polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/>' },
  { title: '算法与数据结构精讲', desc: '40 节课 · 12 小时', color: '#f59e0b', icon: '<path d="M12 2v20M2 12h20"/>' },
]

const quote = {
  text: '成功不是将来才有的，而是从决定去做的那一刻起，持续累积而成。',
  author: '俞敏洪',
}

// ============ 图表 ============
const lineChartRef = ref(null)
const pieChartRef = ref(null)
const radarChartRef = ref(null)
let lineChart = null
let pieChart = null
let radarChart = null

function getColors() {
  const isDark = document.documentElement.classList.contains('dark')
  return {
    isDark,
    textColor: isDark ? '#9DA2B8' : '#575C75',
    lineColor: isDark ? 'rgba(124,107,255,.12)' : 'rgba(0,0,0,.06)',
    borderBg: isDark ? '#0A0A0F' : '#ffffff',
  }
}

function initCharts() {
  const { textColor, lineColor, borderBg } = getColors()

  lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    grid: { left: 40, right: 16, top: 20, bottom: 32 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category', boundaryGap: false,
      data: chartData.months,
      axisLine: { lineStyle: { color: lineColor } },
      axisLabel: { color: textColor, fontSize: 12 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: lineColor } },
      axisLabel: { color: textColor, fontSize: 12 },
    },
    series: [
      {
        name: '投递', type: 'line', smooth: true,
        data: chartData.applyCnt,
        lineStyle: { width: 3, color: '#5B4BE0' },
        itemStyle: { color: '#5B4BE0' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(91,75,224,.28)' },
            { offset: 1, color: 'rgba(91,75,224,0)' },
          ])},
      },
      {
        name: '录用', type: 'line', smooth: true,
        data: chartData.hireCnt,
        lineStyle: { width: 3, color: '#A78BFA' },
        itemStyle: { color: '#A78BFA' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(167,139,250,.25)' },
            { offset: 1, color: 'rgba(167,139,250,0)' },
          ])},
      },
    ],
  })

  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: 0, top: 'center', textStyle: { color: textColor, fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['52%', '78%'], center: ['36%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 8, borderColor: borderBg, borderWidth: 3 },
      label: { show: false },
      data: chartData.pieData,
    }],
  })

  if (radarChartRef.value) {
    radarChart = echarts.init(radarChartRef.value)
  radarChart.setOption({
    radar: {
      indicator: [
        { name: '编程', max: 100 }, { name: '沟通', max: 100 },
        { name: '团队', max: 100 }, { name: '学习', max: 100 },
        { name: '抗压', max: 100 },
      ],
      radius: '68%',
      axisName: { color: textColor, fontSize: 11 },
      splitLine: { lineStyle: { color: lineColor } },
      splitArea: { areaStyle: { color: ['transparent', 'transparent'] } },
      axisLine: { lineStyle: { color: lineColor } },
    },
    series: [{
      type: 'radar',
      data: [{
        value: [92, 78, 85, 88, 80], name: '我的能力',
        itemStyle: { color: '#5B4BE0' },
        areaStyle: { color: 'rgba(91,75,224,.28)' },
        lineStyle: { color: '#5B4BE0', width: 2 },
      }],
    }],
  })
  }
}

function handleResize() {
  lineChart?.resize()
  pieChart?.resize()
  radarChart?.resize()
}

function goDetail(id) { router.push(`/jobs/${id}`) }

// ============ 生命周期 ============
onMounted(() => {
  initCharts()
  loadHome()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  pieChart?.dispose()
  radarChart?.dispose()
})
</script>

<style scoped>
/* ============ 页面基础：亮色纯白 ============ */
.home-page {
  position: relative;
  overflow-x: hidden;
  background: #ffffff;
  color: var(--text, #14172A);
}
html.dark .home-page {
  background: var(--bg, #000);
  color: var(--text, #F2F3F8);
}

/* ============ 背景光斑（保留氛围感） ============ */
.bg-glow {
  position: fixed; z-index: 0; border-radius: 50%;
  filter: blur(140px); pointer-events: none;
  transition: opacity .6s;
}
.bg-glow.g1 {
  width: 60vw; height: 60vw; background: var(--glow-1, rgba(124,107,255,.35));
  top: -25vw; left: -15vw;
  animation: drift1 24s ease-in-out infinite;
}
.bg-glow.g2 {
  width: 50vw; height: 50vw; background: var(--glow-2, rgba(91,75,224,.25));
  bottom: -20vw; right: -10vw;
  animation: drift2 28s ease-in-out infinite;
}
html.dark .bg-glow { opacity: .55; }
@keyframes drift1 {
  0%,100% { transform: translate(0,0) scale(1); }
  50% { transform: translate(6vw,4vh) scale(1.1); }
}
@keyframes drift2 {
  0%,100% { transform: translate(0,0) scale(1); }
  50% { transform: translate(-5vw,-6vh) scale(1.15); }
}

/* ============ 玻璃卡片 ============ */
.glass {
  background: var(--nav-bg, rgba(255,255,255,.55));
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid var(--card-border, rgba(0,0,0,.10));
}

.glass-card {
  background: var(--card, rgba(248,249,252,.72));
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid var(--card-border, rgba(0,0,0,.10));
  border-radius: 28px;
  transition:
    transform .5s cubic-bezier(.16,1,.3,1),
    box-shadow .5s cubic-bezier(.16,1,.3,1),
    border-color .4s,
    background .4s;
  will-change: transform;
}
html.dark .glass-card {
  background: linear-gradient(180deg, rgba(20,20,28,.72), rgba(10,10,15,.6));
  border-color: rgba(124, 107, 255, .18);
}
.glass-card:hover {
  transform: translateY(-4px);
  border-color: rgba(0, 0, 0, .18);
  box-shadow: 0 24px 48px -24px rgba(0, 0, 0, .15);
}
html.dark .glass-card:hover {
  border-color: rgba(124, 107, 255, .4);
  box-shadow: 0 24px 56px -24px rgba(124, 107, 255, .4);
}

/* ============ 滚动淡入 ============ */
.reveal {
  opacity: 0;
  transform: translateY(32px);
  transition: opacity .9s cubic-bezier(.16,1,.3,1), transform .9s cubic-bezier(.16,1,.3,1);
}
.reveal.show { opacity: 1; transform: translateY(0); }

/* ============ 渐变文字 / 脉冲点 ============ */
.grad-text {
  background: linear-gradient(120deg, var(--brand, #5B4BE0), var(--accent, #7C6BFF), #A78BFA);
  background-size: 300% 300%;
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: gradMove 8s ease infinite;
}
@keyframes gradMove {
  0%,100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.pulse-dot {
  position: relative;
  display: inline-block;
  width: 6px; height: 6px;
  border-radius: 50%;
  background: var(--brand, #5B4BE0);
}
.pulse-dot::after {
  content: "";
  position: absolute; inset: -3px;
  border-radius: 50%;
  background: var(--brand, #5B4BE0);
  opacity: .5;
  animation: pulseRing 1.8s ease-out infinite;
}
@keyframes pulseRing {
  0% { transform: scale(.8); opacity: .6; }
  100% { transform: scale(2.4); opacity: 0; }
}

/* ============ 按钮 ============ */
.btn-brand {
  display: inline-flex; align-items: center; justify-content: center;
  color: var(--brand, #5B4BE0);
  background: #ECEDF2;
  border: 1px solid #C9CBD4;
  box-shadow: 0 2px 6px -2px rgba(0, 0, 0, .08);
  transition: transform .3s cubic-bezier(.16,1,.3,1), box-shadow .3s, background .3s, border-color .3s, color .3s;
  cursor: pointer;
}
.btn-brand:hover {
  transform: translateY(-3px);
  background: #E3E5EC;
  border-color: #A9ACB8;
  box-shadow: 0 10px 22px -8px rgba(0, 0, 0, .22);
}
.btn-brand:active {
  transform: translateY(-1px) scale(.96);
  background: #DDE0E8;
  border-color: #8E91A0;
}
html.dark .btn-brand {
  color: #fff;
  background: linear-gradient(135deg, var(--brand, #7C6BFF), var(--brand-2, #6B5AE0));
  border: 1px solid rgba(167, 139, 250, .35);
}
html.dark .btn-brand:hover { box-shadow: 0 16px 40px -8px rgba(124, 107, 255, .8); }

.btn-ghost {
  display: inline-flex; align-items: center; justify-content: center;
  color: var(--brand, #5B4BE0);
  background: rgba(0, 0, 0, .04);
  border: 1px solid rgba(0, 0, 0, .12);
  transition: all .3s cubic-bezier(.16,1,.3,1);
  cursor: pointer;
}
.btn-ghost:hover {
  transform: translateY(-3px);
  background: rgba(0, 0, 0, .07);
  border-color: rgba(0, 0, 0, .25);
  box-shadow: 0 10px 22px -10px rgba(0, 0, 0, .18);
}
.btn-ghost:active { transform: translateY(-1px) scale(.97); }
html.dark .btn-ghost {
  color: #C4B5FD;
  background: rgba(124, 107, 255, .08);
  border-color: rgba(124, 107, 255, .35);
}
html.dark .btn-ghost:hover { background: rgba(124, 107, 255, .18); }

/* ============ 迷你柱状 ============ */
.mini-bars {
  display: flex;
  align-items: flex-end;
  gap: 4px;
  height: 36px;
}
.mini-bar {
  flex: 1;
  border-radius: 3px;
  transition: all .3s;
}

/* ============ 快捷入口 ============ */
.quick-action {
  cursor: pointer;
  color: inherit;
  text-align: left;
}
.quick-action:active { transform: translateY(-1px) scale(.98); }

/* ============ 企业端快捷导航 chip ============ */
.company-nav-chip {
  text-decoration: none;
  color: var(--text);
  border-radius: 12px;
  transition: transform .25s, box-shadow .25s, border-color .25s, color .25s;
}
.company-nav-chip:hover {
  transform: translateY(-2px);
  color: var(--chip-color, var(--brand));
  border-color: color-mix(in srgb, var(--chip-color, var(--brand)) 35%, var(--glass-border));
  box-shadow: 0 8px 24px -8px color-mix(in srgb, var(--chip-color, var(--brand)) 30%, transparent);
}
.company-nav-chip svg { color: var(--chip-color, var(--brand)); }

/* ============ 管理员入口 ============ */
.admin-entry {
  display: flex;
  align-items: center;
  gap: 24px;
  text-decoration: none;
  color: inherit;
  position: relative;
  overflow: hidden;
  border: 1px solid color-mix(in srgb, var(--brand) 25%, var(--glass-border));
  background: linear-gradient(135deg,
    color-mix(in srgb, var(--brand) 8%, var(--glass-bg-strong)),
    var(--glass-bg)
  );
}
.admin-entry::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -10%;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, color-mix(in srgb, var(--brand) 18%, transparent), transparent 70%);
  pointer-events: none;
}
html.dark .admin-entry {
  border-color: rgba(124, 107, 255, .25);
  background: linear-gradient(135deg,
    rgba(124, 107, 255, .08),
    rgba(20, 20, 30, .45)
  );
}
.admin-entry:hover {
  transform: translateY(-4px);
  box-shadow: 0 24px 60px -12px var(--shadow-strong);
  border-color: color-mix(in srgb, var(--brand) 45%, var(--glass-border));
}
html.dark .admin-entry:hover {
  box-shadow: 0 24px 60px -12px rgba(124, 107, 255, .4);
}
.admin-entry-icon {
  width: 56px;
  height: 56px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--brand);
  color: #fff;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}
html.dark .admin-entry-icon { background: var(--accent); }
.admin-entry-arrow {
  color: var(--brand);
  transition: transform .3s cubic-bezier(.16,1,.3,1);
  position: relative;
  z-index: 1;
}
html.dark .admin-entry-arrow { color: var(--accent); }
.admin-entry:hover .admin-entry-arrow {
  transform: translateX(6px);
}

/* ============ 看板 ============ */
.kanban-item {
  padding: 10px 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, .55);
  border: 1px solid var(--card-border, rgba(0,0,0,.08));
  transition: transform .25s, border-color .25s;
  cursor: pointer;
}
.kanban-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 0, 0, .2);
}
html.dark .kanban-item {
  background: rgba(255, 255, 255, .04);
  border-color: rgba(124, 107, 255, .18);
}
html.dark .kanban-item:hover { border-color: rgba(124, 107, 255, .45); }

/* ============ 职位行 ============ */
.job-row, .recommend-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  border-radius: 18px;
  cursor: pointer;
  transition: background .25s, transform .25s, border-color .25s;
}
.job-row:hover, .recommend-row:hover {
  background: rgba(0, 0, 0, .04);
  transform: translateX(4px);
}
html.dark .job-row:hover, html.dark .recommend-row:hover {
  background: rgba(124, 107, 255, .10);
}

/* 大号职位卡片 */
.job-card-big {
  cursor: pointer;
}
.job-card-big:active { transform: translateY(-1px) scale(.995); }

/* ============ 技能标签 ============ */
.skill-tag {
  display: inline-block;
  padding: 6px 14px;
  border-radius: 999px;
  font-weight: 600;
  border: 1px solid transparent;
  transition: transform .25s;
  cursor: default;
}
.skill-tag:hover { transform: translateY(-2px) scale(1.06); }

/* ============ 企业排行 ============ */
.company-rank {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* ============ 学习行 ============ */
.learn-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 16px;
  transition: all .3s cubic-bezier(.16,1,.3,1);
  color: inherit;
}
.learn-row:hover {
  background: rgba(0, 0, 0, .04);
  transform: translateX(4px);
}
html.dark .learn-row:hover { background: rgba(124, 107, 255, .10); }

/* ============ 每日一句 ============ */
.quote-block {
  padding: 28px;
  border-radius: 24px;
  background: linear-gradient(135deg, color-mix(in srgb, var(--brand, #5B4BE0) 8%, transparent), color-mix(in srgb, var(--accent, #7C6BFF) 6%, transparent));
  border: 1px solid var(--card-border, rgba(0,0,0,.08));
}
html.dark .quote-block {
  background: linear-gradient(135deg, rgba(124,107,255,.10), rgba(167,139,250,.05));
  border-color: rgba(124, 107, 255, .22);
}

/* ============ 动态 ============ */
.activity-row {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}
.activity-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  margin-top: 8px;
  flex-shrink: 0;
  box-shadow: 0 0 0 4px color-mix(in srgb, currentColor 15%, transparent);
}

/* ============ 图例点 ============ */
.dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; }
.dot-blue { background: #5B4BE0; }
.dot-violet { background: #A78BFA; }

/* ============ 数字 ============ */
.counter {
  font-variant-numeric: tabular-nums;
  background: linear-gradient(180deg, var(--text, #14172A), var(--text-soft, #575C75));
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}
html.dark .counter {
  background: linear-gradient(180deg, #fff, #A78BFA);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

/* ============ 分割线 ============ */
.divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--line, rgba(0,0,0,.07)), transparent);
}
</style>
