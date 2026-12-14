<template>
  <div class="credit-page min-h-screen">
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
        { label: '数据驾驶舱', to: '/data-dashboard' },
        { label: '信誉度', to: '/credit' },
        { label: '投递记录', to: '/applications' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-8">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 信誉度中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">我的信誉度</h1>
        <p class="text-lg" style="color:var(--text-soft)">良好的信誉，让你在求职路上更受信任</p>
      </section>

      <!-- 信誉度总览 -->
      <section class="reveal glass-card score-card p-6 md:p-8 mb-6">
        <div class="grid md:grid-cols-[300px_1fr] gap-8 items-center">
          <div class="flex items-center gap-5">
            <div class="score-ring" :style="{ '--ring-color': level.color, '--ring-progress': score + '%' }">
              <div class="score-ring-inner">
                <div class="text-4xl font-black leading-none">{{ score }}</div>
                <div class="text-xs mt-1" style="color:var(--text-mute)">信誉分</div>
              </div>
            </div>
            <div>
              <div class="level-badge" :style="{ background: 'color-mix(in srgb,' + level.color + ' 16%,transparent)', color: level.color, borderColor: 'color-mix(in srgb,' + level.color + ' 36%,transparent)' }">
                <span class="badge-medal" :style="{ background: level.color }">{{ level.medal }}</span>
                {{ level.label }}
              </div>
              <div class="text-sm mt-3 font-semibold">{{ displayName }}</div>
              <div class="text-xs mt-1" style="color:var(--text-mute)">持续保持良好行为即可提升信誉</div>
            </div>
          </div>

          <div>
            <div class="flex items-center justify-between text-sm mb-3">
              <span style="color:var(--text-soft)">当前等级 · {{ level.label }}</span>
              <span style="color:var(--text-soft)">{{ nextLevel ? '下一等级 · ' + nextLevel.label : '已达最高等级' }}</span>
            </div>
            <div class="credit-track">
              <div class="credit-fill" :style="{ width: progressPercent + '%', background: level.color }"></div>
            </div>
            <div class="flex items-center justify-between text-xs mt-2" style="color:var(--text-mute)">
              <span>{{ level.min }}</span>
              <span>{{ nextLevel ? '还需 ' + (nextLevel.min - score) + ' 分' : '满分 100' }}</span>
              <span>{{ nextLevel ? nextLevel.min : 100 }}</span>
            </div>

            <div class="grid grid-cols-3 gap-3 mt-7">
              <div class="mini-stat">
                <div class="text-2xl font-black" style="color:#22c55e">{{ positiveCount }}</div>
                <div class="text-xs mt-1" style="color:var(--text-mute)">加分记录</div>
              </div>
              <div class="mini-stat">
                <div class="text-2xl font-black" style="color:#ef4444">{{ negativeCount }}</div>
                <div class="text-xs mt-1" style="color:var(--text-mute)">扣分记录</div>
              </div>
              <div class="mini-stat">
                <div class="text-2xl font-black" style="color:#f59e0b">{{ pendingCount }}</div>
                <div class="text-xs mt-1" style="color:var(--text-mute)">审核中</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <div class="grid lg:grid-cols-[380px_1fr] gap-4">
        <!-- 排行榜 -->
        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-5">
            <h3 class="font-bold">信誉度排行榜</h3>
            <div class="tab-group">
              <button class="tab-btn" :class="{ active: rankTab === 'user' }" @click="rankTab = 'user'">个人榜</button>
              <button class="tab-btn" :class="{ active: rankTab === 'company' }" @click="rankTab = 'company'">企业榜</button>
            </div>
          </div>

          <div v-if="currentRanking.length" class="flex flex-col gap-2">
            <div v-for="item in currentRanking" :key="item.userId || item.companyId || item.rank" class="rank-row">
              <div class="rank-num" :class="'rank-' + item.rank">{{ item.rank }}</div>
              <div class="rank-avatar">
                <img v-if="item.avatar" :src="imageUrl(item.avatar)" :alt="item.name || '头像'" />
                <span v-else>{{ (item.name || '?').charAt(0) }}</span>
              </div>
              <div class="flex-1 min-w-0">
                <div class="text-sm font-semibold truncate">{{ item.name || '匿名用户' }}</div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ rankTab === 'user' ? '个人用户' : '企业用户' }}</div>
              </div>
              <div class="text-right">
                <div class="text-lg font-black" :style="{ color: scoreColor(item.score) }">{{ item.score ?? '—' }}</div>
                <div class="text-[11px]" style="color:var(--text-mute)">分</div>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">暂无排行数据</div>
        </section>

        <!-- 变更记录 -->
        <section class="reveal glass-card p-5">
          <div class="flex items-center justify-between mb-5">
            <h3 class="font-bold">信誉度变更记录</h3>
            <span class="text-xs" style="color:var(--text-mute)">共 {{ records.length }} 条</span>
          </div>

          <div v-if="records.length" class="flex flex-col gap-1">
            <div v-for="record in records" :key="record.id" class="record-row">
              <div class="record-icon" :class="num(record.changeValue) >= 0 ? 'plus' : 'minus'">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.4" viewBox="0 0 24 24">
                  <path v-if="num(record.changeValue) >= 0" d="M12 19V5M5 12l7-7 7 7" />
                  <path v-else d="M12 5v14M19 12l-7 7-7-7" />
                </svg>
              </div>
              <div class="flex-1 min-w-0">
                <div class="text-sm font-semibold truncate">{{ record.reason || '信誉度变更' }}</div>
                <div class="text-xs mt-1" style="color:var(--text-mute)">
                  {{ record.source || '系统' }} · {{ formatTime(record.createTime) }}
                </div>
                <div v-if="statusOf(record) !== 0" class="appeal-tag" :class="'appeal-' + statusOf(record)">
                  {{ statusText(statusOf(record)) }}
                </div>
              </div>
              <div class="text-right flex-shrink-0">
                <div class="text-lg font-black" :style="{ color: num(record.changeValue) >= 0 ? '#22c55e' : '#ef4444' }">
                  {{ changeText(record) }}
                </div>
                <div class="text-xs mt-0.5" style="color:var(--text-mute)">余额 {{ record.balanceAfter ?? '—' }}</div>
                <button v-if="canAppeal(record)" class="appeal-btn" @click="openAppeal(record)">申诉</button>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">暂无变更记录</div>
        </section>
      </div>

      <!-- 管理员：待处理申诉 -->
      <section v-if="isAdmin" class="reveal glass-card p-5 mt-6">
        <div class="flex items-center justify-between mb-5">
          <h3 class="font-bold">待处理申诉</h3>
          <span class="admin-count">{{ adminAppeals.length }} 条待处理</span>
        </div>
        <div v-if="adminAppeals.length" class="flex flex-col gap-3">
          <div v-for="record in adminAppeals" :key="record.id" class="appeal-row">
            <div class="flex-1 min-w-0">
              <div class="text-sm font-semibold">{{ record.reason || '扣分记录' }}</div>
              <div class="text-xs mt-1" style="color:var(--text-mute)">
                用户 {{ record.userId || '—' }} · 扣分 {{ record.changeValue }} · {{ formatTime(record.createTime) }}
              </div>
              <div class="text-sm mt-2" style="color:var(--text-soft)">申诉理由：{{ record.appealReason || '未填写' }}</div>
            </div>
            <div class="admin-actions">
              <input v-model="adminRemarks[record.id]" class="form-input remark-input" placeholder="处理备注（选填）" />
              <div class="flex gap-2 mt-2 justify-end">
                <button class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold" :disabled="handlingId === record.id" @click="handleAppealAction(record, false)">驳回</button>
                <button class="btn-brand px-3 py-1.5 rounded-lg text-xs font-semibold" :disabled="handlingId === record.id" @click="handleAppealAction(record, true)">
                  {{ handlingId === record.id ? '处理中…' : '通过' }}
                </button>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">暂无待处理申诉</div>
      </section>
    </div>

    <!-- 申诉弹窗 -->
    <transition name="modal">
      <div v-if="showAppealModal" class="modal-overlay" @click.self="closeAppeal">
        <div class="modal-card glass">
          <div class="flex items-center justify-between mb-6">
            <h3 class="text-xl font-bold">申诉扣分记录</h3>
            <button class="modal-close" @click="closeAppeal">&times;</button>
          </div>
          <div class="appeal-summary mb-5">
            <div class="text-sm font-semibold">{{ appealRecord?.reason || '信誉度扣分' }}</div>
            <div class="text-xs mt-1" style="color:var(--text-mute)">
              扣分 {{ appealRecord?.changeValue }} · {{ formatTime(appealRecord?.createTime) }}
            </div>
          </div>
          <div class="form-field mb-6">
            <label class="form-label">申诉理由</label>
            <textarea class="form-input form-textarea" v-model="appealReason" rows="4" placeholder="请详细说明申诉原因，便于管理员审核"></textarea>
          </div>
          <div class="flex justify-end gap-3">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closeAppeal">取消</button>
            <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" :disabled="submitting" @click="submitAppeal">
              {{ submitting ? '提交中…' : '提交申诉' }}
            </button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { imageUrl } from '@/api/file'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { useUserStore } from '@/stores/user'
