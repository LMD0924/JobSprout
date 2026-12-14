<template>
  <div class="ai-interview-page min-h-screen">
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
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">AI 模拟面试</h1>
        <p class="text-lg" style="color:var(--text-soft)">还原真实面试场景，智能点评每一句回答，助你从容上场</p>
      </section>

      <!-- ============ 阶段1：开始面板 ============ -->
      <section v-if="stage === 'setup'" class="reveal glass-card p-6 md:p-8 mb-10">
        <div class="grid lg:grid-cols-[1fr_300px] gap-8">
          <div>
            <div class="section-head">
              <div class="head-icon">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 20V10"/><path d="M12 10c0-3 2-5 5-5 0 3-2 5-5 5z"/><path d="M12 13c0-2.5-1.8-4.5-4.5-4.5 0 2.5 1.8 4.5 4.5 4.5z"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">开启一场模拟面试</h3>
                <p class="text-xs mt-1" style="color:var(--text-mute)">填写目标岗位，AI 将为你生成针对性面试题</p>
              </div>
            </div>

            <div class="grid md:grid-cols-2 gap-5 mt-7">
              <div class="form-field">
                <label class="form-label">目标职位 <span class="required">*</span></label>
                <input class="form-input" v-model="form.jobTitle" placeholder="如：Java 后端开发工程师" @keyup.enter="startInterview" />
              </div>
              <div class="form-field">
                <label class="form-label">公司名称 <span class="optional">选填</span></label>
                <input class="form-input" v-model="form.companyName" placeholder="如：字节跳动" />
              </div>
            </div>
            <div class="form-field mt-5">
              <label class="form-label">面试方向</label>
              <select class="form-input form-select" v-model="form.direction">
                <option value="技术面">技术面</option>
                <option value="项目面">项目面</option>
                <option value="HR面">HR 面</option>
              </select>
            </div>

            <div v-if="errorMsg" class="error-box mt-5">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/></svg>
              <span>{{ errorMsg }}</span>
            </div>

            <div class="flex justify-end mt-7">
              <button class="magnetic btn-brand px-7 py-3 rounded-xl text-sm font-semibold flex items-center gap-2" :disabled="loading" @click="startInterview">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m5 3 14 9-14 9V3z"/></svg>
                {{ loading ? '正在生成题目...' : '开始面试' }}
              </button>
            </div>
          </div>

          <!-- 右侧介绍 -->
          <aside class="intro-panel">
            <div class="intro-title">面试流程</div>
            <div class="intro-step"><span class="intro-num">1</span><div><b>生成题目</b><p>根据岗位与方向定制面试题</p></div></div>
            <div class="intro-step"><span class="intro-num">2</span><div><b>逐题作答</b><p>结合经历组织你的回答</p></div></div>
            <div class="intro-step"><span class="intro-num">3</span><div><b>智能点评</b><p>多维分析，给出改进建议</p></div></div>
            <div class="intro-tip">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4M12 8h.01"/></svg>
              <span>建议使用 STAR 法则作答，STAR = 情境、任务、行动、结果。</span>
            </div>
          </aside>
        </div>
      </section>

      <!-- ============ 阶段2：答题 ============ -->
      <section v-else-if="stage === 'answering'" class="reveal">
        <!-- 顶部信息条 -->
        <div class="glass-card p-5 mb-6">
          <div class="flex flex-col md:flex-row md:items-center gap-4">
            <div class="flex items-center gap-3 min-w-0">
              <div class="head-icon"><svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/></svg></div>
              <div class="min-w-0">
                <h3 class="font-bold truncate">{{ session.jobTitle }}<span v-if="session.companyName" class="font-normal" style="color:var(--text-soft)"> · {{ session.companyName }}</span></h3>
                <p class="text-xs mt-1" style="color:var(--text-mute)">{{ directionLabel(session.direction) }} · 共 {{ questions.length }} 题</p>
              </div>
            </div>
            <div class="flex-1"></div>
            <div class="progress-wrap">
              <div class="flex items-center justify-between text-xs mb-1.5">
                <span style="color:var(--text-mute)">作答进度</span>
                <span class="font-semibold" style="color:var(--brand)">{{ answeredCount }} / {{ questions.length }}</span>
              </div>
              <div class="progress-track"><div class="progress-fill" :style="{ width: progressPercent + '%' }"></div></div>
            </div>
          </div>
        </div>

        <div class="grid lg:grid-cols-[250px_1fr] gap-6">
          <!-- 题目标签导航 -->
          <aside class="glass-card p-5 h-fit">
            <div class="flex items-center justify-between mb-4">
              <h4 class="text-sm font-bold">题目导航</h4>
              <span class="text-xs" style="color:var(--text-mute)">{{ answeredCount }}/{{ questions.length }}</span>
            </div>
            <div class="q-nav-list">
              <button
                v-for="(q, i) in questions"
                :key="q.id"
                class="q-nav-item"
                :class="{ active: activeQIndex === i, done: isAnswered(q.id) }"
                @click="activeQIndex = i"
              >
                <span class="q-nav-num">{{ String(i + 1).padStart(2, '0') }}</span>
                <span class="q-nav-text truncate">{{ q.question || `第 ${i + 1} 题` }}</span>
                <span v-if="isAnswered(q.id)" class="q-nav-check">✓</span>
              </button>
            </div>
            <div class="mt-5 pt-4" style="border-top:1px solid var(--line)">
              <button class="btn-ghost w-full py-2.5 rounded-xl text-sm font-semibold" @click="exitInterview">退出面试</button>
            </div>
          </aside>

          <!-- 当前题 -->
          <div class="glass-card p-6 md:p-8">
            <template v-if="currentQuestion">
              <div class="flex items-center justify-between mb-5 flex-wrap gap-2">
                <div class="flex items-center gap-2">
                  <span class="q-index-badge">Q{{ activeQIndex + 1 }}</span>
                  <span class="q-category" :class="'cat-' + catKey(currentQuestion.category)">{{ categoryLabel(currentQuestion.category) }}</span>
                </div>
                <span class="text-xs" style="color:var(--text-mute)">第 {{ activeQIndex + 1 }} / {{ questions.length }} 题</span>
              </div>

              <h3 class="text-xl md:text-2xl font-bold leading-relaxed mb-4">{{ currentQuestion.question }}</h3>

              <div v-if="currentQuestion.hint" class="hint-box mb-5">
                <svg class="w-4 h-4 flex-shrink-0 mt-0.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M9 18h6M10 22h4"/><path d="M15.09 14c.18-.98.65-1.74 1.41-2.5A4.65 4.65 0 0 0 18 8 6 6 0 0 0 6 8c0 1 .23 2.23 1.5 3.5A4.61 4.61 0 0 1 8.91 14"/></svg>
                <span><b>答题提示：</b>{{ currentQuestion.hint }}</span>
              </div>

              <textarea class="answer-textarea" v-model="answers[currentQuestion.id]" rows="9" placeholder="在这里输入你的回答，建议结合具体经历与数据，使用 STAR 法则作答..."></textarea>

              <div class="flex items-center justify-between mt-6 gap-3 flex-wrap">
                <div class="flex gap-2">
                  <button class="btn-ghost px-4 py-2.5 rounded-xl text-sm font-semibold" :disabled="activeQIndex === 0" @click="activeQIndex--">上一题</button>
                  <button class="btn-ghost px-4 py-2.5 rounded-xl text-sm font-semibold" :disabled="activeQIndex >= questions.length - 1" @click="activeQIndex++">下一题</button>
                </div>
                <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-2" :disabled="submitting" @click="submitInterview">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><path d="m9 11 3 3L22 4"/></svg>
                  {{ submitting ? '正在生成报告...' : '提交并生成报告' }}
                </button>
              </div>
            </template>
            <div v-else class="empty-state">
              <p style="color:var(--text-mute)">暂无题目，请返回重新生成</p>
              <button class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold mt-4" @click="stage='setup'">返回设置</button>
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 阶段3/4：报告 / 历史详情 ============ -->
      <section v-else-if="(stage === 'report' || stage === 'detail') && report" class="reveal">
        <div class="flex items-center justify-between mb-6 flex-wrap gap-3">
          <div class="text-sm" style="color:var(--text-mute)">
            {{ stage === 'detail' ? '历史面试详情' : '本次面试报告' }} · <span class="font-semibold" style="color:var(--text)">{{ reportJobTitle }}</span>
            <span v-if="reportDetailDirection"> · {{ reportDetailDirection }}</span>
          </div>
          <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-1.5" @click="backToSetup">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m15 18-6-6 6-6"/></svg>
            返回
          </button>
        </div>

        <!-- 总览 -->
        <div class="glass-card p-6 md:p-8 mb-6">
          <div class="grid md:grid-cols-[auto_1fr] gap-8 items-center">
            <div class="ring-wrap">
              <svg class="score-ring" viewBox="0 0 120 120">
                <circle cx="60" cy="60" r="50" fill="none" stroke="var(--card-border)" stroke-width="9" />
                <circle cx="60" cy="60" r="50" fill="none" :stroke="scoreColor(report.totalScore)" stroke-width="9" stroke-linecap="round"
                  :stroke-dasharray="ringCircumference" :stroke-dashoffset="ringOffset(report.totalScore)" transform="rotate(-90 60 60)" />
              </svg>
              <div class="ring-center">
                <div class="ring-num" :style="{ color: scoreColor(report.totalScore) }">{{ report.totalScore }}</div>
                <div class="ring-label">综合得分</div>
              </div>
            </div>
            <div>
              <span class="score-tag" :style="{ color: scoreColor(report.totalScore), background: colorMix(scoreColor(report.totalScore), 13) }">{{ scoreLevel(report.totalScore) }}</span>
              <h2 class="text-2xl md:text-3xl font-black mt-4 mb-3">{{ scoreVerdict(report.totalScore) }}</h2>
              <p class="text-sm leading-relaxed" style="color:var(--text-soft)">{{ report.summary || 'AI 已完成对你的面试回答分析，详见下方逐题点评与改进建议。' }}</p>
            </div>
          </div>
        </div>

        <!-- 优点 / 建议 -->
        <div class="grid lg:grid-cols-2 gap-6 mb-6">
          <div class="glass-card p-6">
            <h3 class="section-title" style="--pc:#22c55e">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 2 15 8l6 1-4.5 4 1 6-5.5-3-5.5 3 1-6L3 9l6-1z"/></svg>
              优势亮点
            </h3>
            <ul v-if="report.strengths.length" class="point-list">
              <li v-for="(s, i) in report.strengths" :key="i"><span class="point-dot" style="background:#22c55e"></span><span>{{ s }}</span></li>
            </ul>
            <p v-else class="text-sm" style="color:var(--text-mute)">暂未记录明显优势</p>
          </div>
          <div class="glass-card p-6">
            <h3 class="section-title" style="--pc:#3b82f6">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4z"/></svg>
              改进建议
            </h3>
            <ol v-if="report.suggestions.length" class="point-list ordered">
              <li v-for="(s, i) in report.suggestions" :key="i"><span class="point-num">{{ i + 1 }}</span><span>{{ s }}</span></li>
            </ol>
            <p v-else class="text-sm" style="color:var(--text-mute)">暂无改进建议</p>
          </div>
        </div>

        <!-- 逐题点评 -->
        <div class="glass-card p-6 md:p-8 mb-6">
          <h3 class="text-lg font-bold mb-5 flex items-center gap-2">
            <svg class="w-5 h-5" style="color:var(--brand)" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M8 13h8M8 17h8"/></svg>
            逐题点评
          </h3>
          <div v-if="report.questions.length" class="review-list">
            <div v-for="item in report.questions" :key="item.no" class="review-item">
              <div class="flex items-start gap-3">
                <span class="q-index-badge flex-shrink-0">Q{{ item.no }}</span>
                <div class="flex-1 min-w-0">
                  <div class="font-semibold text-sm leading-relaxed">{{ item.question || `第 ${item.no} 题` }}</div>
                  <div v-if="item.answer" class="answer-quote">{{ item.answer }}</div>
                  <div v-if="item.comment" class="comment-box">
                    <b>点评：</b>{{ item.comment }}
                    <template v-if="item.strengths.length">
                      <div class="mt-2" style="color:#16a34a"><b>亮点：</b>{{ item.strengths.join('、') }}</div>
                    </template>
                    <template v-if="item.suggestions.length">
                      <div class="mt-1" style="color:#2563eb"><b>建议：</b>{{ item.suggestions.join('；') }}</div>
                    </template>
                  </div>
                </div>
                <div v-if="item.score !== null" class="item-score" :style="{ color: scoreColor(item.score) }">{{ item.score }}</div>
              </div>
            </div>
          </div>
          <p v-else class="text-sm" style="color:var(--text-mute)">暂无逐题点评数据</p>
        </div>

        <div class="flex justify-center gap-3 flex-wrap">
          <button class="btn-ghost px-6 py-2.5 rounded-xl text-sm font-semibold" @click="backToSetup">返回列表</button>
          <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="resetAndStart">再练一场</button>
        </div>
      </section>

      <!-- ============ 报告加载态 ============ -->
      <section v-else-if="stage === 'detail' && loading" class="reveal glass-card p-16 text-center">
        <div class="spinner mx-auto mb-4"></div>
        <p style="color:var(--text-soft)">正在加载面试详情...</p>
      </section>

      <!-- ============ 历史记录 ============ -->
      <section v-if="stage !== 'answering'" class="reveal">
        <div class="flex items-center justify-between mb-5 flex-wrap gap-3">
          <div>
            <h3 class="text-xl font-bold">历史面试记录</h3>
            <p class="text-xs mt-1" style="color:var(--text-mute)">回顾每一次练习的成长轨迹</p>
          </div>
          <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-1.5" :disabled="historyLoading" @click="loadHistory">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 12a9 9 0 1 1-2.64-6.36"/><path d="M21 3v6h-6"/></svg>
            {{ historyLoading ? '刷新中...' : '刷新' }}
          </button>
        </div>

        <div v-if="historyLoading && !history.length" class="glass-card p-12 text-center">
          <div class="spinner mx-auto mb-4"></div>
          <p style="color:var(--text-soft)">正在加载历史记录...</p>
        </div>
        <div v-else-if="historyError" class="glass-card p-8 text-center">
          <svg class="w-10 h-10 mx-auto mb-3" style="color:#ef4444" fill="none" stroke="currentColor" stroke-width="1.6" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/></svg>
          <p class="text-sm mb-4" style="color:var(--text-soft)">{{ historyError }}</p>
          <button class="btn-ghost px-5 py-2 rounded-xl text-sm font-semibold" @click="loadHistory">重新加载</button>
        </div>
        <div v-else-if="!history.length" class="glass-card empty-state">
          <div class="empty-icon">
            <svg class="w-12 h-12" fill="none" stroke="currentColor" stroke-width="1.4" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/></svg>
          </div>
          <h4 class="text-lg font-bold mt-4">还没有面试记录</h4>
          <p class="text-sm mt-2" style="color:var(--text-mute)">完成第一场模拟面试，这里会留下你的成长足迹</p>
        </div>
        <div v-else class="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
          <button v-for="h in history" :key="h.id" class="history-card glass-card p-5 text-left" @click="openHistory(h)">
            <div class="flex items-start justify-between gap-2 mb-3">
              <h4 class="font-bold truncate">{{ h.jobTitle }}</h4>
              <span class="status-badge" :class="statusLabel(h.status).cls">{{ statusLabel(h.status).text }}</span>
            </div>
            <div class="text-xs mb-3 truncate" style="color:var(--text-mute)">{{ h.companyName ? h.companyName + ' · ' : '' }}{{ directionLabel(h.direction) }}</div>
            <div class="flex items-center justify-between pt-3" style="border-top:1px solid var(--line)">
              <div>
                <div class="text-xs" style="color:var(--text-mute)">综合得分</div>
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
import { aiInterviewStart, aiInterviewSubmit, aiInterviewHistory, aiInterviewDetail } from '@/api/boost'

