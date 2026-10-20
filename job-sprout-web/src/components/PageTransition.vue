<template>
  <transition name="loader-fade">
    <div v-if="loading" class="loader-stage">
      <!-- 3D 透视舞台 -->
      <div class="loader-3d-stage">
        <!-- 环绕轨道粒子 -->
        <div class="orbit orbit-1">
          <span class="orbit-dot"></span>
        </div>
        <div class="orbit orbit-2">
          <span class="orbit-dot"></span>
        </div>
        <div class="orbit orbit-3">
          <span class="orbit-dot"></span>
        </div>

        <!-- 中心 3D 立方体 -->
        <div class="cube" :class="{ spinning: !closing }">
          <div class="cube-face cube-front"></div>
          <div class="cube-face cube-back"></div>
          <div class="cube-face cube-right"></div>
          <div class="cube-face cube-left"></div>
          <div class="cube-face cube-top"></div>
          <div class="cube-face cube-bottom"></div>
        </div>

        <!-- 倒影 -->
        <div class="cube-reflection"></div>
      </div>

      <!-- 文字 -->
      <div class="loader-text-wrap">
        <div class="loader-text" :class="{ out: closing }">
          <span v-for="(ch, i) in text" :key="i" :style="{ animationDelay: i * 0.08 + 's' }" class="loader-char">{{ ch }}</span>
        </div>
        <div class="loader-sub">{{ subText }}</div>
      </div>

      <!-- 进度条 -->
      <div class="loader-progress-wrap" :class="{ out: closing }">
        <div class="loader-progress">
          <div class="loader-progress-bar" :style="{ width: progress + '%' }"></div>
        </div>
        <div class="loader-progress-text">{{ progress }}%</div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { watch } from 'vue'
import { useRoute } from 'vue-router'

const loading = ref(false)
const closing = ref(false)
const progress = ref(0)
const text = '职芽'
const subText = ref('加载中...')
let progressTimer = null
let closeTimer = null

const route = useRoute()

function startLoad() {
  // 重置状态
  closing.value = false
  loading.value = true
  progress.value = 0
  subText.value = '加载中...'

  // 进度递增
  clearInterval(progressTimer)
  progressTimer = setInterval(() => {
    if (progress.value < 90) {
      progress.value += Math.random() * 18 + 6
      if (progress.value > 90) progress.value = 90
    }
  }, 120)

  // 完成加载
  clearTimeout(closeTimer)
  closeTimer = setTimeout(finishLoad, 1400)
}

function finishLoad() {
  // 快速冲到 100%
  clearInterval(progressTimer)
  progress.value = 100
  subText.value = '完成'

  // 开始退出动画
  setTimeout(() => {
    closing.value = true
    setTimeout(() => {
      loading.value = false
    }, 700)
  }, 200)
}

// 路由变化时触发加载
watch(() => route.fullPath, () => {
  startLoad()
})

onMounted(() => {
  // 首次进入也触发
  startLoad()
})

onBeforeUnmount(() => {
  clearInterval(progressTimer)
  clearTimeout(closeTimer)
})
</script>

