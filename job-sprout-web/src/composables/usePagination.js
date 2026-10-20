import { ref, computed } from 'vue'

/**
 * 分页逻辑复用
 * @param {Object} options - { defaultPageSize: 10 }
 * @returns { page, pageSize, total, totalPages, hasNext, hasPrev, setPage, setPageSize, setTotal, reset }
 */
export function usePagination(options = {}) {
  const page = ref(1)
  const pageSize = ref(options.defaultPageSize || 10)
  const total = ref(0)

  const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
  const hasNext = computed(() => page.value < totalPages.value)
  const hasPrev = computed(() => page.value > 1)

  function setPage(p) {
    page.value = Math.max(1, Math.min(p, totalPages.value))
  }

  function nextPage() {
    if (hasNext.value) page.value++
  }

  function prevPage() {
    if (hasPrev.value) page.value--
  }

  function setPageSize(size) {
    pageSize.value = size
    page.value = 1
  }

  function setTotal(n) {
    total.value = n
  }

  function reset() {
    page.value = 1
    total.value = 0
  }

  return {
    page,
    pageSize,
    total,
    totalPages,
    hasNext,
    hasPrev,
    setPage,
    nextPage,
    prevPage,
    setPageSize,
    setTotal,
    reset,
  }
}