useScrollAnimations()

const stage = ref('setup')
const form = reactive({ jobTitle: '', companyName: '', direction: '技术面' })
const session = ref({ sessionId: null, jobTitle: '', companyName: '', direction: '' })
const questions = ref([])
const answers = ref({})
const activeQIndex = ref(0)
const loading = ref(false)
const submitting = ref(false)
const errorMsg = ref('')

const report = ref(null)
const reportJobTitle = ref('')

const history = ref([])
const historyLoading = ref(false)
const historyError = ref('')

const currentQuestion = computed(() => questions.value[activeQIndex.value] || null)
const answeredCount = computed(() => questions.value.filter((q) => isAnswered(q.id)).length)
const progressPercent = computed(() => (questions.value.length ? Math.round((answeredCount.value / questions.value.length) * 100) : 0))
const reportDetailDirection = computed(() => (stage.value === 'detail' ? session.value.direction : ''))

const ringCircumference = 2 * Math.PI * 50
function ringOffset(v) {
  const n = Math.max(0, Math.min(100, Number(v) || 0))
  return ringCircumference * (1 - n / 100)
}

function isAnswered(id) {
  return !!(answers.value[id] || '').trim()
}

function directionLabel(d) {
  if (!d) return '—'
  return d === 'HR面' ? 'HR 面' : d
}

