<template>
  <span class="typewriter">
    <span class="tw-text">{{ displayText }}</span>
    <span class="tw-cursor" :class="{ blink: showCursor }">{{ cursorChar }}</span>
  </span>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'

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
  // 光标闪烁
  setInterval(() => {
    showCursor.value = !showCursor.value
  }, 530)
})

onBeforeUnmount(() => {
  stop()
})

defineExpose({ start, stop })
</script>

<style scoped>
.typewriter {
  display: inline-flex;
  align-items: center;
}

.tw-text {
  white-space: pre-wrap;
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
