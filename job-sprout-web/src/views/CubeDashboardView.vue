<template>
  <div class="cube-dashboard-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="数据驾驶舱"
      action-to="/data-dashboard"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据驾驶舱', to: '/data-dashboard' },
        { label: '立方看板', to: '/cube-dashboard' },
        { label: '投递记录', to: '/applications' },
        { label: '信誉度', to: '/credit' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-4">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 立体数据看板</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">求职数据魔方</h1>
        <p class="text-lg" style="color:var(--text-soft)">拖动魔方旋转，六个面查看六类求职数据</p>
      </section>

      <!-- 拖拽提示 + 当前面 -->
      <div class="reveal flex flex-wrap items-center gap-3 mb-6">
        <div class="hint-pill">
          <span class="hint-dot"></span>
          按住拖拽旋转 · 松手惯性吸附
        </div>
        <div class="face-pill">
          当前朝向：<b :style="{ color: activeFace.color }">{{ activeFace.label }}</b>
        </div>
        <button class="mini-toggle" :class="{ on: autoRotate }" @click="toggleAutoRotate">
          <span class="toggle-track"><span class="toggle-knob"></span></span>
          自动旋转
        </button>
        <button class="mini-btn" @click="resetView">重置视角</button>
      </div>

      <!-- 立方体舞台 -->
      <div class="reveal stage-wrap">
        <div
          ref="stageRef"
          class="cube-stage"
          @pointerdown="onPointerDown"
          @pointermove="onPointerMove"
          @pointerup="onPointerUp"
          @pointercancel="onPointerUp"
          @pointerleave="onPointerUp"
        >
          <div class="cube" :style="cubeStyle">
            <!-- 正面：核心总览 -->
            <section class="cube-face face-front" :style="faceStyle(faces.front)">
              <header class="face-head">
                <span class="face-icon" v-html="faces.front.icon"></span>
                <span>{{ faces.front.label }}</span>
              </header>
              <div class="face-body front-grid">
                <div class="front-metric" v-for="m in frontMetrics" :key="m.label">
                  <div class="front-value" :style="{ color: m.color }">{{ m.value.toLocaleString() }}</div>
                  <div class="front-label">{{ m.label }}</div>
                </div>
              </div>
              <footer class="face-foot">投递 · 面试 · 收藏 · Offer</footer>
            </section>

            <!-- 右面：转化漏斗 -->
            <section class="cube-face face-right" :style="faceStyle(faces.right)">
              <header class="face-head">
                <span class="face-icon" v-html="faces.right.icon"></span>
                <span>{{ faces.right.label }}</span>
              </header>
              <div class="face-body funnel-body">
                <div class="funnel-row" v-for="s in funnelRows" :key="s.key">
                  <span class="funnel-name">{{ s.name }}</span>
                  <div class="funnel-track">
                    <div class="funnel-fill" :style="{ width: s.width + '%', background: s.color }"></div>
                  </div>
                  <span class="funnel-val">{{ s.value }}</span>
                </div>
              </div>
              <footer class="face-foot">从投递到 Offer 的转化</footer>
            </section>

            <!-- 背面：投递趋势 -->
            <section class="cube-face face-back" :style="faceStyle(faces.back)">
              <header class="face-head">
                <span class="face-icon" v-html="faces.back.icon"></span>
                <span>{{ faces.back.label }}</span>
              </header>
              <div class="face-body">
                <svg viewBox="0 0 300 130" class="mini-svg" preserveAspectRatio="none">
                  <defs>
                    <linearGradient id="cubeTrendFill" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stop-color="#7C6BFF" stop-opacity="0.45" />
                      <stop offset="100%" stop-color="#7C6BFF" stop-opacity="0" />
                    </linearGradient>
                  </defs>
                  <polygon v-if="trendArea" :points="trendArea" fill="url(#cubeTrendFill)" />
                  <polyline v-if="trendPoints" :points="trendPoints" fill="none" stroke="#7C6BFF" stroke-width="3"
                    stroke-linejoin="round" stroke-linecap="round" />
                  <text v-if="!trendPoints" x="150" y="70" text-anchor="middle" class="svg-empty">暂无趋势数据</text>
                </svg>
                <div class="trend-legend">
                  <span>{{ trendStart }}</span><span>近 {{ trendCount }} 天</span><span>{{ trendEnd }}</span>
                </div>
              </div>
              <footer class="face-foot">每日投递量走势</footer>
            </section>

            <!-- 左面：薪资分布 -->
            <section class="cube-face face-left" :style="faceStyle(faces.left)">
              <header class="face-head">
                <span class="face-icon" v-html="faces.left.icon"></span>
                <span>{{ faces.left.label }}</span>
              </header>
              <div class="face-body">
                <svg viewBox="0 0 300 130" class="mini-svg" preserveAspectRatio="none">
                  <g v-for="(b, i) in salaryBars" :key="i">
                    <rect :x="b.x" :y="b.y" :width="b.w" :height="b.h" rx="4"
                      :fill="i % 2 ? '#22C55E' : '#5B4BE0'" />
                    <text :x="b.x + b.w / 2" :y="b.y - 4" text-anchor="middle" class="svg-val">{{ b.value }}</text>
                    <text :x="b.x + b.w / 2" y="126" text-anchor="middle" class="svg-axis">{{ b.range }}</text>
                  </g>
                  <text v-if="!salaryBars.length" x="150" y="70" text-anchor="middle" class="svg-empty">暂无薪资数据</text>
                </svg>
              </div>
              <footer class="face-foot">投递职位薪资区间</footer>
            </section>

            <!-- 顶面：能力雷达 -->
            <section class="cube-face face-top" :style="faceStyle(faces.top)">
              <header class="face-head">
                <span class="face-icon" v-html="faces.top.icon"></span>
                <span>{{ faces.top.label }}</span>
              </header>
              <div class="face-body radar-body">
                <svg viewBox="0 0 300 150" class="mini-svg">
                  <g transform="translate(0,10)">
                    <polygon v-for="ring in [1, 0.66, 0.33]" :key="ring"
                      :points="radarRing(ring)" fill="none" stroke="var(--glass-border)" stroke-width="1" />
                    <line v-for="(p, i) in radarAxes" :key="'a'+i" x1="150" y1="72" :x2="p.x" :y2="p.y"
                      stroke="var(--glass-border)" stroke-width="1" />
                    <polygon v-if="radarPoints" :points="radarPoints" fill="rgba(91,75,224,.30)"
                      stroke="#5B4BE0" stroke-width="2" />
                    <text v-for="(l, i) in radarLabels" :key="'l'+i" :x="l.x" :y="l.y" text-anchor="middle"
                      class="svg-axis">{{ l.name }}</text>
                    <text v-if="!radarPoints" x="150" y="76" text-anchor="middle" class="svg-empty">暂无能力数据</text>
                  </g>
                </svg>
              </div>
              <footer class="face-foot">综合能力评估</footer>
            </section>

            <!-- 底面：信誉度 -->
            <section class="cube-face face-bottom" :style="faceStyle(faces.bottom)">
              <header class="face-head">
                <span class="face-icon" v-html="faces.bottom.icon"></span>
                <span>{{ faces.bottom.label }}</span>
              </header>
              <div class="face-body credit-body">
                <div class="credit-ring-wrap">
                  <svg viewBox="0 0 120 120" class="credit-ring">
                    <circle cx="60" cy="60" r="48" fill="none" stroke="var(--glass-border)" stroke-width="10" />
                    <circle cx="60" cy="60" r="48" fill="none" :stroke="faces.bottom.color" stroke-width="10"
                      stroke-linecap="round" :stroke-dasharray="creditCirc" :stroke-dashoffset="creditOffset"
                      transform="rotate(-90 60 60)" />
                    <text x="60" y="58" text-anchor="middle" class="credit-num">{{ creditScore }}</text>
                    <text x="60" y="78" text-anchor="middle" class="credit-unit">信誉分</text>
                  </svg>
                </div>
                <div class="credit-level">
                  <span class="level-badge">{{ creditLevel || '—' }}</span>
                  <span class="credit-tip">下一等级 {{ creditNext }} 分</span>
                </div>
              </div>
              <footer class="face-foot">信誉等级与积分</footer>
            </section>
          </div>
        </div>
        <div class="cube-shadow"></div>
      </div>

      <!-- 六面快捷跳转 -->
      <section class="reveal">
        <div class="nav-title">快速转向</div>
        <div class="face-nav">
          <button v-for="f in faceNav" :key="f.key" class="face-nav-btn"
            :class="{ active: activeFace.key === f.key }" @click="goToFace(f.key)">
            <span class="nav-icon" v-html="f.icon"></span>
            <span>{{ f.label }}</span>
          </button>
        </div>
      </section>

      <div class="reveal tip-card" style="margin-top: 22px">
        <b>关于这个魔方</b> · 六个面对应六类真实数据：总览、转化漏斗、投递趋势、薪资分布、能力评估、信誉度。
        数据来自统计接口， loading 时显示占位。按住魔方任意位置拖动即可旋转，松手后会自动吸附到最近的面；
        也可以点下方按钮直接转向某一面。<span style="color:var(--text-mute)">（纯 CSS 3D 实现，无额外依赖）</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import {
  statsOverview, statsFunnel, statsTrend, statsSalary, statsAbility, creditOverview,
} from '@/api/boost'

useScrollAnimations()

const num = (v) => {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

// ============ 六个面的元信息 ============
const svgIcon = (inner) => `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">${inner}</svg>`
const ICONS = {
  grid: svgIcon('<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>'),
  funnel: svgIcon('<path d="M3 4h18l-7 8v6l-4 2v-8L3 4z"/>'),
  trend: svgIcon('<path d="M3 17l6-6 4 3 8-9"/><path d="M21 5v5h-5"/>'),
  salary: svgIcon('<rect x="3" y="9" width="5" height="11" rx="1"/><rect x="10" y="5" width="5" height="15" rx="1"/><rect x="17" y="12" width="5" height="8" rx="1"/>'),
  radar: svgIcon('<path d="M12 2l9 7-3 11H6L3 9l9-7z"/><path d="M12 7l5 4-2 6H9l-2-6 5-4z"/>'),
  credit: svgIcon('<circle cx="12" cy="8" r="6"/><path d="M8 14l-2 7 6-3 6 3-2-7"/>'),
}

const faces = {
  front: { label: '求职总览', color: '#5B4BE0', icon: ICONS.grid },
  right: { label: '转化漏斗', color: '#22C55E', icon: ICONS.funnel },
  back: { label: '投递趋势', color: '#7C6BFF', icon: ICONS.trend },
  left: { label: '薪资分布', color: '#06B6D4', icon: ICONS.salary },
  top: { label: '能力雷达', color: '#F59E0B', icon: ICONS.radar },
  bottom: { label: '信誉中心', color: '#EC4899', icon: ICONS.credit },
}

function faceStyle(f) {
  return { '--face-color': f.color }
}

// ============ 数据 ============
const overview = ref({})
const funnelData = ref({})
const trendData = ref([])
const salaryData = ref([])
const abilityData = ref({})
const creditData = ref({})

const frontMetrics = computed(() => [
  { label: '总投递', value: num(overview.value.totalApplied), color: '#5B4BE0' },
  { label: '面试数', value: num(overview.value.interviews), color: '#22C55E' },
  { label: '收藏数', value: num(overview.value.favorites), color: '#F59E0B' },
  { label: 'Offer', value: num(overview.value.offers), color: '#06B6D4' },
])

const FUNNEL_STAGES = [
  { key: 'applied', name: '已投递' },
  { key: 'viewed', name: '被查看' },
  { key: 'interviewInvited', name: '面试邀请' },
  { key: 'interviewed', name: '已面试' },
  { key: 'offerReceived', name: '收到 Offer' },
]
const FUNNEL_COLORS = ['#5B4BE0', '#6D5CE8', '#7C6BFF', '#A78BFA', '#22C55E']
const funnelRows = computed(() => {
  const d = funnelData.value || {}
  const values = FUNNEL_STAGES.map((s) => num(d[s.key]))
  const max = Math.max(1, ...values)
  return FUNNEL_STAGES.map((s, i) => ({
    key: s.key, name: s.name, value: values[i],
    width: Math.max(6, (values[i] / max) * 100), color: FUNNEL_COLORS[i],
  }))
})

const trendPoints = computed(() => {
  const list = trendData.value || []
  if (!list.length) return ''
  const vals = list.map((p) => num(p.count))
  const max = Math.max(1, ...vals)
  return vals.map((v, i) => {
    const x = list.length === 1 ? 150 : (i / (list.length - 1)) * 290 + 5
    const y = 112 - (v / max) * 96
    return `${x.toFixed(1)},${y.toFixed(1)}`
  }).join(' ')
})
const trendArea = computed(() => {
  if (!trendPoints.value) return ''
  return `5,112 ${trendPoints.value} 295,112`
})
const trendCount = computed(() => (trendData.value || []).length)
const trendStart = computed(() => fmtDate(trendData.value?.[0]?.date))
const trendEnd = computed(() => fmtDate(trendData.value?.[trendData.value.length - 1]?.date))
function fmtDate(d) {
  if (!d) return '—'
  const s = String(d).slice(5)
  return s || '—'
}

const salaryBars = computed(() => {
  const list = salaryData.value || []
  if (!list.length) return []
  const max = Math.max(1, ...list.map((p) => num(p.count)))
  const slot = 300 / list.length
  const bw = Math.min(34, slot * 0.6)
  return list.map((p, i) => {
    const h = Math.max(4, (num(p.count) / max) * 92)
    return {
      x: i * slot + (slot - bw) / 2,
      y: 112 - h,
      w: bw,
      h,
      value: num(p.count),
      range: String(p.range || '').replace(/[kK]/g, ''),
    }
  })
})

const dims = computed(() => (Array.isArray(abilityData.value?.dimensions) ? abilityData.value.dimensions : []))
const RADAR_CX = 150, RADAR_CY = 72, RADAR_R = 56
function radarAxis(i, total) {
  const angle = -Math.PI / 2 + (i / total) * Math.PI * 2
  return { x: RADAR_CX + Math.cos(angle) * RADAR_R, y: RADAR_CY + Math.sin(angle) * RADAR_R }
}
const radarAxes = computed(() => dims.value.map((_, i) => radarAxis(i, dims.value.length)))
function radarRing(scale) {
  if (!dims.value.length) return ''
  return dims.value.map((_, i) => {
    const angle = -Math.PI / 2 + (i / dims.value.length) * Math.PI * 2
    return `${(RADAR_CX + Math.cos(angle) * RADAR_R * scale).toFixed(1)},${(RADAR_CY + Math.sin(angle) * RADAR_R * scale).toFixed(1)}`
  }).join(' ')
}
const radarPoints = computed(() => {
  if (!dims.value.length) return ''
  return dims.value.map((d, i) => {
    const angle = -Math.PI / 2 + (i / dims.value.length) * Math.PI * 2
    const r = RADAR_R * Math.min(1, Math.max(0, num(d.score) / 100))
    return `${(RADAR_CX + Math.cos(angle) * r).toFixed(1)},${(RADAR_CY + Math.sin(angle) * r).toFixed(1)}`
  }).join(' ')
})
const radarLabels = computed(() => dims.value.map((d, i) => {
  const angle = -Math.PI / 2 + (i / dims.value.length) * Math.PI * 2
  return {
    name: String(d.name || '').slice(0, 5),
    x: RADAR_CX + Math.cos(angle) * (RADAR_R + 20),
    y: RADAR_CY + Math.sin(angle) * (RADAR_R + 20) + 4,
  }
}))

const creditScore = computed(() => Math.round(num(creditData.value.score)))
const creditLevel = computed(() => creditData.value.level || '')
const creditNext = computed(() => (creditData.value.nextLevelScore != null ? num(creditData.value.nextLevelScore) : '—'))
const CREDIT_CIRC = 2 * Math.PI * 48
const creditCirc = CREDIT_CIRC.toFixed(1)
const creditOffset = computed(() => (CREDIT_CIRC * (1 - Math.min(100, Math.max(0, creditScore.value)) / 100)).toFixed(1))

// ============ 立方体旋转控制 ============
const stageRef = ref(null)
const rotX = ref(-16)
const rotY = ref(-24)
const velX = ref(0)
const velY = ref(0)
const dragging = ref(false)
const autoRotate = ref(true)
let snapping = false
let snapTarget = { x: 0, y: 0 }
let lastX = 0
let lastY = 0
let rafId = null

const cubeStyle = computed(() => ({
  transform: `rotateX(${rotX.value}deg) rotateY(${rotY.value}deg)`,
  transition: dragging.value ? 'none' : 'transform .12s linear',
}))

function clampX(v) { return Math.max(-92, Math.min(92, v)) }

function onPointerDown(e) {
  dragging.value = true
  snapping = false
  autoRotate.value = false
  velX.value = velY.value = 0
  lastX = e.clientX
  lastY = e.clientY
  stageRef.value?.setPointerCapture?.(e.pointerId)
}

function onPointerMove(e) {
  if (!dragging.value) return
  const dx = e.clientX - lastX
  const dy = e.clientY - lastY
  lastX = e.clientX
  lastY = e.clientY
  velY.value = dx * 0.32
  velX.value = -dy * 0.32
  rotY.value += dx * 0.32
  rotX.value = clampX(rotX.value - dy * 0.32)
}

function onPointerUp(e) {
  if (!dragging.value) return
  dragging.value = false
  stageRef.value?.releasePointerCapture?.(e.pointerId)
}

// 面朝向对应的立方体目标角度（面法线转到正前方）
const FACE_ANGLES = {
  front: { x: 0, y: 0 },
  right: { x: 0, y: -90 },
  back: { x: 0, y: -180 },
  left: { x: 0, y: 90 },
  top: { x: -90, y: 0 },
  bottom: { x: 90, y: 0 },
}

function goToFace(key) {
  const t = FACE_ANGLES[key]
  if (!t) return
  autoRotate.value = false
  velX.value = velY.value = 0
  // 取与当前角度最接近的等价目标，避免绕远路
  const yCandidates = [t.y - 360, t.y, t.y + 360, t.y + 720]
  let bestY = t.y
  let bestDiff = Infinity
  for (const y of yCandidates) {
    const diff = Math.abs(y - rotY.value)
    if (diff < bestDiff) { bestDiff = diff; bestY = y }
  }
  snapTarget = { x: clampX(t.x), y: bestY }
  snapping = true
}

function resetView() {
  goToFace('front')
}

function toggleAutoRotate() {
  autoRotate.value = !autoRotate.value
  if (autoRotate.value) snapping = false
}

// 根据当前角度判断最靠近的面
const activeFace = computed(() => {
  const rx = rotX.value
  if (rx <= -60) return { key: 'top', label: faces.top.label, color: faces.top.color }
  if (rx >= 60) return { key: 'bottom', label: faces.bottom.label, color: faces.bottom.color }
  let y = ((rotY.value % 360) + 360) % 360
  if (y > 180) y -= 360
  let key = 'front'
  if (y <= -135 || y > 135) key = 'back'
  else if (y <= -45) key = 'right'
  else if (y > 45) key = 'left'
  return { key, label: faces[key].label, color: faces[key].color }
})

const faceNav = ['front', 'right', 'back', 'left', 'top', 'bottom'].map((k) => ({
  key: k, label: faces[k].label, color: faces[k].color, icon: faces[k].icon,
}))

function animate() {
  if (!dragging.value) {
    if (snapping) {
      rotX.value += (snapTarget.x - rotX.value) * 0.14
      // Y 用最短路径逼近
      let dy = snapTarget.y - rotY.value
      if (dy > 180) dy -= 360
      if (dy < -180) dy += 360
      rotY.value += dy * 0.14
      if (Math.abs(snapTarget.x - rotX.value) < 0.3 && Math.abs(dy) < 0.3) {
        rotX.value = snapTarget.x
        rotY.value = snapTarget.y
        snapping = false
      }
    } else if (Math.abs(velX.value) + Math.abs(velY.value) > 0.08) {
      rotX.value = clampX(rotX.value + velX.value)
      rotY.value += velY.value
      velX.value *= 0.94
      velY.value *= 0.94
    } else if (autoRotate.value) {
      rotY.value -= 0.14
      velX.value = velY.value = 0
    } else {
      velX.value = velY.value = 0
    }
  }
  rafId = requestAnimationFrame(animate)
}

async function loadData() {
  const [overviewR, funnelR, trendR, salaryR, abilityR, creditR] = await Promise.allSettled([
    statsOverview(), statsFunnel(), statsTrend(), statsSalary(), statsAbility(), creditOverview(),
  ])
  if (overviewR.status === 'fulfilled') overview.value = overviewR.value?.data || {}
  if (funnelR.status === 'fulfilled') funnelData.value = funnelR.value?.data || {}
  if (trendR.status === 'fulfilled') {
    const d = trendR.value?.data
    trendData.value = Array.isArray(d) ? d : []
  }
  if (salaryR.status === 'fulfilled') {
    const d = salaryR.value?.data
    salaryData.value = Array.isArray(d) ? d : []
  }
  if (abilityR.status === 'fulfilled') abilityData.value = abilityR.value?.data || {}
  if (creditR.status === 'fulfilled') creditData.value = creditR.value?.data || {}
  ;[overviewR, funnelR, trendR, salaryR, abilityR, creditR].forEach((r) => {
    if (r.status === 'rejected') console.error('立方看板数据加载失败', r.reason)
  })
}

onMounted(() => {
  nextTick(() => {
    rafId = requestAnimationFrame(animate)
  })
  loadData()
})

onBeforeUnmount(() => {
  if (rafId) cancelAnimationFrame(rafId)
})
</script>

<style scoped>
/* 背景复用项目风格 */
.bg-grid {
  position: absolute; inset: 0; pointer-events: none;
  background-image: linear-gradient(rgba(124,107,255,.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(124,107,255,.05) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: linear-gradient(to bottom, #000, transparent 80%);
}
.bg-glow { position: absolute; border-radius: 50%; filter: blur(90px); pointer-events: none; opacity: .5; }
.bg-glow.g1 { width: 460px; height: 460px; background: rgba(91,75,224,.30); top: -120px; left: -100px; }
.bg-glow.g2 { width: 400px; height: 400px; background: rgba(34,197,94,.18); top: 220px; right: -120px; }

.hint-pill, .face-pill {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 8px 14px; border-radius: 999px; font-size: 13px;
  background: var(--glass-bg, rgba(255,255,255,.5));
  border: 1px solid var(--glass-border);
  color: var(--text-soft);
  backdrop-filter: blur(10px);
}
.hint-dot { width: 8px; height: 8px; border-radius: 50%; background: #22C55E; box-shadow: 0 0 0 4px rgba(34,197,94,.15); }
.mini-toggle, .mini-btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 8px 14px; border-radius: 999px; font-size: 13px; cursor: pointer;
  background: var(--glass-bg, rgba(255,255,255,.5));
  border: 1px solid var(--glass-border); color: var(--text-soft);
  backdrop-filter: blur(10px); transition: all .2s;
}
.mini-toggle:hover, .mini-btn:hover { border-color: var(--brand); color: var(--brand); }
.toggle-track { width: 30px; height: 17px; border-radius: 999px; background: var(--text-mute); position: relative; transition: background .2s; }
.toggle-knob { position: absolute; top: 2px; left: 2px; width: 13px; height: 13px; border-radius: 50%; background: #fff; transition: transform .2s; }
.mini-toggle.on .toggle-track { background: var(--brand); }
.mini-toggle.on .toggle-knob { transform: translateX(13px); }

/* 舞台与立方体 */
.stage-wrap { position: relative; display: flex; justify-content: center; padding: 30px 0 54px; perspective: 1100px; }
.cube-stage {
  width: 340px; height: 340px;
  cursor: grab; touch-action: none; user-select: none;
  perspective: 1100px;
  position: relative; z-index: 2;
}
.cube-stage:active { cursor: grabbing; }
.cube {
  --half: 170px;
  width: 100%; height: 100%; position: relative;
  transform-style: preserve-3d;
  will-change: transform;
}
.cube-face {
  position: absolute; inset: 0;
  width: 340px; height: 340px;
  border-radius: 20px;
  display: flex; flex-direction: column;
  padding: 18px;
  box-sizing: border-box;
  backface-visibility: hidden;
  background: linear-gradient(145deg,
    color-mix(in srgb, var(--face-color) 9%, var(--glass-bg, rgba(255,255,255,.72))),
    var(--glass-bg, rgba(255,255,255,.55)));
  border: 1.5px solid color-mix(in srgb, var(--face-color) 45%, var(--glass-border));
  box-shadow: inset 0 1px 0 rgba(255,255,255,.5), 0 12px 40px -12px color-mix(in srgb, var(--face-color) 35%, transparent);
  backdrop-filter: blur(14px);
  overflow: hidden;
}
html.dark .cube-face {
  background: linear-gradient(145deg,
    color-mix(in srgb, var(--face-color) 16%, rgba(30,32,52,.92)),
    rgba(24,26,44,.86));
}
.face-front  { transform: rotateY(0deg) translateZ(var(--half)); }
.face-right  { transform: rotateY(90deg) translateZ(var(--half)); }
.face-back   { transform: rotateY(180deg) translateZ(var(--half)); }
.face-left   { transform: rotateY(-90deg) translateZ(var(--half)); }
.face-top    { transform: rotateX(90deg) translateZ(var(--half)); }
.face-bottom { transform: rotateX(-90deg) translateZ(var(--half)); }

.face-head {
  display: flex; align-items: center; gap: 9px;
  font-weight: 800; font-size: 17px; margin-bottom: 14px;
  color: var(--face-color);
}
.face-icon {
  width: 30px; height: 30px; border-radius: 9px; display: inline-flex;
  align-items: center; justify-content: center;
  background: color-mix(in srgb, var(--face-color) 16%, transparent);
}
.face-icon :deep(svg) { width: 18px; height: 18px; fill: none; stroke: currentColor; stroke-width: 2; stroke-linecap: round; stroke-linejoin: round; }
.face-body { flex: 1; min-height: 0; display: flex; flex-direction: column; justify-content: center; }
.face-foot { text-align: center; font-size: 12px; color: var(--text-mute); margin-top: 10px; }

/* 正面指标 */
.front-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.front-metric {
  padding: 16px 10px; border-radius: 14px; text-align: center;
  background: var(--glass-bg, rgba(255,255,255,.5));
  border: 1px solid var(--glass-border);
}
.front-value { font-size: 30px; font-weight: 900; line-height: 1.1; }
.front-label { font-size: 12px; color: var(--text-mute); margin-top: 6px; }

/* 漏斗 */
.funnel-body { gap: 10px; }
.funnel-row { display: grid; grid-template-columns: 62px 1fr 30px; align-items: center; gap: 8px; }
.funnel-name { font-size: 12px; color: var(--text-soft); white-space: nowrap; }
.funnel-track { height: 14px; border-radius: 7px; background: var(--glass-border); overflow: hidden; }
.funnel-fill { height: 100%; border-radius: 7px; transition: width .5s; }
.funnel-val { font-size: 12px; font-weight: 700; text-align: right; }

/* SVG 迷你图 */
.mini-svg { width: 100%; height: 200px; }
.svg-empty { fill: var(--text-mute); font-size: 13px; }
.svg-val { fill: var(--text-soft); font-size: 11px; font-weight: 700; }
.svg-axis { fill: var(--text-mute); font-size: 10px; }
.trend-legend { display: flex; justify-content: space-between; font-size: 11px; color: var(--text-mute); margin-top: 2px; }

/* 信誉环 */
.credit-body { flex-direction: row; align-items: center; gap: 12px; justify-content: center; }
.credit-ring-wrap { width: 168px; height: 168px; flex-shrink: 0; }
.credit-ring { width: 100%; height: 100%; }
.credit-num { font-size: 30px; font-weight: 900; fill: var(--text); }
.credit-unit { font-size: 11px; fill: var(--text-mute); }
.credit-level { display: flex; flex-direction: column; gap: 10px; align-items: flex-start; }
.level-badge {
  font-size: 16px; font-weight: 800; padding: 8px 14px; border-radius: 10px;
  color: #EC4899; background: rgba(236,72,153,.12); border: 1px solid rgba(236,72,153,.3);
}
.credit-tip { font-size: 12px; color: var(--text-mute); }

/* 立方体投影 */
.cube-shadow {
  position: absolute; bottom: 18px; left: 50%; transform: translateX(-50%);
  width: 260px; height: 34px; border-radius: 50%;
  background: radial-gradient(ellipse, rgba(91,75,224,.35), transparent 70%);
  filter: blur(8px); z-index: 1;
}

/* 六面导航 */
.nav-title { font-size: 13px; color: var(--text-mute); margin-bottom: 12px; font-weight: 600; }
.face-nav { display: flex; flex-wrap: wrap; gap: 10px; }
.face-nav-btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 16px; border-radius: 12px; cursor: pointer;
  font-size: 14px; font-weight: 600;
  background: var(--glass-bg, rgba(255,255,255,.5));
  border: 1px solid var(--glass-border); color: var(--text-soft);
  backdrop-filter: blur(10px); transition: all .2s;
}
.face-nav-btn:hover, .face-nav-btn.active {
  color: var(--nav-color, var(--brand));
  border-color: var(--nav-color, var(--brand));
  transform: translateY(-2px);
}
.face-nav-btn.active { box-shadow: 0 8px 20px -8px var(--nav-color, var(--brand)); }
.nav-icon { width: 18px; height: 18px; display: inline-flex; }
.nav-icon :deep(svg) { width: 18px; height: 18px; fill: none; stroke: currentColor; stroke-width: 2; stroke-linecap: round; stroke-linejoin: round; }
.face-nav-btn { --nav-color: var(--brand); }
.face-nav-btn:nth-child(2) { --nav-color: #22C55E; }
.face-nav-btn:nth-child(3) { --nav-color: #7C6BFF; }
.face-nav-btn:nth-child(4) { --nav-color: #06B6D4; }
.face-nav-btn:nth-child(5) { --nav-color: #F59E0B; }
.face-nav-btn:nth-child(6) { --nav-color: #EC4899; }

.tip-card {
  padding: 16px 20px; border-radius: 14px; font-size: 13px; line-height: 1.8;
  background: var(--glass-bg, rgba(255,255,255,.5));
  border: 1px solid var(--glass-border); color: var(--text-soft);
  backdrop-filter: blur(10px);
}

@media (max-width: 560px) {
  .cube-stage { width: 280px; height: 280px; }
  .cube { --half: 140px; }
  .cube-face { width: 280px; height: 280px; padding: 14px; }
  .mini-svg { height: 170px; }
  .credit-ring-wrap { width: 140px; height: 140px; }
  .front-value { font-size: 24px; }
}
</style>