function categoryLabel(c) {
  const m = { 技术: '技术', 项目: '项目', HR: 'HR', technical: '技术', project: '项目', hr: 'HR', behavior: 'HR', behavioral: 'HR' }
  return m[c] || c || '综合'
}

function catKey(c) {
  const s = String(c || '').toLowerCase()
  if (s.includes('hr') || s.includes('行为') || s.includes('behavior')) return 'hr'
  if (s.includes('项目') || s.includes('project')) return 'project'
  return 'tech'
}

function scoreColor(v) {
  const n = Number(v) || 0
  return n >= 80 ? '#22c55e' : n >= 60 ? '#f59e0b' : '#ef4444'
}
function scoreLevel(v) {
  const n = Number(v) || 0
  return n >= 80 ? '优秀' : n >= 60 ? '良好' : '待提升'
}
function scoreVerdict(v) {
  const n = Number(v) || 0
  if (n >= 80) return '表现出色，继续保持！'
  if (n >= 60) return '表现不错，仍有提升空间'
  return '继续加油，针对性练习会更好'
}
function colorMix(hex, pct) {
  return `color-mix(in srgb, ${hex} ${pct}%, transparent)`
}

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

// 兼容后端 report 字段命名差异
function normalizeReport(raw) {
  const d = raw && typeof raw === 'object' ? raw : {}
  const r = d.report && typeof d.report === 'object' && !Array.isArray(d.report) ? d.report : d
  const num = (v, fb = null) => {
    if (v === undefined || v === null || v === '') return fb
    const n = Number(v)
    return Number.isFinite(n) ? n : fb
  }
  const arr = (v) => (Array.isArray(v) ? v : v ? [v] : [])

  const totalScore = num(d.totalScore ?? r.totalScore ?? d.score ?? r.score, 0)
  const summary = toText(r.summary || r.overall || r.overallComment || r.generalComment || r.comment || r.evaluation || r.conclusion || d.summary)

  const rawQs = r.questions || r.details || r.questionReviews || r.reviews || r.questionComments || r.itemReviews || r.results || []
  const questionsList = arr(rawQs).map((q, i) => {
    if (typeof q === 'string') {
      return { no: i + 1, question: q, category: '', score: null, comment: '', answer: '', strengths: [], suggestions: [] }
    }
    const o = q || {}
    return {
      no: num(o.no ?? o.index ?? o.questionNo, i + 1),
      question: toText(o.question || o.questionText || o.title || o.content || o.name),
      category: toText(o.category || o.type),
      score: num(o.score ?? o.questionScore ?? o.point ?? o.rating, null),
      comment: toText(o.comment || o.review || o.feedback || o.analysis || o.evaluation || o.detail || o.description),
      answer: toText(o.answer || o.userAnswer || o.answerText),
      strengths: arr(o.strengths || o.advantages || o.merits || o.highlights || o.goodPoints).map(toText).filter(Boolean),
      suggestions: arr(o.suggestions || o.advice || o.improvements || o.recommendations || o.tips).map(toText).filter(Boolean),
    }
  })

  const strengths = arr(r.strengths || r.advantages || r.merits || r.highlights || r.goodPoints || d.strengths).map(toText).filter(Boolean)
  const suggestions = arr(r.suggestions || r.advice || r.improvements || r.recommendations || r.tips || d.suggestions).map(toText).filter(Boolean)

  return { totalScore, summary, questions: questionsList, strengths, suggestions }
}