<style scoped>
/* =================== 加载舞台 =================== */
.loader-stage {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 48px;
  background:
    radial-gradient(ellipse 70% 50% at 50% 40%, color-mix(in srgb, var(--brand) 10%, var(--bg)) 0%, var(--bg) 70%);
  overflow: hidden;
}
html.dark .loader-stage {
  background:
    radial-gradient(ellipse 70% 50% at 50% 40%, rgba(124, 107, 255, .12) 0%, #000 70%);
}

/* =================== 3D 舞台 =================== */
.loader-3d-stage {
  position: relative;
  width: 200px;
  height: 200px;
  perspective: 1000px;
  perspective-origin: 50% 40%;
  transform-style: preserve-3d;
}

/* 立方体容器 */
.cube {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 80px;
  height: 80px;
  margin: -40px 0 0 -40px;
  transform-style: preserve-3d;
  transform: rotateX(-20deg) rotateY(0deg);
}
.cube.spinning {
  animation: cubeSpin 3s cubic-bezier(.16, 1, .3, 1) infinite;
}
.cube.spinning.out {
  animation: cubeExit .6s cubic-bezier(.16, 1, .3, 1) forwards;
}

@keyframes cubeSpin {
  0% { transform: rotateX(-20deg) rotateY(0deg); }
  100% { transform: rotateX(-20deg) rotateY(360deg); }
}

@keyframes cubeExit {
  0% { transform: rotateX(-20deg) rotateY(0deg) scale(1); opacity: 1; }
  100% {
    transform: rotateX(-80deg) rotateY(540deg) translateZ(200px) scale(0.2);
    opacity: 0;
  }
}

/* 立方体六个面 */
.cube-face {
  position: absolute;
  width: 80px;
  height: 80px;
  border-radius: 14px;
  background:
    linear-gradient(135deg, color-mix(in srgb, var(--brand) 22%, transparent), color-mix(in srgb, var(--accent) 18%, transparent));
  backdrop-filter: blur(8px) saturate(180%);
  -webkit-backdrop-filter: blur(8px) saturate(180%);
  border: 1px solid color-mix(in srgb, var(--brand) 40%, transparent);
  box-shadow:
    inset 0 1px 0 color-mix(in srgb, #fff 35%, transparent),
    0 0 24px color-mix(in srgb, var(--brand) 30%, transparent);
}
html.dark .cube-face {
  background:
    linear-gradient(135deg, rgba(124, 107, 255, .28), rgba(167, 139, 250, .2));
  border: 1px solid rgba(124, 107, 255, .45);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, .12),
    0 0 30px rgba(124, 107, 255, .55);
}

.cube-front  { transform: translateZ(40px); }
.cube-back   { transform: rotateY(180deg) translateZ(40px); }
.cube-right  { transform: rotateY(90deg) translateZ(40px); }
.cube-left   { transform: rotateY(-90deg) translateZ(40px); }
.cube-top    { transform: rotateX(90deg) translateZ(40px); }
.cube-bottom { transform: rotateX(-90deg) translateZ(40px); }

/* 倒影 */
.cube-reflection {
  position: absolute;
  bottom: 24px;
  left: 50%;
  width: 100px;
  height: 14px;
  margin-left: -50px;
  border-radius: 50%;
  background: radial-gradient(ellipse at center, color-mix(in srgb, var(--brand) 35%, transparent), transparent 70%);
  filter: blur(6px);
  animation: reflectionPulse 2s ease-in-out infinite;
}
@keyframes reflectionPulse {
  0%, 100% { opacity: .6; transform: scale(1); }
  50% { opacity: .9; transform: scale(1.15); }
}

/* =================== 轨道粒子 =================== */
.orbit {
  position: absolute;
  top: 50%;
  left: 50%;
  border-radius: 50%;
  border: 1px solid color-mix(in srgb, var(--brand) 12%, transparent);
  transform-style: preserve-3d;
}
html.dark .orbit {
  border-color: rgba(124, 107, 255, .15);
}

.orbit-1 {
  width: 130px;
  height: 130px;
  margin: -65px 0 0 -65px;
  transform: rotateX(70deg) rotateY(0deg);
  animation: orbitSpin1 4s linear infinite;
}
.orbit-2 {
  width: 170px;
  height: 170px;
  margin: -85px 0 0 -85px;
  transform: rotateX(70deg) rotateY(60deg);
  animation: orbitSpin2 5s linear infinite;
}
.orbit-3 {
  width: 210px;
  height: 210px;
  margin: -105px 0 0 -105px;
  transform: rotateX(70deg) rotateY(-60deg);
  animation: orbitSpin3 6s linear infinite;
}

@keyframes orbitSpin1 {
  from { transform: rotateX(70deg) rotateY(0deg); }
  to { transform: rotateX(70deg) rotateY(360deg); }
}
@keyframes orbitSpin2 {
  from { transform: rotateX(70deg) rotateY(60deg); }
  to { transform: rotateX(70deg) rotateY(420deg); }
}
@keyframes orbitSpin3 {
  from { transform: rotateX(70deg) rotateY(-60deg); }
  to { transform: rotateX(70deg) rotateY(300deg); }
}

.orbit-dot {
  position: absolute;
  top: -4px;
  left: 50%;
  width: 8px;
  height: 8px;
  margin-left: -4px;
  border-radius: 50%;
  background: var(--brand);
  box-shadow: 0 0 12px var(--brand), 0 0 24px color-mix(in srgb, var(--brand) 50%, transparent);
}
html.dark .orbit-dot {
  background: var(--accent);
  box-shadow: 0 0 14px var(--accent), 0 0 28px rgba(124, 107, 255, .6);
}
.orbit-2 .orbit-dot {
  background: var(--accent);
  box-shadow: 0 0 12px var(--accent), 0 0 24px color-mix(in srgb, var(--accent) 50%, transparent);
}
.orbit-3 .orbit-dot {
  background: var(--accent-2);
  box-shadow: 0 0 12px var(--accent-2), 0 0 24px color-mix(in srgb, var(--accent-2) 50%, transparent);
}

/* =================== 文字 =================== */
.loader-text-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}
.loader-text {
  font-size: 32px;
  font-weight: 900;
  letter-spacing: 4px;
  color: var(--text);
}
.loader-text.out {
  animation: textExit .5s cubic-bezier(.16, 1, .3, 1) forwards;
}
@keyframes textExit {
  to { opacity: 0; transform: translateY(-12px); }
}

.loader-char {
  display: inline-block;
  background: linear-gradient(120deg, var(--brand-2), var(--brand), var(--accent), var(--accent-2));
  background-size: 300% 300%;
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation:
    charFloat 2s ease-in-out infinite,
    gradMove 6s ease infinite;
  opacity: 0;
}
@keyframes charFloat {
  0%, 100% { opacity: 1; transform: translateY(0); }
  50% { opacity: .8; transform: translateY(-4px); }
}
@keyframes gradMove {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.loader-sub {
  font-size: 13px;
  color: var(--text-mute);
  letter-spacing: 1px;
}

/* =================== 进度条 =================== */
.loader-progress-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
  transition: opacity .3s;
}
.loader-progress-wrap.out {
  opacity: 0;
  transform: translateY(8px);
}
.loader-progress {
  width: 240px;
  height: 4px;
  border-radius: 2px;
  background: color-mix(in srgb, var(--text-mute) 20%, transparent);
  overflow: hidden;
}
.loader-progress-bar {
  height: 100%;
  border-radius: 2px;
  background: linear-gradient(90deg, var(--brand), var(--accent));
  box-shadow: 0 0 10px color-mix(in srgb, var(--brand) 60%, transparent);
  transition: width .15s ease;
}
.loader-progress-text {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-soft);
  font-variant-numeric: tabular-nums;
  min-width: 34px;
}

/* =================== 整体淡出 =================== */
.loader-fade-leave-active {
  transition: opacity .4s ease;
}
.loader-fade-leave-to {
  opacity: 0;
}
</style>
