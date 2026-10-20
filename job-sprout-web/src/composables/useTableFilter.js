import { ref, computed, watch } from 'vue'

/**
 * 表格筛选逻辑复用
 * @param {Array} data - 原始数据数组
 * @param {Object} filterDefs - 字段定义 { field: { type: 'text'|'select'|'date', options?: [] } }
 * @returns { filters, filteredData, clearFilters, hasActiveFilters }
 */
export function useTableFilter(data, filterDefs = {}) {
  const filters = ref({})

  // 初始化筛选字段
  for (const key of Object.keys(filterDefs)) {
    filters.value[key] = ''
  }

  const filteredData = computed(() => {
    if (!data.value) return []
    return data.value.filter((item) => {
      return Object.entries(filters.value).every(([key, val]) => {
        if (!val) return true
        const def = filterDefs[key]
        if (!def) return true

        const itemVal = item[key]

        if (def.type === 'text') {
          return String(itemVal || '').toLowerCase().includes(String(val).toLowerCase())
        }
        if (def.type === 'select') {
          return itemVal === val
        }
        if (def.type === 'date') {
          const d = new Date(itemVal)
          const target = new Date(val)
          return d.toDateString() === target.toDateString()
        }
        return true
      })
    })
  })

  const hasActiveFilters = computed(() =>
    Object.values(filters.value).some((v) => v !== '' && v != null),
  )

  function clearFilters() {
    for (const key of Object.keys(filterDefs)) {
      filters.value[key] = ''
    }
  }

  return {
    filters,
    filteredData,
    hasActiveFilters,
    clearFilters,
  }
}
