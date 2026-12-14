<template>
  <div class="cmc-card">
    <div class="cmc-header">
      <span class="cmc-icon" :class="type">
        <svg v-if="type === 'job-card'" class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="2" y="7" width="20" height="14" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
        <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
      </span>
      <span class="cmc-label">{{ type === 'job-card' ? '职位卡片' : '简历卡片' }}</span>
    </div>
    <div class="cmc-body">
      <div class="font-semibold truncate">{{ data.title || data.name || '卡片' }}</div>
      <div class="text-xs mt-0.5 truncate" style="color:var(--text-mute)">{{ sub }}</div>
    </div>
    <router-link v-if="type === 'job-card' && data.jobId" :to="`/jobs/${data.jobId}`" class="cmc-action">查看职位 →</router-link>
    <router-link v-else-if="type === 'resume-card'" to="/resume" class="cmc-action">查看简历 →</router-link>
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ type: String, data: { type: Object, default: () => ({}) } })
const sub = computed(() => {
  const d = props.data
  if (props.type === 'job-card') return [d.salary, d.city, d.company].filter(Boolean).join(' · ') || '点击查看职位详情'
  return [d.education, d.school].filter(Boolean).join(' · ') || '点击查看简历详情'
})
</script>

<style scoped>
.cmc-card { min-width: 200px; max-width: 260px; border-radius: 12px; overflow: hidden; border: 1px solid var(--glass-border); background: var(--glass-bg-strong, var(--card-bg, #fff)); }
.cmc-header { display: flex; align-items: center; gap: 6px; padding: 8px 12px; background: color-mix(in srgb, #7c6bff 12%, transparent); font-size: 11px; }
.cmc-label { font-weight: 700; color: var(--brand); }
.cmc-icon { display: inline-flex; color: var(--brand); }
.cmc-icon.resume { color: #22c55e; }
.cmc-body { padding: 10px 12px; font-size: 13px; color: var(--text); }
.cmc-action { display: block; padding: 8px 12px; font-size: 12px; font-weight: 600; color: var(--brand); text-decoration: none; border-top: 1px solid var(--glass-border); }
.cmc-action:hover { background: var(--bg-deep); }
</style>
