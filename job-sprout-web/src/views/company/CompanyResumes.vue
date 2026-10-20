<template>
  <div class="company-resumes-page min-h-screen">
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
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">简历管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">查看收到的简历，高效筛选合适的候选人</p>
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

      <!-- ============ 筛选 ============ -->
      <section class="reveal mb-4">
        <div class="filter-bar glass-card p-4">
          <div class="flex flex-wrap items-center gap-3">
            <div class="search-input">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
              <input v-model="search" placeholder="搜索求职者 / 学校" class="flex-1 bg-transparent outline-none text-sm" @input="onFilterChange" />
            </div>
            <div class="filter-tabs">
              <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value; onFilterChange()">
                {{ t.label }}
                <span class="tab-count">{{ t.count }}</span>
              </button>
            </div>
            <select v-model="filterPosition" class="select-input" @change="onFilterChange">
              <option value="">全部职位</option>
              <option v-for="p in positions" :key="p" :value="p">{{ p }}</option>
            </select>
            <select v-model="filterEducation" class="select-input" @change="onFilterChange">
              <option value="">全部学历</option>
              <option v-for="e in educationOptions" :key="e" :value="e">{{ e }}</option>
            </select>
          </div>
        </div>
      </section>

      <!-- ============ 批量操作栏 ============ -->
      <transition name="modal">
        <section v-if="selectedIds.length > 0" class="reveal mb-4">
          <div class="batch-bar glass-card px-5 py-3 flex items-center gap-4">
            <div class="text-sm">
              已选 <span class="font-bold" style="color:var(--brand)">{{ selectedIds.length }}</span> 份简历
            </div>
            <div class="flex-1" />
            <button class="batch-btn pass" @click="batchAction('screening')">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12"/></svg>
              批量通过
            </button>
            <button class="batch-btn reject" @click="batchAction('rejected')">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12"/></svg>
              批量不合适
            </button>
            <button class="batch-btn interview" @click="batchOpenInterview()">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/></svg>
              批量安排面试
            </button>
            <button class="batch-btn ghost" @click="clearSelection">
              取消选择
            </button>
          </div>
        </section>
      </transition>

      <!-- ============ 简历表格 ============ -->
      <section class="reveal mb-4">
        <div class="table-wrap glass-card overflow-hidden">
          <table class="admin-table">
            <thead>
              <tr>
                <th class="col-check">
                  <label class="checkbox-wrap">
                    <input type="checkbox" :checked="isPageAllChecked" :indeterminate.prop="isPagePartialChecked" @change="togglePageAll" />
                    <span class="checkbox-box"></span>
                  </label>
                </th>
                <th>求职者</th>
                <th>投递职位</th>
                <th>学历</th>
                <th>学校</th>
                <th>投递时间</th>
                <th>完整度</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="r in pagedResumes" :key="r.id" :class="{ selected: selectedIds.includes(r.id) }">
                <td class="col-check">
                  <label class="checkbox-wrap">
                    <input type="checkbox" :checked="selectedIds.includes(r.id)" @change="toggleSelect(r.id)" />
                    <span class="checkbox-box"></span>
                  </label>
                </td>
                <td>
                  <div class="flex items-center gap-2">
                    <div class="applicant-avatar" :style="{ background: r.avatarBg }">{{ r.applicant.charAt(0) }}</div>
                    <div>
                      <div class="font-semibold text-sm">{{ r.applicant }}</div>
                      <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ r.phone }}</div>
                    </div>
                  </div>
                </td>
                <td class="text-sm font-medium">{{ r.position }}</td>
                <td class="text-sm">{{ r.education }}</td>
                <td class="text-sm">{{ r.school }}</td>
                <td class="text-sm">{{ r.submitTime }}</td>
                <td>
                  <div class="match-cell">
                    <div class="match-bar-wrap">
                      <div class="match-bar" :style="{ width: r.match + '%', background: matchColor(r.match) }"></div>
                    </div>
                    <span class="match-text" :style="{ color: matchColor(r.match) }">{{ r.match }}%</span>
                  </div>
                </td>
                <td>
                  <span class="status-tag" :class="r.status">{{ statusLabel(r.status) }}</span>
                </td>
                <td>
                  <div class="row-actions">
                    <button class="row-btn" title="查看简历" @click="openDetail(r)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>
                    <button v-if="r.status === 'pending'" class="row-btn ok" title="初筛通过" @click="handlePass(r)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12"/></svg>
                    </button>
                    <button v-if="r.status === 'pending'" class="row-btn warn" title="不合适" @click="handleReject(r)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12"/></svg>
                    </button>
                    <button v-if="r.status === 'screening'" class="row-btn interview" title="安排面试" @click="openInterviewModal(r)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/></svg>
                    </button>
                    <button v-if="r.status === 'interviewing'" class="row-btn offer" title="发 Offer" @click="handleOffer(r)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <div v-if="filteredResumes.length === 0" class="empty-state">
            <div class="empty-icon">
              <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
            </div>
            <h3 class="text-xl font-bold mt-4">暂无匹配的简历</h3>
            <p class="text-sm mt-2" style="color:var(--text-mute)">调整筛选条件或发布新职位吸引更多候选人</p>
            <button class="btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="clearFilters">清除筛选</button>
          </div>
        </div>
      </section>

      <!-- ============ 分页 ============ -->
      <div v-if="totalPages > 1" class="reveal flex justify-center items-center gap-2 mt-8">
        <button class="page-btn" :disabled="page === 1" @click="page--">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m15 18-6-6 6-6"/></svg>
        </button>
        <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: page === p }" @click="page = p">{{ p }}</button>
        <button class="page-btn" :disabled="page === totalPages" @click="page++">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
        </button>
      </div>

      <!-- ============ 简历详情弹窗 ============ -->
      <transition name="modal">
        <div v-if="showDetailModal" class="modal-overlay" @click.self="closeDetail">
          <div class="modal-card glass">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">简历详情</h3>
              <button class="modal-close" @click="closeDetail">&times;</button>
            </div>

            <div v-if="viewing" class="flex flex-col gap-5">
              <!-- 求职者概要 -->
              <div class="detail-header p-4 rounded-xl" style="background:var(--bg-deep)">
                <div class="flex items-center gap-3">
                  <div class="applicant-avatar lg" :style="{ background: viewing.avatarBg }">{{ viewing.applicant.charAt(0) }}</div>
                  <div class="flex-1 min-w-0">
                    <div class="font-bold text-base">{{ viewing.applicant }}</div>
                    <div class="text-xs mt-1" style="color:var(--text-mute)">
                      <template v-if="viewing.age !== null">{{ viewing.age }}岁 · </template>{{ viewing.education }} · {{ viewing.school }} · {{ viewing.position }}
                    </div>
                    <div class="flex flex-wrap gap-3 mt-2 text-xs" style="color:var(--text-mute)">
                      <span>📞 {{ viewing.phone }}</span>
                      <span>✉️ {{ viewing.email }}</span>
                    </div>
                  </div>
                  <div class="text-right">
                    <div class="match-circle" :style="{ '--m': matchColor(viewing.match) }">
                      <span>{{ viewing.match }}%</span>
                      <small>完整度</small>
                    </div>
                    <span class="status-tag mt-2" :class="viewing.status">{{ statusLabel(viewing.status) }}</span>
                  </div>
                </div>
              </div>

              <!-- 教育经历 -->
              <div>
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 1.5 9 1.5 12 0v-5"/></svg>
                  教育经历
                </div>
                <div class="flex flex-col gap-3" v-if="viewing.educationHistory.length">
                  <div v-for="(e, i) in viewing.educationHistory" :key="i" class="edu-item">
                    <div class="edu-period">{{ e.period }}</div>
                    <div class="flex-1">
                      <div class="text-sm font-semibold">{{ e.school }} · {{ e.major }}</div>
                      <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ e.degree }} · {{ e.period }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 工作经历 -->
              <div>
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 7h-3V5a2 2 0 0 0-2-2H9a2 2 0 0 0-2 2v2H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2z"/></svg>
                  工作经历
                </div>
                <div class="flex flex-col gap-3" v-if="viewing.workHistory.length">
                  <div v-for="(w, i) in viewing.workHistory" :key="i" class="work-item">
                    <div class="work-period">{{ w.period }}</div>
                    <div class="flex-1">
                      <div class="text-sm font-semibold">{{ w.company }}<template v-if="w.role"> · {{ w.role }}</template></div>
                      <div class="text-xs mt-1" style="color:var(--text-soft)">{{ w.desc }}</div>
                    </div>
                  </div>
                </div>
                <div v-else class="text-sm" style="color:var(--text-mute)">暂未填写实习 / 项目经历</div>
              </div>

              <!-- 技能标签 -->
              <div>
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><circle cx="7" cy="7" r="1"/></svg>
                  技能标签
                </div>
                <div class="flex flex-wrap gap-2" v-if="viewing.skills.length">
                  <span v-for="s in viewing.skills" :key="s" class="skill-tag">{{ s }}</span>
                </div>
                <div v-else class="text-sm" style="color:var(--text-mute)">暂未填写技能标签</div>
              </div>

              <!-- 自我评价 -->
              <div>
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M4 4h16v12H4z"/><path d="M8 20h8M12 16v4"/></svg>
                  自我评价
                </div>
                <div class="p-4 rounded-xl text-sm leading-relaxed" style="background:var(--bg-deep); color:var(--text-soft)">
                  {{ viewing.selfEval }}
                </div>
              </div>

              <!-- 附件下载 -->
              <div v-if="viewing.attachments.length">
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
                  附件下载
                </div>
                <div class="flex flex-col gap-2">
                  <div v-for="(f, i) in viewing.attachments" :key="i" class="attach-item" @click="downloadAttach(f)">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
                    <span class="flex-1 text-sm">{{ f.name }}</span>
                    <span class="text-xs" style="color:var(--text-mute)">{{ f.size }}</span>
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
                  </div>
                </div>
              </div>

              <!-- 底部操作 -->
              <div class="flex flex-wrap justify-end gap-3 pt-4" style="border-top:1px solid var(--line)">
                <button v-if="viewing.status === 'pending'" class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold" @click="handlePassFromDetail">初筛通过</button>
                <button v-if="viewing.status === 'pending'" class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="handleRejectFromDetail">不合适</button>
                <button v-if="viewing.status === 'screening'" class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold" @click="openInterviewFromDetail">安排面试</button>
                <button v-if="viewing.status === 'interviewing'" class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold" @click="handleOfferFromDetail">发 Offer</button>
                <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closeDetail">关闭</button>
              </div>
            </div>
          </div>
        </div>
      </transition>

      <!-- ============ 安排面试弹窗 ============ -->
      <transition name="modal">
        <div v-if="showInterviewModal" class="modal-overlay" @click.self="closeInterviewModal">
          <div class="modal-card glass">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">安排面试</h3>
              <button class="modal-close" @click="closeInterviewModal">&times;</button>
            </div>

            <div v-if="interviewTarget" class="mb-4 p-3 rounded-xl" style="background:var(--bg-deep)">
              <div class="flex items-center gap-2">
                <div class="applicant-avatar" :style="{ background: interviewTarget.avatarBg }">{{ interviewTarget.applicant.charAt(0) }}</div>
                <div>
                  <div class="text-sm font-semibold">{{ interviewTarget.applicant }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">{{ interviewTarget.position }} · {{ interviewTarget.school }}</div>
                </div>
              </div>
            </div>

            <div class="form-grid">
              <div class="form-field span-2">
                <label class="form-label">面试时间 <span class="req">*</span></label>
                <input v-model="interviewForm.time" type="datetime-local" class="form-input" />
              </div>
              <div class="form-field span-2">
                <label class="form-label">面试地点 <span class="req">*</span></label>
                <input v-model="interviewForm.location" class="form-input" placeholder="如：北京总部 3 楼会议室 A" />
              </div>
              <div class="form-field span-2">
                <label class="form-label">面试官 <span class="req">*</span></label>
                <input v-model="interviewForm.interviewer" class="form-input" placeholder="如：李伟（技术总监）" />
              </div>
              <div class="form-field span-2">
                <label class="form-label">备注</label>
                <textarea v-model="interviewForm.note" class="form-input form-textarea" rows="3" placeholder="补充说明，如面试形式、需准备的资料等"></textarea>
              </div>
            </div>

            <div class="flex justify-end gap-3 mt-6 pt-4" style="border-top:1px solid var(--line)">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closeInterviewModal">取消</button>
              <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="confirmInterview">确认安排</button>
            </div>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getResumes, updateResumeStatus } from '@/api/company'
import { createInterview } from '@/api/interview'
import { formatDate } from '@/utils/format'
useScrollAnimations()

// ============ 筛选状态 ============
const search = ref('')
const filterStatus = ref('')
const filterPosition = ref('')
const filterEducation = ref('')
const page = ref(1)
const pageSize = 8
const loading = ref(false)

const educationOptions = ['大专', '本科', '硕士', '博士']

// ============ 简历数据（企业收到的投递） ============
// 后端状态 0待处理 1已查看 2面试邀约 3已拒绝 4已录用
const STATUS_MAP = { 0: 'pending', 1: 'screening', 2: 'interviewing', 3: 'rejected', 4: 'offered' }
const STATUS_VALUE = { pending: 0, screening: 1, interviewing: 2, rejected: 3, offered: 4 }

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
  const palette = ['#5B4BE0', '#06b6d4', '#f59e0b', '#22c55e', '#ec4899', '#8b5cf6', '#f97316', '#ef4444']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return 'linear-gradient(135deg,' + palette[h] + ',' + palette[(h + 1) % palette.length] + ')'
}

