<template>
  <span class="typewriter">
    <!-- 隐藏占位层：用最长的一句撑出固定高度，打字过程中行数变化不再推动页面 -->
    <span class="tw-sizer" aria-hidden="true">{{ longestText }}</span>
    <!-- 可见层：绝对定位覆盖在占位层之上 -->
    <span class="tw-visible"><span class="tw-text">{{ displayText }}</span><span class="tw-cursor" :class="{ blink: showCursor }">{{ cursorChar }}</span></span>
  </span>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'

const props = defineProps({
  // 要循环打字的文本数组
  texts: {
    type: Array,
    default: () => ['Hello, World!'],
  },
  // 打字速度(ms/字)
  typeSpeed: {
    type: Number,
    default: 90,
  },
  // 删除速度(ms/字)
  deleteSpeed: {
    type: Number,
    default: 45,
  },
  // 打完整句后的停留时间(ms)
  pauseTime: {
    type: Number,
    default: 1500,
  },
  // 光标字符
  cursorChar: {
    type: String,
    default: '|',
  },
  // 是否循环
  loop: {
    type: Boolean,
    default: true,
  },
  // 是否开始时立即播放
  autoplay: {
    type: Boolean,
    default: true,
  },
})

const emit = defineEmits(['finish'])

const displayText = ref('')
const showCursor = ref(true)

// 按视觉宽度挑出最长的一句（中文算全宽、ASCII 算半宽），作为隐藏占位内容，
// 让容器高度恒定，避免打字过程中因行数变化导致下方内容上下抖动。
const longestText = computed(() => {
  const width = (s) => [...String(s || '')].reduce((n, ch) => n + (ch.charCodeAt(0) > 255 ? 1 : 0.55), 0)
  return props.texts.reduce((best, t) => (width(t) > width(best) ? t : best), '')
})

let cursorTimer = null
let textIndex = 0
let charIndex = 0
let isDeleting = false
let timer = null

function tick() {
  const current = props.texts[textIndex] || ''
  if (!current) return

  if (!isDeleting) {
    // 打字
    charIndex++
    displayText.value = current.slice(0, charIndex)
    if (charIndex >= current.length) {
      // 打完了
      if (!props.loop && textIndex === props.texts.length - 1) {
        emit('finish')
        return
      }
      isDeleting = true
      timer = setTimeout(tick, props.pauseTime)
      return
    }
    timer = setTimeout(tick, props.typeSpeed)
  } else {
    // 删除
    charIndex--
    displayText.value = current.slice(0, charIndex)
    if (charIndex <= 0) {
      isDeleting = false
      textIndex = (textIndex + 1) % props.texts.length
      timer = setTimeout(tick, props.typeSpeed)
      return
    }
    timer = setTimeout(tick, props.deleteSpeed)
  }
}

function start() {
  stop()
  textIndex = 0
  charIndex = 0
  isDeleting = false
  displayText.value = ''
  timer = setTimeout(tick, props.typeSpeed)
}

function stop() {
  if (timer) {
    clearTimeout(timer)
    timer = null
  }
}

watch(() => props.texts, () => {
  start()
}, { deep: true })

onMounted(() => {
  if (props.autoplay) start()
  // 光标闪烁（仅切换透明度，不触发布局变化）
  cursorTimer = setInterval(() => {
    showCursor.value = !showCursor.value
  }, 530)
})

onBeforeUnmount(() => {
  stop()
  if (cursorTimer) {
    clearInterval(cursorTimer)
    cursorTimer = null
  }
})

defineExpose({ start, stop })
</script>

<style scoped>
.typewriter {
  display: block;
  position: relative;
  min-height: 1em;
}

/* 占位层参与布局撑高，但不可见；换行规则与可见层保持一致 */
.tw-sizer {
  visibility: hidden;
  white-space: pre-wrap;
  overflow-wrap: break-word;
}

.tw-visible {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
}

.tw-text {
  white-space: pre-wrap;
  overflow-wrap: break-word;
}

.tw-cursor {
  display: inline-block;
  margin-left: 2px;
  font-weight: 300;
  color: var(--brand, #5B4BE0);
  transition: opacity .15s;
}
.tw-cursor.blink {
  opacity: 0;
}
</style>
