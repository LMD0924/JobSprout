<template>
  <div ref="chartRef" class="echart-container"></div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

defineOptions({ name: 'EChart' })

const props = defineProps({
  option: {
    type: Object,
    required: true,
  },
  width: {
    type: String,
    default: '100%',
  },
  height: {
    type: String,
    default: '300px',
  },
})

const chartRef = ref(null)
let chartInstance = null
let resizeObserver = null
let mutationObserver = null

function isDarkTheme() {
  return document.documentElement.classList.contains('dark')
}

function getTheme() {
  return isDarkTheme() ? 'dark' : undefined
}

function initChart() {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value, getTheme())
  chartInstance.setOption(props.option)
}

function setOption() {
  if (chartInstance) {
    chartInstance.setOption(props.option, true)
  }
}

function handleResize() {
  if (chartInstance) {
    chartInstance.resize()
  }
}

function applyTheme() {
  if (!chartRef.value) return
  // Re-create chart instance with the new theme
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  chartInstance = echarts.init(chartRef.value, getTheme())
  chartInstance.setOption(props.option)
}

watch(
  () => props.option,
  () => {
    setOption()
  },
  { deep: true },
)

onMounted(() => {
  nextTick(() => {
    initChart()

    // ResizeObserver for container size changes
    if (typeof ResizeObserver !== 'undefined' && chartRef.value) {
      resizeObserver = new ResizeObserver(() => {
        handleResize()
      })
      resizeObserver.observe(chartRef.value)
    }

    // Window resize event
    window.addEventListener('resize', handleResize)

    // MutationObserver to watch for theme (.dark class) changes on html element
    if (typeof MutationObserver !== 'undefined') {
      mutationObserver = new MutationObserver((mutations) => {
        for (const mutation of mutations) {
          if (mutation.type === 'attributes' && mutation.attributeName === 'class') {
            applyTheme()
            break
          }
        }
      })
      mutationObserver.observe(document.documentElement, {
        attributes: true,
        attributeFilter: ['class'],
      })
    }
  })
})

onBeforeUnmount(() => {
  if (resizeObserver) {
    resizeObserver.disconnect()
    resizeObserver = null
  }
  if (mutationObserver) {
    mutationObserver.disconnect()
    mutationObserver = null
  }
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<style scoped>
.echart-container {
  width: v-bind('width');
  height: v-bind('height');
}
</style>
