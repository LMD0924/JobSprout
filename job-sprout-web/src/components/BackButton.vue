<template>
  <transition name="back-fade">
    <button
      v-if="visible"
      class="back-button"
      title="返回上一页"
      aria-label="返回上一页"
      @click="goBack"
    >
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
        <path d="m15 18-6-6 6-6" />
      </svg>
      <span class="back-label">返回</span>
    </button>
  </transition>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

// 首页、登录页不显示返回按钮；其余内页一律显示，避免历史记录不足时按钮消失
const visible = computed(() => {
  return !['/', '/login', '/404'].includes(route.path)
})

function goBack() {
  if (window.history.length > 1) router.back()
  else router.push('/')
}
</script>

<style scoped>
.back-button {
  position: fixed;
  left: 18px;
  bottom: 22px;
  z-index: 60;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 9px 14px;
  border-radius: 999px;
  border: 1px solid var(--glass-border);
  background: var(--glass-bg-strong);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  color: var(--text-soft);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 8px 30px -8px rgba(0, 0, 0, .18);
  transition: color .2s, transform .2s, box-shadow .2s;
}
.back-button:hover {
  color: var(--brand);
  transform: translateY(-2px);
  box-shadow: 0 12px 34px -8px rgba(0, 0, 0, .24);
}
.back-button svg { width: 16px; height: 16px; }
.back-fade-enter-active, .back-fade-leave-active { transition: opacity .25s, transform .25s; }
.back-fade-enter-from, .back-fade-leave-to { opacity: 0; transform: translateY(8px); }
@media (max-width: 768px) {
  .back-button { left: 12px; bottom: 14px; padding: 8px 12px; }
  .back-label { display: none; }
}
</style>