import {
  creditOverview,
  creditRecords,
  creditAppeal,
  creditRanking,
  handleAppeal,
} from '@/api/boost'

useScrollAnimations()

const user = useUserStore()

// ============ 等级 ============
const LEVELS = [
  { min: 90, label: '卓越金牌', icon: 'gold', medal: '金', color: '#f59e0b' },
  { min: 75, label: '优秀银牌', icon: 'silver', medal: '银', color: '#94a3b8' },
  { min: 60, label: '良好铜牌', icon: 'bronze', medal: '铜', color: '#cd7f32' },
  { min: 0, label: '需改进', icon: 'warning', medal: '!', color: '#ef4444' },
]

const overview = ref({})
const score = computed(() => {
  const v = overview.value?.score
  return Number.isFinite(Number(v)) ? Math.max(0, Math.min(100, Number(v))) : 100
})
const level = computed(() => LEVELS.find((l) => score.value >= l.min) || LEVELS[LEVELS.length - 1])
const nextLevel = computed(() => {
  const idx = LEVELS.findIndex((l) => l.min === level.value.min)
  return idx > 0 ? LEVELS[idx - 1] : null
})
const progressPercent = computed(() => {
  if (!nextLevel.value) return 100
  const span = nextLevel.value.min - level.value.min
  return span > 0 ? Math.round(((score.value - level.value.min) / span) * 100) : 100
})