async function startInterview() {
  const jobTitle = form.jobTitle.trim()
  if (!jobTitle) {
    ElNotification({ title: '请填写目标职位', message: '目标职位不能为空', type: 'warning' })
    return
  }
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await aiInterviewStart({
      jobTitle,
      companyName: form.companyName.trim() || undefined,
      direction: form.direction,
    })
    const d = res?.data || {}
    const qs = Array.isArray(d.questions) ? d.questions : []
    if (!qs.length && !d.sessionId && !d.id) {
      ElNotification({ title: '生成失败', message: '未获取到面试题目，请稍后重试', type: 'warning' })
      return
    }
    session.value = {
      sessionId: d.sessionId ?? d.id ?? null,
      jobTitle,
      companyName: form.companyName.trim(),
      direction: form.direction,
    }
    questions.value = qs.map((q, i) => ({
      id: q.id ?? q.questionId ?? i,
      question: q.question || q.questionText || q.content || '',
      category: q.category || q.type || '',
      hint: q.hint || q.tip || (Array.isArray(q.tips) ? q.tips.join('；') : q.tips) || '',
    }))
    answers.value = {}
    questions.value.forEach((q) => { answers.value[q.id] = '' })
    activeQIndex.value = 0
    report.value = null
    errorMsg.value = ''
    stage.value = 'answering'
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    console.error('面试生成失败', e)
    errorMsg.value = e?.result?.message || e?.message || '生成失败，请稍后重试'
    ElNotification.error({ title: '面试生成失败', message: errorMsg.value })
  } finally {
    loading.value = false
  }
}

