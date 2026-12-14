<template>
  <div class="offers-page min-h-screen">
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
        { label: '投递记录', to: '/applications' },
        { label: '我的 Offer', to: '/offers' },
      ]"
    />

    <div class="relative max-w-[1100px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-8">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 录用通知</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">我的 Offer</h1>
        <p class="text-lg" style="color:var(--text-soft)">每一份认可都值得被认真对待</p>
      </section>

      <!-- 概览 -->
      <section v-if="!loading && list.length" class="reveal grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        <div v-for="s in summary" :key="s.label" class="stat-card glass-card p-4 md:p-5">
          <div class="flex items-center gap-3">
            <div class="stat-icon" :style="{ background: 'color-mix(in srgb,' + s.color + ' 13%,transparent)', color: s.color }">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
            </div>
            <div>
              <div class="text-2xl font-black leading-none">{{ s.value }}</div>
              <div class="text-xs mt-1.5" style="color:var(--text-mute)">{{ s.label }}</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 加载态 -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-20 glass-card rounded-2xl" style="color:var(--text-mute)">
        <div class="loading-ring"></div>
        <p class="mt-4 text-sm">Offer 加载中...</p>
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
        <div class="flex flex-col gap-4">
          <article
            v-for="offer in list"
            :key="offer.id"
            class="reveal offer-card glass-card p-5 md:p-6 cursor-pointer"
            :class="{ 'is-expanded': expandedId === offer.id }"
            @click="toggleDetail(offer)"
          >
            <div class="flex items-start gap-4">
              <div class="offer-logo" :style="{ background: hashColor(offer.company) }">
                <svg class="w-6 h-6" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M20 7h-4V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v2H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2z" /><path d="M8 7V5h8v2" /></svg>
              </div>
              <div class="flex-1 min-w-0">
                <div class="flex flex-col md:flex-row md:items-start justify-between gap-3">
                  <div class="min-w-0">
                    <div class="flex flex-wrap items-center gap-2">
                      <h3 class="font-bold text-lg truncate">{{ offer.position }}</h3>
                      <span class="status-chip" :class="'offer-status-' + offer.status">{{ statusLabel(offer.status) }}</span>
                    </div>
                    <div class="text-sm mt-1" style="color:var(--text-soft)">{{ offer.company }}</div>
                  </div>
                  <div class="text-left md:text-right flex-shrink-0">
                    <div class="text-xl font-black" style="color:var(--brand)">{{ offer.salary || '面议' }}</div>
                    <div class="text-[11px] mt-1" style="color:var(--text-mute)">发放于 {{ offer.createdAt }}</div>
                  </div>
                </div>

                <div class="info-grid mt-4">
                  <div class="info-item">
                    <span class="info-label">入职日期</span>
                    <span class="info-value">{{ offer.onboardDate }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">接受截止</span>
                    <span class="info-value" :class="{ urgent: offer.status === 0 }">{{ offer.deadline }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">关联职位</span>
                    <span class="info-value truncate">{{ offer.jobTitle || '—' }}</span>
                  </div>
                </div>

                <p v-if="offer.remark" class="remark mt-3 text-sm leading-relaxed" style="color:var(--text-soft)">
                  <span class="font-semibold" style="color:var(--text-mute)">备注：</span>{{ offer.remark }}
                </p>

                <!-- 展开详情 -->
                <div v-if="expandedId === offer.id" class="detail-panel mt-4 pt-4" style="border-top:1px solid var(--line)" @click.stop>
                  <div v-if="detailLoading" class="text-xs py-2" style="color:var(--text-mute)">详情加载中...</div>
                  <div v-else class="detail-grid">
                    <div><span class="info-label">Offer 编号</span><span class="info-value">#{{ offer.id }}</span></div>
                    <div><span class="info-label">投递记录</span><span class="info-value">#{{ offer.applyId || '—' }}</span></div>
                    <div><span class="info-label">最近更新</span><span class="info-value">{{ offer.updatedAt }}</span></div>
                    <div><span class="info-label">当前状态</span><span class="info-value">{{ statusLabel(offer.status) }}</span></div>
                  </div>
                </div>

                <!-- 操作 -->
                <div class="flex flex-wrap items-center gap-2 mt-4" @click.stop>
                  <button v-if="offer.status === 0" class="btn-brand px-4 py-2 rounded-xl text-xs font-semibold" @click="respond(offer, true)">接受 Offer</button>
                  <button v-if="offer.status === 0" class="btn-ghost px-4 py-2 rounded-xl text-xs font-semibold danger" @click="respond(offer, false)">拒绝</button>
                  <button class="btn-ghost px-4 py-2 rounded-xl text-xs font-semibold" @click="toggleDetail(offer)">
                    {{ expandedId === offer.id ? '收起详情' : '查看详情' }}
                    <svg class="w-3.5 h-3.5 inline -mt-0.5 transition-transform" :class="{ 'rotate-180': expandedId === offer.id }" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m6 9 6 6 6-6" /></svg>
                  </button>
                  <span v-if="offer.status !== 0" class="text-xs ml-auto" style="color:var(--text-mute)">{{ statusHint(offer.status) }}</span>
                </div>
              </div>
            </div>
          </article>
        </div>

        <!-- 空状态 -->
        <div v-if="!list.length" class="empty-state reveal glass-card rounded-2xl">
          <div class="empty-icon">
            <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><rect x="3" y="8" width="18" height="13" rx="2" /><path d="M8 8V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v3" /><path d="M3 13h18" /></svg>
          </div>
          <h3 class="text-xl font-bold mt-4">暂无 Offer，继续努力投递吧</h3>
          <p class="text-sm mt-2" style="color:var(--text-mute)">好的机会正在路上，保持节奏</p>
          <router-link to="/jobs" class="magnetic btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold inline-flex">浏览职位</router-link>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification, ElMessageBox } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { myOffers, respondOffer, offerDetail } from '@/api/boost'
import { formatDate, formatDateTime } from '@/utils/format'

useScrollAnimations()

const loading = ref(true)
const loadError = ref(false)
const list = ref([])
const expandedId = ref(null)
const detailLoading = ref(false)
const actingIds = ref(new Set())

const STATUS = {
  0: { key: 'pending', label: '待接受' },
  1: { key: 'accepted', label: '已接受' },
  2: { key: 'rejected', label: '已拒绝' },
  3: { key: 'expired', label: '已过期' },
}
const STRING_STATUS = {
  pending: 0, wait: 0, '待接受': 0,
  accepted: 1, accept: 1, '已接受': 1,
  rejected: 2, decline: 2, '已拒绝': 2,
  expired: 3, '已过期': 3,
}

function toStatus(v) {
  if (typeof v === 'string' && !/^\d+$/.test(v)) {
    const s = STRING_STATUS[v.trim()]
    return s === undefined ? 0 : s
  }
  const n = Number(v)
  return STATUS[n] ? n : 0
}

function hashColor(str) {
  const palette = ['#5B4BE0', '#06b6d4', '#f59e0b', '#22c55e', '#ec4899', '#8b5cf6', '#f97316']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return palette[h]
}

function normalize(o) {
  return {
    id: o.id,
    applyId: o.applyId,
    jobId: o.jobId,
    position: o.position || o.jobTitle || '职位',
    jobTitle: o.jobTitle || o.position || '',
    company: o.companyName || o.company || '企业',
    salary: o.salary || '',
    onboardDate: formatDate(o.onboardDate || o.entryDate),
    deadline: formatDate(o.deadline || o.expireDate),
    status: toStatus(o.status),
    remark: o.remark || '',
    createdAt: formatDateTime(o.createTime),
    updatedAt: formatDateTime(o.updateTime),
  }
}

function applyDetail(item, o) {
  if (!o || typeof o !== 'object') return
  item.position = o.position || o.jobTitle || item.position
  item.jobTitle = o.jobTitle || o.position || item.jobTitle
  item.company = o.companyName || o.company || item.company
  item.salary = o.salary || item.salary
  item.onboardDate = formatDate(o.onboardDate || o.entryDate) !== '—' ? formatDate(o.onboardDate || o.entryDate) : item.onboardDate
  item.deadline = formatDate(o.deadline || o.expireDate) !== '—' ? formatDate(o.deadline || o.expireDate) : item.deadline
  item.status = toStatus(o.status ?? item.status)
  item.remark = o.remark || item.remark
  item.applyId = o.applyId ?? item.applyId
}

async function loadList() {
  loading.value = true
  loadError.value = false
  try {
    const res = await myOffers()
    const d = res && res.data
    const arr = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : (d && Array.isArray(d.list) ? d.list : []))
    list.value = arr.map(normalize)
  } catch (e) {
    console.error('Offer 加载失败', e)
    loadError.value = true
    ElNotification.error({ title: '加载失败', message: e?.result?.message || 'Offer 列表加载失败，请稍后重试' })
  } finally {
    loading.value = false
  }
}