const displayName = computed(() =>
  user.userInfo?.nickname || user.userInfo?.username || '职芽用户',
)

function scoreColor(v) {
  const n = Number(v) || 0
  if (n >= 90) return '#f59e0b'
  if (n >= 75) return '#94a3b8'
  if (n >= 60) return '#cd7f32'
  return '#ef4444'
}

// ============ 排行榜 ============
const rankTab = ref('user')
const ranking = ref({ userRanking: [], companyRanking: [] })
const currentRanking = computed(() => {
  const list = rankTab.value === 'user' ? ranking.value?.userRanking : ranking.value?.companyRanking
  return Array.isArray(list) ? list : []
})

// ============ 变更记录 ============
const records = ref([])
const num = (v) => {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}
const statusOf = (r) => num(r?.appealStatus ?? r?.appeal_status ?? 0)
const statusText = (s) => ({ 1: '申诉审核中', 2: '申诉已通过', 3: '申诉已驳回' }[s] || '')
const positiveCount = computed(() => records.value.filter((r) => num(r.changeValue) > 0).length)
const negativeCount = computed(() => records.value.filter((r) => num(r.changeValue) < 0).length)
const pendingCount = computed(() => records.value.filter((r) => statusOf(r) === 1).length)
const canAppeal = (r) => num(r.changeValue) < 0 && statusOf(r) === 0

function changeText(r) {
  const v = num(r.changeValue)
  return `${v > 0 ? '+' : ''}${v}`
}

function formatTime(v) {
  if (!v) return '—'
  const s = String(v)
  return s.includes('T') ? s.replace('T', ' ').slice(0, 16) : s.slice(0, 16)
}