async function submitInterview() {
  const unanswered = questions.value.filter((q) => !isAnswered(q.id)).length
  if (unanswered) {
    const idx = questions.value.findIndex((q) => !isAnswered(q.id))
    if (idx >= 0) activeQIndex.value = idx
    ElNotification({ title: '还有题目未作答', message: `请完成剩余 ${unanswered} 道题后再提交`, type: 'warning' })
    return
  }
  if (!session.value.sessionId) {
    ElNotification({ title: '无法提交', message: '会话信息缺失，请重新开始面试', type: 'warning' })
    return
  }
  submitting.value = true
  try {
    const payload = {
      answers: questions.value.map((q) => ({ questionId: q.id, answer: (answers.value[q.id] || '').trim() })),
    }
    const res = await aiInterviewSubmit(session.value.sessionId, payload)
    report.value = normalizeReport(res?.data)
    reportJobTitle.value = session.value.jobTitle
    stage.value = 'report'
    window.scrollTo({ top: 0, behavior: 'smooth' })
    ElNotification({ title: '报告已生成', message: '你的面试表现分析已完成', type: 'success' })
    await loadHistory()
  } catch (e) {
    console.error('面试提交失败', e)
    ElNotification.error({ title: '提交失败', message: e?.result?.message || e?.message || '请稍后重试' })
  } finally {
    submitting.value = false
  }
}

