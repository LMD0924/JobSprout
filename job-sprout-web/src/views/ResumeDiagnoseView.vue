<template>
  <div class="resume-diagnose-page min-h-screen">
    <!-- 背景 -->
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
        { label: 'AI 模拟面试', to: '/ai-interview' },
        { label: '简历诊断', to: '/resume-diagnose' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— AI 职业加速器</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">AI 简历诊断</h1>
        <p class="text-lg" style="color:var(--text-soft)">智能审视简历的每一处细节，匹配理想岗位，让优势被看见</p>
      </section>

      <!-- ============ 诊断表单 ============ -->
      <section class="reveal glass-card p-6 md:p-8 mb-8">
        <div class="grid lg:grid-cols-[1fr_auto] gap-6 items-end">
          <div>
            <div class="section-head">
              <div class="head-icon">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M9 15h6M9 11h3"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">开始简历诊断</h3>
                <p class="text-xs mt-1" style="color:var(--text-mute)">输入目标职位，AI 将从多个维度评估你的简历竞争力</p>
              </div>
            </div>
            <div class="grid md:grid-cols-2 gap-5 mt-7">
              <div class="form-field">
                <label class="form-label">目标职位 <span class="required">*</span></label>
                <input class="form-input" v-model="diagnoseForm.targetJob" placeholder="如：前端开发工程师" @keyup.enter="startDiagnose" />
              </div>
              <div class="form-field">
                <label class="form-label">简历 ID <span class="optional">选填</span></label>
                <input class="form-input" v-model="diagnoseForm.resumeId" placeholder="留空则使用当前简历" />
              </div>
            </div>
          </div>
          <button class="magnetic btn-brand px-7 py-3 rounded-xl text-sm font-semibold flex items-center justify-center gap-2 whitespace-nowrap" :disabled="diagnoseLoading" @click="startDiagnose">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83"/><circle cx="12" cy="12" r="3"/></svg>
            {{ diagnoseLoading ? '诊断中...' : '开始诊断' }}
          </button>
        </div>
        <div v-if="diagnoseError" class="error-box mt-5">
          <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/></svg>
          <span>{{ diagnoseError }}</span>
        </div>
      </section>

      <!-- ============ 诊断报告 ============ -->
      <section v-if="report" class="reveal">
        <div class="flex items-center justify-between mb-6 flex-wrap gap-3">
          <h3 class="text-xl font-bold flex items-center gap-2">
            <svg class="w-5 h-5" style="color:var(--brand)" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 3v18h18"/><path d="m19 9-5 5-4-4-3 3"/></svg>
            {{ viewingHistory ? '历史诊断详情' : '诊断报告' }}
            <span class="text-sm font-normal" style="color:var(--text-mute)">· {{ reportTarget }}</span>
          </h3>
          <button v-if="viewingHistory" class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold" @click="closeHistoryReport">返回</button>
        </div>

        <!-- 总分 + 维度 -->
        <div class="glass-card p-6 md:p-8 mb-6">
          <div class="grid md:grid-cols-[auto_1fr] gap-8 items-center">
            <div class="score-hero">
              <div class="score-hero-num" :style="{ color: scoreColor(report.score) }">{{ report.score }}</div>
              <div class="score-hero-total">/ 100</div>
              <div class="score-hero-label">综合竞争力</div>
              <span class="score-hero-tag" :style="{ color: scoreColor(report.score), background: colorMix(scoreColor(report.score), 13) }">{{ scoreLevel(report.score) }}</span>
            </div>
            <div>
              <h4 class="text-lg font-bold mb-2">{{ scoreVerdict(report.score) }}</h4>
              <p class="text-sm leading-relaxed mb-6" style="color:var(--text-soft)">{{ report.summary || 'AI 已完成对你简历的多维度评估，详细结果如下。' }}</p>
              <div class="flex items-center justify-between mb-3">
                <span class="text-sm font-semibold">能力维度</span>
                <span class="text-xs" style="color:var(--text-mute)">{{ report.dimensions.length }} 个维度</span>
              </div>
              <div v-if="report.dimensions.length" class="dimension-grid">
                <div v-for="(dim, i) in report.dimensions" :key="i" class="dimension-item">
                  <div class="flex items-center justify-between mb-1.5">
                    <span class="text-xs font-medium truncate">{{ dim.name }}</span>
                    <span class="text-xs font-bold" :style="{ color: scoreColor(dim.score) }">{{ dim.score }}</span>
                  </div>
                  <div class="dim-track"><div class="dim-fill" :style="{ width: clampScore(dim.score) + '%', background: scoreColor(dim.score) }"></div></div>
                  <div v-if="dim.comment" class="text-xs mt-1.5 truncate" style="color:var(--text-mute)">{{ dim.comment }}</div>
                </div>
              </div>
              <p v-else class="text-sm" style="color:var(--text-mute)">暂无维度评分数据</p>
            </div>
          </div>
        </div>

        <!-- 优点 / 短板 / 建议 -->
        <div class="grid lg:grid-cols-3 gap-6 mb-10">
          <div class="glass-card p-6">
            <h4 class="report-section-title" style="--pc:#22c55e">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 2 15 8l6 1-4.5 4 1 6-5.5-3-5.5 3 1-6L3 9l6-1z"/></svg>
              核心优势
            </h4>
            <ul v-if="report.strengths.length" class="point-list">
              <li v-for="(s, i) in report.strengths" :key="i"><span class="point-dot" style="background:#22c55e"></span><span>{{ s }}</span></li>
            </ul>
            <p v-else class="text-sm" style="color:var(--text-mute)">暂无记录</p>
          </div>
          <div class="glass-card p-6">
            <h4 class="report-section-title" style="--pc:#f59e0b">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><path d="M12 9v4M12 17h.01"/></svg>
              待提升短板
            </h4>
            <ul v-if="report.weaknesses.length" class="point-list">
              <li v-for="(s, i) in report.weaknesses" :key="i"><span class="point-dot" style="background:#f59e0b"></span><span>{{ s }}</span></li>
            </ul>
            <p v-else class="text-sm" style="color:var(--text-mute)">暂无记录</p>
          </div>
          <div class="glass-card p-6">
            <h4 class="report-section-title" style="--pc:#3b82f6">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4z"/></svg>
              改进建议
            </h4>
            <ol v-if="report.suggestions.length" class="point-list ordered">
              <li v-for="(s, i) in report.suggestions" :key="i"><span class="point-num">{{ i + 1 }}</span><span>{{ s }}</span></li>
            </ol>
            <p v-else class="text-sm" style="color:var(--text-mute)">暂无建议</p>
          </div>
        </div>
      </section>

      <!-- ============ 人岗匹配 + 技能管理 ============ -->
      <div class="grid lg:grid-cols-2 gap-6 mb-10">
        <!-- 人岗匹配 -->
        <section class="reveal glass-card p-6 md:p-7">
          <div class="flex items-center justify-between mb-6 gap-3">
            <div class="flex items-center gap-3">
              <div class="mini-icon" style="--mc:#ec4899">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 7h-3a2 2 0 0 1-2-2V2"/><path d="M9 18a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h7l4 4v10a2 2 0 0 1-2 2z"/><path d="M9 12h8M9 16h6"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">人岗匹配</h3>
                <p class="text-xs" style="color:var(--text-mute)">你的技能与岗位的契合度</p>
              </div>
            </div>
            <button class="btn-ghost px-3 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5" :disabled="matchLoading" @click="loadMatches">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 12a9 9 0 1 1-2.64-6.36"/><path d="M21 3v6h-6"/></svg>
              {{ matchLoading ? '刷新中' : '刷新' }}
            </button>
          </div>

          <div v-if="matchLoading && !matches.length" class="py-12 text-center">
            <div class="spinner mx-auto mb-4"></div>
            <p class="text-sm" style="color:var(--text-soft)">正在计算匹配度...</p>
          </div>
          <div v-else-if="matchError" class="py-10 text-center">
            <svg class="w-9 h-9 mx-auto mb-3" style="color:#ef4444" fill="none" stroke="currentColor" stroke-width="1.6" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/></svg>
            <p class="text-sm mb-3" style="color:var(--text-soft)">{{ matchError }}</p>
            <button class="btn-ghost px-4 py-2 rounded-xl text-xs font-semibold" @click="loadMatches">重新加载</button>
          </div>
          <div v-else-if="!matches.length" class="py-12 text-center" style="color:var(--text-mute)">
            <svg class="w-12 h-12 mx-auto mb-3" fill="none" stroke="currentColor" stroke-width="1.4" viewBox="0 0 24 24"><path d="M20 7h-3a2 2 0 0 1-2-2V2"/><path d="M9 18a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h7l4 4v10a2 2 0 0 1-2 2z"/></svg>
            <p class="text-sm">暂无匹配数据，试试先管理你的技能</p>
          </div>
          <div v-else class="flex flex-col gap-4">
            <div v-for="(m, i) in matches" :key="m.id ?? i" class="match-card">
              <div class="flex items-start justify-between gap-3 mb-2">
                <div class="min-w-0">
                  <h4 class="font-bold text-sm truncate">{{ m.jobTitle }}</h4>
                  <p v-if="m.companyName" class="text-xs mt-0.5" style="color:var(--text-mute)">{{ m.companyName }}</p>
                </div>
                <span class="match-score" :style="{ color: scoreColor(m.score) }">{{ m.score }}%</span>
              </div>
              <div class="match-track mb-3"><div class="match-fill" :style="{ width: clampScore(m.score) + '%', background: scoreColor(m.score) }"></div></div>
              <div class="flex flex-wrap gap-1.5">
                <span v-for="(s, si) in m.matchedSkills.slice(0, 6)" :key="'m'+si" class="skill-tag matched">✓ {{ s }}</span>
                <span v-for="(s, si) in m.missingSkills.slice(0, 4)" :key="'x'+si" class="skill-tag missing">✕ {{ s }}</span>
              </div>
            </div>
          </div>
        </section>

        <!-- 技能管理 -->
        <section class="reveal glass-card p-6 md:p-7">
          <div class="flex items-center gap-3 mb-6">
            <div class="mini-icon" style="--mc:#06b6d4">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 2 15 8l6 1-4.5 4 1 6-5.5-3-5.5 3 1-6L3 9l6-1z"/></svg>
            </div>
            <div>
              <h3 class="text-lg font-bold">技能管理</h3>
              <p class="text-xs" style="color:var(--text-mute)">维护技能标签与熟练度，提升匹配精度</p>
            </div>
          </div>

          <!-- 添加技能 -->
          <div class="add-skill-bar">
            <input class="add-skill-input" v-model="skillInput" placeholder="输入技能名称，回车添加" @keyup.enter="addSkill" />
            <button class="btn-brand px-4 py-2.5 rounded-xl text-sm font-semibold flex-shrink-0" @click="addSkill">添加</button>
          </div>

          <div v-if="skillsLoading" class="py-10 text-center">
            <div class="spinner mx-auto mb-4"></div>
            <p class="text-sm" style="color:var(--text-soft)">正在加载技能...</p>
          </div>
          <div v-else-if="skillsError" class="py-10 text-center">
            <p class="text-sm mb-3" style="color:var(--text-soft)">{{ skillsError }}</p>
            <button class="btn-ghost px-4 py-2 rounded-xl text-xs font-semibold" @click="loadSkills">重新加载</button>
          </div>
          <div v-else-if="!skills.length" class="py-10 text-center" style="color:var(--text-mute)">
            <p class="text-sm">还没有技能，添加一个吧</p>
          </div>
          <div v-else class="skill-list">
            <div v-for="(s, i) in skills" :key="i" class="skill-item">
              <div class="flex items-center justify-between gap-2 mb-2">
                <div class="flex items-center gap-2 min-w-0">
                  <span class="font-semibold text-sm truncate">{{ s.name }}</span>
                  <span class="category-tag">{{ s.category }}</span>
                </div>
                <div class="flex items-center gap-1">
                  <div class="star-group">
                    <button v-for="star in 5" :key="star" class="star-btn" :style="{ color: star <= s.level ? '#f59e0b' : 'var(--text-mute)' }" @click="s.level = star" :title="`设为 ${star} 星`">
                      <svg class="w-4 h-4" :fill="star <= s.level ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="1.6" viewBox="0 0 24 24"><path d="M12 2 15 8l6 1-4.5 4 1 6-5.5-3-5.5 3 1-6L3 9l6-1z"/></svg>
                    </button>
                  </div>
                  <button class="skill-remove" title="删除" @click="removeSkill(i)">&times;</button>
                </div>
              </div>
            </div>
          </div>

          <div class="flex justify-end mt-5 pt-4" style="border-top:1px solid var(--line)">
            <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" :disabled="skillsSaving || !skills.length" @click="saveSkillList">
              {{ skillsSaving ? '保存中...' : '保存技能' }}
            </button>
          </div>
        </section>
      </div>

      <!-- ============ 历史诊断记录 ============ -->
      <section class="reveal">
        <div class="flex items-center justify-between mb-5 flex-wrap gap-3">
          <div>
            <h3 class="text-xl font-bold">历史诊断记录</h3>
            <p class="text-xs mt-1" style="color:var(--text-mute)">每一次诊断，都是更了解自己的开始</p>
          </div>
          <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-1.5" :disabled="historyLoading" @click="loadHistory">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 12a9 9 0 1 1-2.64-6.36"/><path d="M21 3v6h-6"/></svg>
            {{ historyLoading ? '刷新中...' : '刷新' }}
          </button>
        </div>

        <div v-if="historyLoading && !history.length" class="glass-card p-12 text-center">
          <div class="spinner mx-auto mb-4"></div>
          <p class="text-sm" style="color:var(--text-soft)">正在加载历史记录...</p>
        </div>
        <div v-else-if="historyError" class="glass-card p-8 text-center">
          <svg class="w-10 h-10 mx-auto mb-3" style="color:#ef4444" fill="none" stroke="currentColor" stroke-width="1.6" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/></svg>
          <p class="text-sm mb-4" style="color:var(--text-soft)">{{ historyError }}</p>
          <button class="btn-ghost px-5 py-2 rounded-xl text-sm font-semibold" @click="loadHistory">重新加载</button>
        </div>
        <div v-else-if="!history.length" class="glass-card empty-state">
          <div class="empty-icon">
            <svg class="w-12 h-12" fill="none" stroke="currentColor" stroke-width="1.4" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M9 13h6M9 17h6"/></svg>
          </div>
          <h4 class="text-lg font-bold mt-4">还没有诊断记录</h4>
          <p class="text-sm mt-2" style="color:var(--text-mute)">完成第一次诊断，这里会记录你的每一步提升</p>
        </div>
        <div v-else class="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
          <button v-for="h in history" :key="h.id" class="history-card glass-card p-5 text-left" @click="openHistory(h)">
            <div class="flex items-start justify-between gap-2 mb-3">
              <h4 class="font-bold truncate">{{ h.targetJob }}</h4>
              <span class="history-arrow">→</span>
            </div>
            <div class="flex items-center justify-between pt-3" style="border-top:1px solid var(--line)">
              <div>
                <div class="text-xs" style="color:var(--text-mute)">诊断得分</div>
                <div class="text-2xl font-black mt-0.5" :style="{ color: h.score == null ? 'var(--text-mute)' : scoreColor(h.score) }">{{ h.score == null ? '—' : h.score }}</div>
              </div>
              <div class="text-xs text-right" style="color:var(--text-mute)">{{ formatDate(h.createTime) }}</div>
            </div>
          </button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { formatDate } from '@/utils/format'
import {
  aiResumeDiagnose, aiResumeHistory, aiResumeDetail,
  matchJobs, saveSkills, getSkills,
} from '@/api/boost'

useScrollAnimations()

// ---------- 诊断 ----------
const diagnoseForm = reactive({ targetJob: '', resumeId: '' })
const diagnoseLoading = ref(false)
const diagnoseError = ref('')
const report = ref(null)
const reportTarget = ref('')
const viewingHistory = ref(false)

// ---------- 历史 ----------
const history = ref([])
const historyLoading = ref(false)
const historyError = ref('')

// ---------- 人岗匹配 ----------
const matches = ref([])
const matchLoading = ref(false)
const matchError = ref('')

// ---------- 技能 ----------
const skills = ref([])
const skillsLoading = ref(false)
const skillsSaving = ref(false)
const skillsError = ref('')
const skillInput = ref('')

const num = (v, fb = 0) => {
  if (v === undefined || v === null || v === '') return fb
  const n = Number(v)
  return Number.isFinite(n) ? n : fb
}
const arr = (v) => (Array.isArray(v) ? v : v ? [v] : [])

function toText(v) {
  if (v === null || v === undefined) return ''
  if (typeof v === 'string') return v.trim()
  if (Array.isArray(v)) return v.map(toText).filter(Boolean).join('、')
  if (typeof v === 'object') {
    const s = v.text || v.title || v.content || v.description || v.detail || v.point || v.name || v.advice || v.suggestion
    return s ? toText(s) : Object.values(v).map(toText).filter(Boolean).join(' ')
  }
  return String(v)
}

function scoreColor(v) {
  const n = num(v, 0)
  return n >= 80 ? '#22c55e' : n >= 60 ? '#f59e0b' : '#ef4444'
}
function scoreLevel(v) {
  const n = num(v, 0)
  return n >= 80 ? '优秀' : n >= 60 ? '良好' : '待提升'
}
function scoreVerdict(v) {
  const n = num(v, 0)
  if (n >= 80) return '简历表现优秀，竞争力突出！'
  if (n >= 60) return '基础扎实，仍有优化空间'
  return '建议重点优化简历结构与表达'
}
function clampScore(v) {
  return Math.max(0, Math.min(100, num(v, 0)))
}
function colorMix(hex, pct) {
  return `color-mix(in srgb, ${hex} ${pct}%, transparent)`
}

// dimensions 兼容数组 [{name,score}] 与对象 {name: score}
function normalizeDimensions(raw) {
  if (Array.isArray(raw)) {
    return raw.map((x, i) => {
      if (typeof x === 'string') return { name: x, score: 0, comment: '' }
      const o = x || {}
      return {
        name: toText(o.name || o.title || o.dimension || o.label || o.key) || `维度 ${i + 1}`,
        score: num(o.score ?? o.value ?? o.rate ?? o.point ?? o.progress, 0),
        comment: toText(o.comment || o.description || o.detail || o.desc),
      }
    })
  }
  if (raw && typeof raw === 'object') {
    return Object.entries(raw).map(([k, v]) => {
      if (v && typeof v === 'object' && !Array.isArray(v)) {
        return {
          name: toText(v.name || v.title || k),
          score: num(v.score ?? v.value ?? v.rate ?? v.point ?? v.progress, 0),
          comment: toText(v.comment || v.description || v.detail || v.desc),
        }
      }
      return { name: k, score: num(v, 0), comment: '' }
    })
  }
  return []
}

function normalizeReport(raw) {
  const d = raw && typeof raw === 'object' ? raw : {}
  return {
    id: d.id,
    score: num(d.score ?? d.totalScore ?? d.matchScore, 0),
    dimensions: normalizeDimensions(d.dimensions),
    strengths: arr(d.strengths || d.advantages || d.merits || d.highlights || d.goodPoints).map(toText).filter(Boolean),
    weaknesses: arr(d.weaknesses || d.weakness || d.shortcomings || d.disadvantages || d.problems || d.limitations).map(toText).filter(Boolean),
    suggestions: arr(d.suggestions || d.advice || d.improvements || d.recommendations || d.tips).map(toText).filter(Boolean),
    summary: toText(d.summary || d.overall || d.comment || d.evaluation || d.conclusion),
  }
}

async function startDiagnose() {
  const targetJob = diagnoseForm.targetJob.trim()
  if (!targetJob) {
    ElNotification({ title: '请填写目标职位', message: '目标职位不能为空', type: 'warning' })
    return
  }
  diagnoseLoading.value = true
  diagnoseError.value = ''
  try {
    const payload = { targetJob }
    if (diagnoseForm.resumeId.trim()) payload.resumeId = diagnoseForm.resumeId.trim()
    const res = await aiResumeDiagnose(payload)
    report.value = normalizeReport(res?.data)
    reportTarget.value = targetJob
    viewingHistory.value = false
    window.scrollTo({ top: 0, behavior: 'smooth' })
    ElNotification({ title: '诊断完成', message: '你的简历分析报告已生成', type: 'success' })
    await loadHistory()
  } catch (e) {
    console.error('简历诊断失败', e)
    diagnoseError.value = e?.result?.message || e?.message || '诊断失败，请稍后重试'
    ElNotification.error({ title: '诊断失败', message: diagnoseError.value })
  } finally {
    diagnoseLoading.value = false
  }
}

async function loadHistory() {
  historyLoading.value = true
  historyError.value = ''
  try {
    const res = await aiResumeHistory()
    const d = res?.data
    const list = Array.isArray(d) ? d : d?.records || d?.list || d?.items || []
    history.value = list.map((h) => ({
      id: h.id,
      targetJob: h.targetJob || h.jobTitle || h.position || h.title || '未命名诊断',
      score: h.score ?? h.totalScore ?? null,
      createTime: h.createTime || h.createdAt || h.updateTime,
    }))
  } catch (e) {
    console.error('诊断历史加载失败', e)
    historyError.value = e?.result?.message || e?.message || '历史记录加载失败'
  } finally {
    historyLoading.value = false
  }
}

async function openHistory(h) {
  try {
    const res = await aiResumeDetail(h.id)
    report.value = normalizeReport(res?.data)
    reportTarget.value = h.targetJob
    viewingHistory.value = true
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    console.error('诊断详情加载失败', e)
    ElNotification.error({ title: '加载失败', message: e?.result?.message || e?.message || '请稍后重试' })
  }
}

function closeHistoryReport() {
  report.value = null
  viewingHistory.value = false
}

// ---------- 人岗匹配 ----------
function normalizeSkillNames(v) {
  return arr(v).map((s) => {
    if (typeof s === 'string') return s
    if (s && typeof s === 'object') return toText(s.name || s.skillName || s.skill || s.title || s)
    return toText(s)
  }).filter(Boolean)
}

async function loadMatches() {
  matchLoading.value = true
  matchError.value = ''
  try {
    const res = await matchJobs()
    const d = res?.data
    const list = Array.isArray(d) ? d : d?.list || d?.records || d?.items || d?.matches || []
    matches.value = list.map((m) => {
      const o = m || {}
      return {
        id: o.id ?? o.jobId,
        jobTitle: o.jobTitle || o.title || o.position || o.name || '未知职位',
        companyName: o.companyName || o.company || '',
        score: num(o.matchScore ?? o.score ?? o.matchRate ?? o.rate ?? o.percentage ?? o.matchPercent, 0),
        matchedSkills: normalizeSkillNames(o.matchedSkills || o.matchSkills || o.matched || o.skills),
        missingSkills: normalizeSkillNames(o.missingSkills || o.lackSkills || o.unmatchedSkills || o.missing || o.lack),
      }
    })
  } catch (e) {
    console.error('人岗匹配加载失败', e)
    matchError.value = e?.result?.message || e?.message || '匹配数据加载失败'
  } finally {
    matchLoading.value = false
  }
}

// ---------- 技能管理 ----------
async function loadSkills() {
  skillsLoading.value = true
  skillsError.value = ''
  try {
    const res = await getSkills()
    const d = res?.data
    const list = Array.isArray(d) ? d : d?.skills || d?.list || d?.records || []
    skills.value = list.map((s) => {
      const o = s || {}
      return {
        name: toText(o.name || o.skillName || o.skill || o.title),
        level: Math.max(1, Math.min(5, num(o.level ?? o.proficiency ?? o.star ?? o.stars, 1))),
        category: toText(o.category || o.type || o.categoryName) || '专业技能',
      }
    }).filter((s) => s.name)
  } catch (e) {
    console.error('技能加载失败', e)
    skillsError.value = e?.result?.message || e?.message || '技能加载失败'
  } finally {
    skillsLoading.value = false
  }
}

function addSkill() {
  const name = skillInput.value.trim()
  if (!name) {
    ElNotification({ title: '请输入技能名称', message: '技能名称不能为空', type: 'warning' })
    return
  }
  if (skills.value.some((s) => s.name === name)) {
    ElNotification({ title: '技能已存在', message: '该技能已在列表中', type: 'warning' })
    return
  }
  skills.value.push({ name, level: 3, category: '专业技能' })
  skillInput.value = ''
}

function removeSkill(i) {
  skills.value.splice(i, 1)
}

async function saveSkillList() {
  if (!skills.value.length) {
    ElNotification({ title: '暂无技能', message: '请先添加至少一个技能', type: 'info' })
    return
  }
  skillsSaving.value = true
  try {
    await saveSkills({
      skills: skills.value.map((s) => ({ name: s.name, level: s.level, category: s.category })),
    })
    ElNotification({ title: '保存成功', message: '技能列表已更新', type: 'success' })
    await loadSkills()
    await loadMatches()
  } catch (e) {
    console.error('技能保存失败', e)
    ElNotification.error({ title: '保存失败', message: e?.result?.message || e?.message || '请稍后重试' })
  } finally {
    skillsSaving.value = false
  }
}

onMounted(() => {
  loadHistory()
  loadMatches()
  loadSkills()
})
</script>

<style scoped>
.section-head { display: flex; align-items: center; gap: 14px; }
.head-icon {
  width: 44px; height: 44px; border-radius: 14px; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  color: var(--brand); background: color-mix(in srgb, var(--brand) 13%, transparent);
}
.form-field { display: flex; flex-direction: column; gap: 7px; }
.form-label { font-size: 13px; font-weight: 600; color: var(--text-soft); }
.required { color: #ef4444; }
.optional { font-weight: 400; font-size: 11px; color: var(--text-mute); }
.form-input {
  width: 100%; padding: 11px 14px; border-radius: 14px; outline: none;
  border: 1px solid var(--glass-border);
  background: color-mix(in srgb, var(--glass-bg) 70%, transparent);
  color: var(--text); font-size: 14px;
  transition: border-color .15s, box-shadow .15s, background .15s;
}
.form-input:focus {
  border-color: var(--brand);
  background: var(--glass-bg-strong);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand) 14%, transparent);
}
.error-box {
  display: flex; align-items: center; gap: 8px; padding: 12px 14px;
  border-radius: 12px; font-size: 13px; color: #dc2626;
  background: color-mix(in srgb, #ef4444 10%, transparent);
  border: 1px solid color-mix(in srgb, #ef4444 25%, transparent);
}

/* 报告总览 */
.score-hero {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  min-width: 170px; padding: 22px; border-radius: 20px;
  background: color-mix(in srgb, var(--brand) 6%, var(--bg-deep));
  border: 1px solid color-mix(in srgb, var(--brand) 14%, transparent);
}
.score-hero-num { font-size: 64px; font-weight: 900; line-height: 1; }
.score-hero-total { font-size: 13px; margin-top: 2px; color: var(--text-mute); }
.score-hero-label { font-size: 13px; margin-top: 10px; font-weight: 600; color: var(--text-soft); }
.score-hero-tag { margin-top: 12px; padding: 4px 14px; border-radius: 999px; font-size: 12px; font-weight: 700; }

.dimension-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 14px 22px; }
.dim-track { height: 6px; border-radius: 999px; overflow: hidden; background: color-mix(in srgb, var(--text-mute) 20%, transparent); }
.dim-fill { height: 100%; border-radius: 999px; transition: width .5s ease; }

.report-section-title { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 700; margin-bottom: 18px; color: var(--pc); }
.point-list { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 12px; }
.point-list li { display: flex; align-items: flex-start; gap: 10px; font-size: 13px; line-height: 1.6; color: var(--text-soft); }
.point-dot { width: 7px; height: 7px; border-radius: 50%; flex-shrink: 0; margin-top: 7px; }
.point-num {
  width: 20px; height: 20px; border-radius: 6px; flex-shrink: 0; margin-top: 1px;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; font-weight: 700; color: #fff; background: #3b82f6;
}

/* 人岗匹配 & 技能 */
.mini-icon {
  width: 40px; height: 40px; border-radius: 12px; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  color: var(--mc); background: color-mix(in srgb, var(--mc) 13%, transparent);
}
.match-card { padding: 14px 16px; border-radius: 14px; background: var(--bg-deep); border: 1px solid var(--card-border); }
.match-score { font-size: 20px; font-weight: 900; flex-shrink: 0; }
.match-track { height: 6px; border-radius: 999px; overflow: hidden; background: color-mix(in srgb, var(--text-mute) 20%, transparent); }
.match-fill { height: 100%; border-radius: 999px; transition: width .5s ease; }
.skill-tag { padding: 3px 9px; border-radius: 7px; font-size: 11px; font-weight: 500; }
.skill-tag.matched { color: #16a34a; background: color-mix(in srgb, #22c55e 13%, transparent); }
.skill-tag.missing { color: #d97706; background: color-mix(in srgb, #f59e0b 13%, transparent); }

.add-skill-bar { display: flex; gap: 8px; margin-bottom: 16px; }
.add-skill-input {
  flex: 1; min-width: 0; padding: 10px 14px; border-radius: 12px; outline: none;
  border: 1px solid var(--glass-border);
  background: color-mix(in srgb, var(--glass-bg) 70%, transparent);
  color: var(--text); font-size: 13px;
}
.add-skill-input:focus { border-color: var(--brand); }
.skill-list { display: flex; flex-direction: column; gap: 8px; max-height: 320px; overflow-y: auto; }
.skill-item { padding: 12px 14px; border-radius: 12px; background: var(--bg-deep); border: 1px solid var(--card-border); }
.category-tag { padding: 2px 8px; border-radius: 6px; font-size: 10px; white-space: nowrap; color: var(--brand); background: color-mix(in srgb, var(--brand) 12%, transparent); }
.star-group { display: flex; gap: 1px; }
.star-btn { padding: 2px; line-height: 0; transition: transform .12s; }
.star-btn:hover { transform: scale(1.2); }
.skill-remove { width: 22px; height: 22px; border-radius: 6px; font-size: 18px; line-height: 1; color: var(--text-mute); }
.skill-remove:hover { color: #ef4444; background: color-mix(in srgb, #ef4444 12%, transparent); }

/* 历史 */
.history-card { cursor: pointer; transition: transform .25s, border-color .25s, box-shadow .25s; }
.history-card:hover { transform: translateY(-3px); border-color: color-mix(in srgb, var(--brand) 30%, var(--glass-border)); box-shadow: 0 12px 30px -12px color-mix(in srgb, var(--brand) 30%, transparent); }
.history-arrow { color: var(--brand); font-size: 18px; font-weight: 700; flex-shrink: 0; }
.empty-state { text-align: center; padding: 60px 20px; color: var(--text-mute); }
.empty-icon {
  width: 78px; height: 78px; border-radius: 22px; margin: 0 auto;
  display: flex; align-items: center; justify-content: center;
  background: color-mix(in srgb, var(--brand) 8%, var(--bg-deep)); color: var(--text-mute);
}
.spinner {
  width: 34px; height: 34px; border-radius: 50%;
  border: 3px solid color-mix(in srgb, var(--brand) 20%, transparent);
  border-top-color: var(--brand); animation: spin .8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

button:disabled { opacity: .55; cursor: not-allowed; transform: none !important; }

@media (max-width: 640px) {
  .score-hero-num { font-size: 50px; }
}
</style>