// ============ 申诉 ============
const showAppealModal = ref(false)
const appealRecord = ref(null)
const appealReason = ref('')
const submitting = ref(false)

function openAppeal(record) {
  appealRecord.value = record
  appealReason.value = ''
  showAppealModal.value = true
}

function closeAppeal() {
  if (submitting.value) return
  showAppealModal.value = false
  appealRecord.value = null
}

async function submitAppeal() {
  const reason = appealReason.value.trim()
  if (!reason) {
    ElNotification({ title: '请填写申诉理由', type: 'warning' })
    return
  }
  if (!appealRecord.value?.id) return
  submitting.value = true
  try {
    await creditAppeal({ recordId: appealRecord.value.id, reason })
    ElNotification({ title: '提交成功', message: '申诉已提交，请等待管理员审核', type: 'success' })
    showAppealModal.value = false
    appealRecord.value = null
    await Promise.all([loadOverview(), loadRecords()])
  } catch (e) {
    console.error('申诉提交失败', e)
    ElNotification.error({ title: '提交失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    submitting.value = false
  }
}

// ============ 管理员处理申诉 ============
const isAdmin = computed(() => String(user.role || '').toUpperCase() === 'ADMIN')
const adminAppeals = computed(() => records.value.filter((r) => statusOf(r) === 1))
const adminRemarks = reactive({})
const handlingId = ref(null)

async function handleAppealAction(record, approve) {
  if (handlingId.value) return
  handlingId.value = record.id
  try {
    const remark = (adminRemarks[record.id] || '').trim() || null
    await handleAppeal(record.id, { approve, remark })
    ElNotification({
      title: '处理成功',
      message: approve ? '已通过申诉并恢复信誉分' : '已驳回申诉',
      type: 'success',
    })
    await Promise.all([loadOverview(), loadRecords()])
  } catch (e) {
    console.error('申诉处理失败', e)
    ElNotification.error({ title: '处理失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    handlingId.value = null
  }
}

// ============ 数据加载 ============
async function loadOverview() {
  try {
    const res = await creditOverview()
    overview.value = res?.data || {}
  } catch (e) {
    console.error('信誉度概览加载失败', e)
  }
}

async function loadRecords() {
  try {
    const res = await creditRecords({ pageNum: 1, pageSize: isAdmin.value ? 100 : 20 })
    const d = res?.data || {}
    const list = Array.isArray(d) ? d : (Array.isArray(d.records) ? d.records : (Array.isArray(d.list) ? d.list : []))
    records.value = list
    if (!list.length && Array.isArray(overview.value?.records)) records.value = overview.value.records
  } catch (e) {
    console.error('信誉度记录加载失败', e)
    if (Array.isArray(overview.value?.records)) records.value = overview.value.records
  }
}

async function loadRanking() {
  try {
    const res = await creditRanking()
    ranking.value = res?.data || {}
  } catch (e) {
    console.error('排行榜加载失败', e)
  }
}

onMounted(() => {
  loadOverview()
  loadRecords()
  loadRanking()
})
</script>

<style scoped>
.score-card {
  background: linear-gradient(135deg, color-mix(in srgb, var(--brand) 8%, transparent), transparent 60%);
}
.score-ring {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: conic-gradient(var(--ring-color) var(--ring-progress), color-mix(in srgb, var(--text-mute) 18%, transparent) 0);
}
.score-ring-inner {
  width: 104px;
  height: 104px;
  border-radius: 50%;
  background: var(--glass-bg-strong);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.level-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px 6px 6px;
  border-radius: 999px;
  border: 1px solid;
  font-size: 14px;
  font-weight: 800;
}
.badge-medal {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  font-weight: 800;
}
.mini-stat {
  padding: 14px;
  border-radius: 14px;
  background: var(--bg-deep);
}
.credit-track {
  height: 10px;
  border-radius: 999px;
  overflow: hidden;
  background: color-mix(in srgb, var(--text-mute) 20%, transparent);
}
.credit-fill {
  height: 100%;
  border-radius: 999px;
  transition: width .6s cubic-bezier(.16, 1, .3, 1);
}
.tab-group {
  display: flex;
  gap: 4px;
  padding: 3px;
  border-radius: 10px;
  background: var(--bg-deep);
}
.tab-btn {
  padding: 5px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-soft);
  transition: all .15s;
}
.tab-btn.active {
  background: var(--brand);
  color: #fff;
}
.rank-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-radius: 12px;
  background: var(--bg-deep);
}
.rank-num {
  width: 26px;
  height: 26px;
  border-radius: 8px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 800;
  color: var(--text-mute);
  background: var(--card-soft);
}
.rank-1 { background: #f59e0b; color: #fff; }
.rank-2 { background: #94a3b8; color: #fff; }
.rank-3 { background: #cd7f32; color: #fff; }
.rank-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  flex-shrink: 0;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: color-mix(in srgb, var(--brand) 16%, transparent);
  color: var(--brand);
  font-size: 14px;
  font-weight: 800;
}
.rank-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.record-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 10px;
  border-radius: 12px;
  transition: background .15s;
}
.record-row:hover {
  background: var(--bg-deep);
}
.record-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.record-icon.plus { color: #22c55e; background: color-mix(in srgb, #22c55e 14%, transparent); }
.record-icon.minus { color: #ef4444; background: color-mix(in srgb, #ef4444 14%, transparent); }
.appeal-tag {
  display: inline-block;
  margin-top: 8px;
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
}
.appeal-1 { color: #f59e0b; background: color-mix(in srgb, #f59e0b 14%, transparent); }
.appeal-2 { color: #22c55e; background: color-mix(in srgb, #22c55e 14%, transparent); }
.appeal-3 { color: #ef4444; background: color-mix(in srgb, #ef4444 14%, transparent); }
.appeal-btn {
  margin-top: 8px;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 700;
  color: var(--brand);
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  transition: background .15s;
}
.appeal-btn:hover {
  background: color-mix(in srgb, var(--brand) 22%, transparent);
}
.admin-count {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #f59e0b;
  background: color-mix(in srgb, #f59e0b 14%, transparent);
}
.appeal-row {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 16px;
  border-radius: 14px;
  background: var(--bg-deep);
}
@media (min-width: 768px) {
  .appeal-row {
    flex-direction: row;
    align-items: center;
  }
}
.admin-actions {
  width: 100%;
  max-width: 240px;
  flex-shrink: 0;
}
.remark-input {
  padding: 8px 12px;
  font-size: 13px;
  border-radius: 10px;
  border: 1px solid var(--glass-border);
  background: var(--glass-bg);
  color: var(--text);
  outline: none;
}
.remark-input:focus {
  border-color: var(--brand);
}
.empty-state {
  padding: 30px 0;
  text-align: center;
  font-size: 13px;
  color: var(--text-mute);
}
.form-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.form-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-soft);
}
.form-input {
  width: 100%;
  padding: 10px 14px;
  border-radius: 14px;
  border: 1px solid var(--glass-border);
  background: color-mix(in srgb, var(--glass-bg) 70%, transparent);
  color: var(--text);
  font-size: 14px;
  outline: none;
  transition: border-color .15s, box-shadow .15s;
}
.form-input:focus {
  border-color: var(--brand);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand) 14%, transparent);
}
.form-textarea {
  resize: vertical;
  font-family: inherit;
}
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, .35);
  backdrop-filter: blur(6px);
}
.modal-card {
  width: 90%;
  max-width: 460px;
  border-radius: 24px;
  padding: 28px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow), 0 30px 80px -16px rgba(0, 0, 0, .2);
}
.modal-close {
  font-size: 24px;
  line-height: 1;
  color: var(--text-mute);
  cursor: pointer;
  transition: color .15s;
}
.modal-close:hover {
  color: var(--text);
}
.appeal-summary {
  padding: 14px;
  border-radius: 12px;
  background: var(--bg-deep);
}
.modal-enter-active,
.modal-leave-active {
  transition: opacity .2s;
}
.modal-enter-active .modal-card,
.modal-leave-active .modal-card {
  transition: transform .25s cubic-bezier(.4, 0, .2, 1);
}
.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}
.modal-enter-from .modal-card,
.modal-leave-to .modal-card {
  transform: scale(.95) translateY(10px);
}
</style>