const summary = computed(() => {
  const c = (s) => list.value.filter((o) => o.status === s).length
  return [
    { label: '待接受', value: c(0), color: '#22c55e', icon: '<circle cx="12" cy="12" r="9" /><polyline points="12 7 12 12 15 14" />' },
    { label: '已接受', value: c(1), color: '#5B4BE0', icon: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" />' },
    { label: '已拒绝', value: c(2), color: '#ef4444', icon: '<circle cx="12" cy="12" r="10" /><line x1="15" y1="9" x2="9" y2="15" /><line x1="9" y1="9" x2="15" y2="15" />' },
    { label: '已过期', value: c(3), color: '#94a3b8', icon: '<circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" />' },
  ]
})

function statusLabel(s) {
  return STATUS[s]?.label || '待接受'
}

function statusHint(s) {
  return { 1: '期待你的职场新旅程', 2: '已婉拒该机会', 3: '该 Offer 已失效' }[s] || ''
}

async function toggleDetail(offer) {
  if (expandedId.value === offer.id) {
    expandedId.value = null
    return
  }
  expandedId.value = offer.id
  detailLoading.value = true
  try {
    const res = await offerDetail(offer.id)
    applyDetail(offer, res && res.data)
  } catch (e) {
    console.error('Offer 详情加载失败', e)
  } finally {
    detailLoading.value = false
  }
}

async function respond(offer, accept) {
  if (actingIds.value.has(offer.id)) return
  try {
    await ElMessageBox.confirm(
      `确定要${accept ? '接受' : '拒绝'}「${offer.company} · ${offer.position}」的 Offer 吗？${accept ? '' : '拒绝后不可撤销。'}`,
      accept ? '接受 Offer' : '拒绝 Offer',
      {
        confirmButtonText: accept ? '确认接受' : '确认拒绝',
        cancelButtonText: '再想想',
        type: accept ? 'success' : 'warning',
        confirmButtonClass: accept ? '' : 'el-button--danger',
      },
    )
  } catch (e) {
    if (e === 'cancel' || e === 'close') return
    return
  }

  actingIds.value.add(offer.id)
  try {
    const res = await respondOffer(offer.id, accept)
    const d = res && res.data
    offer.status = d && typeof d === 'object' ? toStatus(d.status ?? (accept ? 1 : 2)) : (accept ? 1 : 2)
    ElNotification.success({ title: accept ? '已接受 Offer' : '已拒绝 Offer', message: accept ? '恭喜开启新的职业旅程' : '已向企业反馈你的决定' })
  } catch (e) {
    console.error('Offer 应答失败', e)
    ElNotification.error({ title: '操作失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    actingIds.value.delete(offer.id)
  }
}

onMounted(loadList)
</script>

<style scoped>
.stat-card { transition: transform .3s; }
.stat-card:hover { transform: translateY(-3px); }
.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.offer-card { transition: transform .3s, border-color .3s, box-shadow .3s; }
.offer-card:hover { transform: translateY(-2px); border-color: color-mix(in srgb, var(--brand) 22%, var(--glass-border)); }
.offer-card.is-expanded { border-color: color-mix(in srgb, var(--brand) 35%, var(--glass-border)); box-shadow: 0 14px 40px -16px var(--shadow-strong); }
.offer-logo {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.status-chip {
  padding: 4px 11px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}
.offer-status-0 { background: color-mix(in srgb, #22c55e 15%, transparent); color: #16a34a; }
.offer-status-1 { background: color-mix(in srgb, var(--brand) 14%, transparent); color: var(--brand); }
.offer-status-2 { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.offer-status-3 { background: color-mix(in srgb, #94a3b8 18%, transparent); color: #64748b; }

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--bg-deep);
}
.info-item { display: flex; flex-direction: column; gap: 4px; min-width: 0; }
.info-label { font-size: 11px; color: var(--text-mute); }
.info-value { font-size: 13px; font-weight: 600; }
.info-value.urgent { color: #f59e0b; }
.remark {
  padding: 10px 12px;
  border-radius: 10px;
  background: color-mix(in srgb, var(--brand) 6%, transparent);
  border-left: 3px solid var(--brand);
}
.detail-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.detail-grid > div { display: flex; flex-direction: column; gap: 4px; }
.btn-ghost.danger { color: #ef4444; }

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

@media (max-width: 640px) {
  .offer-logo { width: 42px; height: 42px; border-radius: 12px; }
  .detail-grid { grid-template-columns: 1fr 1fr; }
}
</style>
