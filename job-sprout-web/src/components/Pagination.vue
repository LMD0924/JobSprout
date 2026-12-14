<template>
  <div class="pagination">
    <span class="pagination-total">共 {{ total }} 条</span>
    <label class="pagination-size">
      每页
      <select :value="pageSize" @change="onSizeChange">
        <option v-for="s in sizeOptions" :key="s" :value="s">{{ s }}</option>
      </select>
      条
    </label>
    <div class="pagination-pages">
      <button class="page-btn" :disabled="page <= 1" title="上一页" @click="go(page - 1)">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m15 18-6-6 6-6" /></svg>
      </button>
      <template v-for="(item, i) in pageItems" :key="i">
        <span v-if="item === '...'" class="page-ellipsis">…</span>
        <button v-else class="page-btn" :class="{ active: item === page }" @click="go(item)">{{ item }}</button>
      </template>
      <button class="page-btn" :disabled="page >= totalPages" title="下一页" @click="go(page + 1)">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m9 18 6-6-6-6" /></svg>
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  sizeOptions: { type: Array, default: () => [10, 20, 50, 100] },
})
const emit = defineEmits(['update:page', 'update:pageSize'])

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

// 页码折叠：首尾必显，当前页附近 ±1，其余用省略号
const pageItems = computed(() => {
  const n = totalPages.value
  if (n <= 7) return Array.from({ length: n }, (_, i) => i + 1)
  const cur = Math.min(Math.max(props.page, 1), n)
  const set = new Set([1, n, cur - 1, cur, cur + 1])
  // 首部固定多显示一页，尾少一页，观感更稳
  if (cur <= 3) { set.add(2); set.add(3); set.add(4) }
  if (cur >= n - 2) { set.add(n - 1); set.add(n - 2); set.add(n - 3) }
  const pages = [...set].filter((p) => p >= 1 && p <= n).sort((a, b) => a - b)
  const out = []
  pages.forEach((p, i) => {
    if (i > 0 && p - pages[i - 1] > 1) out.push('...')
    out.push(p)
  })
  return out
})

function go(p) {
  if (p < 1 || p > totalPages.value || p === props.page) return
  emit('update:page', p)
}
function onSizeChange(e) {
  emit('update:pageSize', Number(e.target.value))
  emit('update:page', 1)
}
</script>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px 16px;
  padding: 16px 4px 4px;
  font-size: 13px;
  color: var(--text-soft);
}
.pagination-total { white-space: nowrap; }
.pagination-size { display: inline-flex; align-items: center; gap: 6px; white-space: nowrap; }
.pagination-size select {
  appearance: none;
  padding: 5px 26px 5px 10px;
  border-radius: 8px;
  border: 1px solid var(--card-border);
  background: var(--bg-deep);
  color: var(--text);
  font-size: 13px;
  cursor: pointer;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24' fill='none' stroke='%23999' stroke-width='2'%3E%3Cpath d='m6 9 6 6 6-6'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 8px center;
}
.pagination-pages { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; }
.page-btn {
  min-width: 30px;
  height: 30px;
  padding: 0 6px;
  border-radius: 8px;
  border: 1px solid transparent;
  background: var(--bg-deep);
  color: var(--text-soft);
  font-size: 13px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all .15s;
}
.page-btn svg { width: 14px; height: 14px; }
.page-btn:hover:not(:disabled):not(.active) { color: var(--brand); background: color-mix(in srgb, var(--brand) 8%, transparent); }
.page-btn.active { background: var(--brand); color: #fff; font-weight: 700; }
.page-btn:disabled { opacity: .4; cursor: not-allowed; }
.page-ellipsis { padding: 0 2px; color: var(--text-mute); }
</style>