function statusLabel(s) {
  const v = String(s ?? '').toUpperCase()
  if (['COMPLETED', 'COMPLETE', 'DONE', 'FINISHED', '1', 'SUCCESS', 'REPORTED'].includes(v)) return { text: '已完成', cls: 'done' }
  if (['PENDING', 'IN_PROGRESS', 'PROCESSING', '0', 'DOING', 'ONGOING'].includes(v)) return { text: '进行中', cls: 'doing' }
  if (!v) return { text: '已完成', cls: 'done' }
  return { text: String(s), cls: 'done' }
}

async function loadHistory() {
  historyLoading.value = true
  historyError.value = ''
  try {
    const res = await aiInterviewHistory()
    const d = res?.data
    const list = Array.isArray(d) ? d : d?.records || d?.list || d?.items || []
    history.value = list.map((h) => ({
      id: h.id,
      jobTitle: h.jobTitle || h.position || h.title || '未命名面试',
      companyName: h.companyName || h.company || '',
      direction: h.direction || h.interviewType || h.type || '',
      score: h.totalScore ?? h.score ?? null,
      status: h.status ?? h.state,
      createTime: h.createTime || h.createdAt || h.completeTime || h.startTime,
    }))
  } catch (e) {
    console.error('历史面试加载失败', e)
    historyError.value = e?.result?.message || e?.message || '历史记录加载失败'
  } finally {
    historyLoading.value = false
  }
}