// 简历完整度：基于真实字段的填充情况计算（0-100）
function calcCompleteness(r) {
  const fields = [r.realName, r.phone, r.email, r.education, r.school, r.major, r.skills,
    r.selfIntro, r.projectExperience, r.internshipExperience, r.graduationYear, r.avatar]
  const weights = [5, 8, 8, 10, 10, 8, 12, 12, 10, 8, 4, 5]
  let score = 0
  fields.forEach((f, i) => { if (f !== null && f !== undefined && String(f).trim() !== '') score += weights[i] })
  return Math.min(100, score)
}

function calcAge(b) {
  if (!b) return null
  const d = Array.isArray(b) ? new Date(b[0], (b[1] || 1) - 1, b[2] || 1) : new Date(String(b).replace(/-/g, '/'))
  if (Number.isNaN(d.getTime())) return null
  let age = new Date().getFullYear() - d.getFullYear()
  const m = new Date().getMonth() - d.getMonth()
  if (m < 0 || (m === 0 && new Date().getDate() < d.getDate())) age--
  return age >= 0 ? age : null
}

function normalize(r) {
  const status = STATUS_MAP[Number(r.status)] || 'pending'
  const name = r.realName || '求职者'
  const educationHistory = (r.school || r.education)
    ? [{ period: r.graduationYear ? (r.graduationYear + '届') : '—', school: r.school || '—', major: r.major || '—', degree: r.education || '—' }]
    : []
  const workHistory = []
  if (r.internshipExperience) workHistory.push({ period: '实习', company: '实习经历', role: '', desc: r.internshipExperience })
  if (r.projectExperience) workHistory.push({ period: '项目', company: '项目经历', role: '', desc: r.projectExperience })
  return {
    id: r.id,
    jobId: r.jobId,
    userId: r.userId,
    applicant: name,
    phone: r.phone || '—',
    email: r.email || '—',
    age: calcAge(r.birthday),
    avatarBg: hashColor(name),
    position: r.jobTitle || '职位',
    education: r.education || '—',
    school: r.school || '—',
    submitTime: formatDate(r.applyTime),
    submitRaw: r.applyTime,
    match: calcCompleteness(r),
    status,
    educationHistory,
    workHistory,
    skills: parseTags(r.skills),
    selfEval: r.selfIntro || '暂无自我评价',
    attachments: [],
  }
}

const resumes = ref([])
const positions = computed(() => [...new Set(resumes.value.map(r => r.position).filter(Boolean))])

async function loadResumes() {
  loading.value = true
  try {
    const res = await getResumes({ page: 1, pageSize: 1000 })
    const d = res.data
    const records = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    resumes.value = records.map(normalize)
  } catch (e) {
    console.error('简历列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '简历列表加载失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

onMounted(loadResumes)

// ============ 统计卡 ============
const stats = computed(() => [
  { label: '总简历', value: resumes.value.length, color: '#5B4BE0', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '待处理', value: resumes.value.filter(r => r.status === 'pending').length, color: '#f59e0b', icon: '<circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>' },
  { label: '初筛通过', value: resumes.value.filter(r => r.status === 'screening').length, color: '#06b6d4', icon: '<polyline points="20 6 9 17 4 12"/>' },
  { label: '已安排面试', value: resumes.value.filter(r => r.status === 'interviewing').length, color: '#22c55e', icon: '<path d="M9 11H7v2h2zm4 0h-2v2h2zm4 0h-2v2h2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14z"/>' },
])

// ============ 状态 Tabs ============
const statusTabs = computed(() => [
  { label: '全部', value: '', count: resumes.value.length },
  { label: '待处理', value: 'pending', count: resumes.value.filter(r => r.status === 'pending').length },
  { label: '初筛通过', value: 'screening', count: resumes.value.filter(r => r.status === 'screening').length },
  { label: '初筛不合适', value: 'rejected', count: resumes.value.filter(r => r.status === 'rejected').length },
  { label: '已安排面试', value: 'interviewing', count: resumes.value.filter(r => r.status === 'interviewing').length },
  { label: '已发Offer', value: 'offered', count: resumes.value.filter(r => r.status === 'offered').length },
])

// ============ 过滤 + 分页 ============
const filteredResumes = computed(() => {
  let r = resumes.value.filter(r => {
    if (search.value) {
      const q = search.value.toLowerCase()
      const matchName = r.applicant.toLowerCase().includes(q)
      const matchSchool = r.school.toLowerCase().includes(q)
      if (!matchName && !matchSchool) return false
    }
    if (filterStatus.value && r.status !== filterStatus.value) return false
    if (filterPosition.value && r.position !== filterPosition.value) return false
    if (filterEducation.value && r.education !== filterEducation.value) return false
    return true
  })
  return [...r].sort((a, b) => new Date(b.submitRaw || 0) - new Date(a.submitRaw || 0))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredResumes.value.length / pageSize)))
const pagedResumes = computed(() => {
  const start = (page.value - 1) * pageSize
  return filteredResumes.value.slice(start, start + pageSize)
})

function onFilterChange() { page.value = 1 }

function clearFilters() {
  search.value = ''
  filterStatus.value = ''
  filterPosition.value = ''
  filterEducation.value = ''
  page.value = 1
}

function statusLabel(s) {
  return {
    pending: '待处理',
    screening: '初筛通过',
    rejected: '初筛不合适',
    interviewing: '已安排面试',
    offered: '已发Offer',
  }[s] || s
}

function matchColor(m) {
  if (m >= 85) return '#22c55e'
  if (m >= 70) return '#f59e0b'
  return '#ef4444'
}

// ============ 多选 ============
const selectedIds = ref([])

const isPageAllChecked = computed(() => {
  if (pagedResumes.value.length === 0) return false
  return pagedResumes.value.every(r => selectedIds.value.includes(r.id))
})

const isPagePartialChecked = computed(() => {
  const checked = pagedResumes.value.filter(r => selectedIds.value.includes(r.id)).length
  return checked > 0 && checked < pagedResumes.value.length
})

function toggleSelect(id) {
  const idx = selectedIds.value.indexOf(id)
  if (idx >= 0) selectedIds.value.splice(idx, 1)
  else selectedIds.value.push(id)
}

function togglePageAll(e) {
  const checked = e.target.checked
  const pageIds = pagedResumes.value.map(r => r.id)
  if (checked) {
    const set = new Set([...selectedIds.value, ...pageIds])
    selectedIds.value = [...set]
  } else {
    selectedIds.value = selectedIds.value.filter(id => !pageIds.includes(id))
  }
}

function clearSelection() {
  selectedIds.value = []
}

// ============ 单条操作 ============
async function changeStatus(r, status, okTitle, okMsg) {
  try {
    await updateResumeStatus(r.id, status)
    ElNotification.success({ title: okTitle, message: okMsg })
    loadResumes()
  } catch (e) {
    console.error('状态更新失败', e)
    ElNotification.error({ title: '操作失败', message: e?.result?.message || '请稍后重试' })
  }
}

function handlePass(r) {
  changeStatus(r, 1, '初筛通过', `「${r.applicant}」已通过初筛`)
}

function handleReject(r) {
  changeStatus(r, 3, '已标记不合适', `「${r.applicant}」标记为不合适`)
}

function handleOffer(r) {
  changeStatus(r, 4, 'Offer 已发送', `已向「${r.applicant}」发放 Offer`)
}

// ============ 简历详情弹窗 ============
const showDetailModal = ref(false)
const viewing = ref(null)

function openDetail(r) {
  viewing.value = r
  showDetailModal.value = true
}

function closeDetail() {
  showDetailModal.value = false
  viewing.value = null
}

function handlePassFromDetail() {
  if (viewing.value) {
    handlePass(viewing.value)
    closeDetail()
  }
}

function handleRejectFromDetail() {
  if (viewing.value) {
    handleReject(viewing.value)
    closeDetail()
  }
}

function handleOfferFromDetail() {
  if (viewing.value) {
    handleOffer(viewing.value)
    closeDetail()
  }
}

function openInterviewFromDetail() {
  if (viewing.value) {
    openInterviewModal(viewing.value)
    closeDetail()
  }
}

function downloadAttach(f) {
  ElNotification.success({ title: '开始下载', message: `${f.name}（${f.size}）下载中` })
}

// ============ 安排面试弹窗 ============
const showInterviewModal = ref(false)
const interviewTarget = ref(null)
const interviewForm = ref({ time: '', location: '', interviewer: '', note: '' })

function openInterviewModal(r) {
  interviewTarget.value = r
  const now = new Date()
  now.setHours(now.getHours() + 24)
  now.setMinutes(0)
  interviewForm.value = {
    time: new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 16),
    location: '',
    interviewer: '',
    note: '',
  }
  showInterviewModal.value = true
}

function closeInterviewModal() {
  showInterviewModal.value = false
  interviewTarget.value = null
}

async function confirmInterview() {
  if (!interviewForm.value.time) { ElNotification.warning({ title: '请选择面试时间' }); return }
  if (!interviewForm.value.location.trim()) { ElNotification.warning({ title: '请填写面试地点' }); return }
  if (!interviewForm.value.interviewer.trim()) { ElNotification.warning({ title: '请填写面试官' }); return }

  const t = interviewTarget.value
  if (!t) return
  try {
    await updateResumeStatus(t.id, 2)
    await createInterview({
      applyId: t.id,
      jobId: t.jobId,
      studentUserId: t.userId,
      interviewTime: interviewForm.value.time.replace('T', ' '),
      location: interviewForm.value.location.trim(),
      type: 'onsite',
      remark: `面试官：${interviewForm.value.interviewer.trim()}${interviewForm.value.note ? '；' + interviewForm.value.note.trim() : ''}`,
    })
    ElNotification.success({
      title: '面试已安排',
      message: `「${t.applicant}」面试：${interviewForm.value.time.replace('T', ' ')} · ${interviewForm.value.location}`,
    })
    closeInterviewModal()
    loadResumes()
  } catch (e) {
    console.error('安排面试失败', e)
    ElNotification.error({ title: '安排失败', message: e?.result?.message || '请稍后重试' })
  }
}

// ============ 批量操作 ============
async function batchAction(targetStatus) {
  const list = resumes.value.filter(r => selectedIds.value.includes(r.id))
  if (list.length === 0) return
  const labelMap = { screening: '初筛通过', rejected: '不合适' }
  try {
    await Promise.all(list.map(r => updateResumeStatus(r.id, STATUS_VALUE[targetStatus])))
    ElNotification.success({
      title: '批量操作成功',
      message: `已批量标记 ${list.length} 份简历为「${labelMap[targetStatus]}」`,
    })
    clearSelection()
    loadResumes()
  } catch (e) {
    console.error('批量操作失败', e)
    ElNotification.error({ title: '操作失败', message: '批量处理失败，请稍后重试' })
  }
}

async function batchOpenInterview() {
  const list = resumes.value.filter(r => selectedIds.value.includes(r.id))
  if (list.length === 0) return
  try {
    await Promise.all(list.map(r => updateResumeStatus(r.id, 2)))
    ElNotification.success({
      title: '批量标记完成',
      message: `已将 ${list.length} 位候选人标记为面试邀约，请到面试管理完善安排`,
    })
    clearSelection()
    loadResumes()
  } catch (e) {
    console.error('批量操作失败', e)
    ElNotification.error({ title: '操作失败', message: '批量处理失败，请稍后重试' })
  }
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
  flex-wrap: wrap;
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

/* ============ 批量操作栏 ============ */
.batch-bar {
  border-radius: 14px;
  border: 1px solid color-mix(in srgb, var(--brand) 30%, var(--glass-border));
  background: color-mix(in srgb, var(--brand) 6%, var(--glass-bg-strong));
}
.batch-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all .15s;
  border: none;
}
.batch-btn.pass { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.batch-btn.pass:hover { background: color-mix(in srgb, #22c55e 22%, transparent); }
.batch-btn.reject { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.batch-btn.reject:hover { background: color-mix(in srgb, #ef4444 22%, transparent); }
.batch-btn.interview { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.batch-btn.interview:hover { background: color-mix(in srgb, #f59e0b 22%, transparent); }
.batch-btn.ghost { background: var(--bg-deep); color: var(--text-soft); }
.batch-btn.ghost:hover { background: color-mix(in srgb, var(--brand) 10%, transparent); color: var(--brand); }

/* ============ 表格 ============ */
.table-wrap { border-radius: 18px; }
.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.admin-table thead { background: var(--bg-deep); }
.admin-table th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  font-size: 12px;
  color: var(--text-mute);
  text-transform: uppercase;
  letter-spacing: .03em;
  white-space: nowrap;
}
.admin-table td {
  padding: 14px 16px;
  border-top: 1px solid var(--line);
  vertical-align: middle;
}
.admin-table tbody tr { transition: background .15s; }
.admin-table tbody tr:hover { background: color-mix(in srgb, var(--brand) 4%, transparent); }
.admin-table tbody tr.selected { background: color-mix(in srgb, var(--brand) 8%, transparent); }
.admin-table .col-check { width: 48px; }

/* 复选框 */
.checkbox-wrap {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  margin: 0;
}
.checkbox-wrap input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
}
.checkbox-box {
  width: 18px;
  height: 18px;
  border-radius: 6px;
  border: 1.5px solid var(--line);
  background: var(--bg-deep);
  position: relative;
  transition: all .15s;
}
.checkbox-wrap input:checked + .checkbox-box {
  background: var(--brand);
  border-color: var(--brand);
}
.checkbox-wrap input:checked + .checkbox-box::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 1px;
  width: 5px;
  height: 10px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

/* 求职者头像 */
.applicant-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.applicant-avatar.lg {
  width: 48px;
  height: 48px;
  font-size: 18px;
}

/* 匹配度 */
.match-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 120px;
}
.match-bar-wrap {
  flex: 1;
  height: 8px;
  border-radius: 999px;
  background: var(--bg-deep);
  overflow: hidden;
}
.match-bar {
  height: 100%;
  border-radius: 999px;
  transition: width .6s cubic-bezier(.16,1,.3,1);
}
.match-text {
  font-size: 12px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  min-width: 36px;
  text-align: right;
}

/* 状态标签 */
.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}
.status-tag::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
}
.status-tag.pending { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.status-tag.pending::before { background: #f59e0b; }
.status-tag.screening { background: color-mix(in srgb, #06b6d4 14%, transparent); color: #06b6d4; }
.status-tag.screening::before { background: #06b6d4; }
.status-tag.rejected { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.status-tag.rejected::before { background: #ef4444; }
.status-tag.interviewing { background: color-mix(in srgb, #8b5cf6 14%, transparent); color: #8b5cf6; }
.status-tag.interviewing::before { background: #8b5cf6; }
.status-tag.offered { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.status-tag.offered::before { background: #22c55e; }

/* 行操作 */
.row-actions { display: flex; gap: 4px; }
.row-btn {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  background: transparent;
  border: none;
}
.row-btn:hover { background: var(--bg-deep); color: var(--brand); }
.row-btn.ok:hover { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.row-btn.warn:hover { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.row-btn.interview:hover { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.row-btn.offer:hover { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }

/* 空状态 */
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
  max-width: 680px;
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

/* ============ 详情卡片 ============ */
.detail-header { border-radius: 14px; }

.match-circle {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: color-mix(in srgb, var(--m) 14%, transparent);
  color: var(--m);
  border: 2px solid color-mix(in srgb, var(--m) 40%, transparent);
}
.match-circle span {
  font-size: 16px;
  font-weight: 900;
  line-height: 1;
}
.match-circle small {
  font-size: 10px;
  margin-top: 2px;
  opacity: .8;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--text);
}
.section-title svg { color: var(--brand); }

.edu-item,
.work-item {
  display: flex;
  gap: 14px;
  padding: 10px 12px;
  border-radius: 10px;
  background: var(--bg-deep);
}
.edu-period,
.work-period {
  font-size: 12px;
  font-weight: 700;
  color: var(--brand);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
  min-width: 88px;
}

.skill-tag {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
}

.attach-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 10px;
  background: var(--bg-deep);
  cursor: pointer;
  transition: all .15s;
  color: var(--text-soft);
}
.attach-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, var(--bg-deep));
  color: var(--brand);
  transform: translateX(2px);
}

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

/* ============ 弹窗动画 ============ */
.modal-enter-active,
.modal-leave-active { transition: opacity .25s; }
.modal-enter-from,
.modal-leave-to { opacity: 0; }
.modal-enter-active .modal-card,
.modal-leave-active .modal-card { transition: transform .25s cubic-bezier(.16,1,.3,1); }
.modal-enter-from .modal-card,
.modal-leave-to .modal-card { transform: scale(.95) translateY(10px); }

@media (max-width: 768px) {
  .admin-table { font-size: 12px; }
  .admin-table th,
  .admin-table td { padding: 10px 8px; }
  .match-cell { min-width: 80px; }
  .form-grid { grid-template-columns: 1fr; }
  .form-field.span-2 { grid-column: 1; }
  .batch-bar { flex-wrap: wrap; }
  .edu-period,
  .work-period { min-width: 72px; }
}
</style>