async function openHistory(h) {
  loading.value = true
  try {
    const res = await aiInterviewDetail(h.id)
    const d = res?.data || {}
    report.value = normalizeReport(d)
    reportJobTitle.value = d.jobTitle || h.jobTitle || '历史面试'
    session.value = {
      ...session.value,
      direction: d.direction || h.direction || '',
    }
    stage.value = 'detail'
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    console.error('面试详情加载失败', e)
    ElNotification.error({ title: '加载失败', message: e?.result?.message || e?.message || '请稍后重试' })
  } finally {
    loading.value = false
  }
}

function backToSetup() {
  stage.value = 'setup'
  report.value = null
}

function resetAndStart() {
  stage.value = 'setup'
  report.value = null
  form.jobTitle = ''
  form.companyName = ''
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function exitInterview() {
  stage.value = 'setup'
  report.value = null
}

onMounted(loadHistory)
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
.form-select { cursor: pointer; }
.form-select option { color: var(--text); background: var(--bg-deep); }

.intro-panel {
  border-radius: 18px; padding: 22px;
  background: color-mix(in srgb, var(--brand) 6%, var(--bg-deep));
  border: 1px solid color-mix(in srgb, var(--brand) 14%, transparent);
}
.intro-title { font-size: 13px; font-weight: 700; margin-bottom: 18px; color: var(--brand); letter-spacing: .05em; }
.intro-step { display: flex; gap: 12px; margin-bottom: 18px; }
.intro-num {
  width: 26px; height: 26px; border-radius: 8px; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700; color: #fff; background: var(--brand);
}
.intro-step b { font-size: 14px; }
.intro-step p { font-size: 12px; margin-top: 2px; color: var(--text-mute); }
.intro-tip {
  display: flex; gap: 8px; margin-top: 20px; padding: 12px;
  border-radius: 12px; font-size: 12px; line-height: 1.6;
  background: var(--glass-bg); color: var(--text-soft);
}
.error-box {
  display: flex; align-items: center; gap: 8px; padding: 12px 14px;
  border-radius: 12px; font-size: 13px; color: #dc2626;
  background: color-mix(in srgb, #ef4444 10%, transparent);
  border: 1px solid color-mix(in srgb, #ef4444 25%, transparent);
}

.progress-wrap { width: 100%; max-width: 260px; }
.progress-track { height: 7px; border-radius: 999px; overflow: hidden; background: color-mix(in srgb, var(--text-mute) 22%, transparent); }
.progress-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--brand), var(--accent)); transition: width .35s ease; }

.q-nav-list { display: flex; flex-direction: column; gap: 6px; max-height: 460px; overflow-y: auto; }
.q-nav-item {
  display: flex; align-items: center; gap: 10px; width: 100%; text-align: left;
  padding: 10px 12px; border-radius: 12px; border: 1px solid transparent;
  background: var(--bg-deep); color: var(--text-soft); transition: all .15s;
}
.q-nav-item:hover { border-color: var(--brand); }
.q-nav-item.active { border-color: var(--brand); background: color-mix(in srgb, var(--brand) 12%, transparent); }
.q-nav-num {
  font-size: 11px; font-weight: 700; flex-shrink: 0; width: 24px; height: 24px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 7px; background: var(--glass-bg); color: var(--text-mute);
}
.q-nav-item.active .q-nav-num { background: var(--brand); color: #fff; }
.q-nav-item.done:not(.active) .q-nav-num { background: color-mix(in srgb, #22c55e 18%, transparent); color: #16a34a; }
.q-nav-text { flex: 1; min-width: 0; font-size: 13px; }
.q-nav-check { color: #16a34a; font-size: 13px; font-weight: 700; flex-shrink: 0; }

.q-index-badge {
  display: inline-flex; align-items: center; justify-content: center;
  padding: 4px 10px; border-radius: 8px; font-size: 12px; font-weight: 700;
  background: var(--brand); color: #fff;
}
.q-category { padding: 4px 10px; border-radius: 999px; font-size: 12px; font-weight: 600; }
.cat-tech { background: color-mix(in srgb, #5B4BE0 14%, transparent); color: #7C6BFF; }
.cat-project { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.cat-hr { background: color-mix(in srgb, #ec4899 14%, transparent); color: #ec4899; }
.hint-box {
  display: flex; gap: 9px; padding: 13px 15px; border-radius: 12px; font-size: 13px; line-height: 1.6;
  color: var(--text-soft); background: color-mix(in srgb, #f59e0b 9%, transparent);
  border: 1px solid color-mix(in srgb, #f59e0b 22%, transparent);
}
.hint-box b { color: #d97706; }
.answer-textarea {
  width: 100%; padding: 14px 16px; border-radius: 14px; resize: vertical;
  border: 1px solid var(--glass-border); outline: none; font-family: inherit; font-size: 14px; line-height: 1.8;
  background: color-mix(in srgb, var(--glass-bg) 70%, transparent); color: var(--text);
  transition: border-color .15s, box-shadow .15s;
}
.answer-textarea:focus { border-color: var(--brand); box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand) 14%, transparent); }

.ring-wrap { position: relative; width: 150px; height: 150px; flex-shrink: 0; margin: 0 auto; }
.score-ring { width: 150px; height: 150px; }
.ring-center { position: absolute; inset: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.ring-num { font-size: 42px; font-weight: 900; line-height: 1; }
.ring-label { font-size: 12px; margin-top: 6px; color: var(--text-mute); }
.score-tag { display: inline-block; padding: 5px 14px; border-radius: 999px; font-size: 13px; font-weight: 700; }
.section-title { display: flex; align-items: center; gap: 8px; font-size: 16px; font-weight: 700; margin-bottom: 18px; color: var(--pc); }
.point-list { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 12px; }
.point-list li { display: flex; align-items: flex-start; gap: 10px; font-size: 13px; line-height: 1.6; color: var(--text-soft); }
.point-dot { width: 7px; height: 7px; border-radius: 50%; flex-shrink: 0; margin-top: 7px; }
.point-num {
  width: 20px; height: 20px; border-radius: 6px; flex-shrink: 0; margin-top: 1px;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; font-weight: 700; color: #fff; background: #3b82f6;
}

.review-list { display: flex; flex-direction: column; gap: 14px; }
.review-item { padding: 18px; border-radius: 14px; background: var(--bg-deep); border: 1px solid var(--card-border); }
.answer-quote {
  margin-top: 10px; padding: 10px 14px; border-radius: 10px; font-size: 13px; line-height: 1.7;
  color: var(--text-soft); background: var(--glass-bg); border-left: 3px solid var(--brand);
}
.comment-box { margin-top: 10px; font-size: 13px; line-height: 1.7; color: var(--text-soft); }
.item-score { font-size: 24px; font-weight: 900; flex-shrink: 0; min-width: 44px; text-align: right; }

.history-card { cursor: pointer; transition: transform .25s, border-color .25s, box-shadow .25s; }
.history-card:hover { transform: translateY(-3px); border-color: color-mix(in srgb, var(--brand) 30%, var(--glass-border)); box-shadow: 0 12px 30px -12px color-mix(in srgb, var(--brand) 30%, transparent); }
.status-badge { padding: 3px 9px; border-radius: 999px; font-size: 11px; font-weight: 600; white-space: nowrap; flex-shrink: 0; }
.status-badge.done { color: #16a34a; background: color-mix(in srgb, #22c55e 14%, transparent); }
.status-badge.doing { color: #d97706; background: color-mix(in srgb, #f59e0b 14%, transparent); }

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
  .ring-wrap, .score-ring { width: 120px; height: 120px; }
  .ring-num { font-size: 34px; }
}
</style>
