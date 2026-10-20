<template>
  <div ref="dot" class="cursor-dot app-cursor-dot"></div>
  <div ref="ring" class="cursor-ring app-cursor-ring"></div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'

const dot = ref(null)
const ring = ref(null)

let mx = 0
let my = 0
let rx = 0
let ry = 0
let rafId = null

function onMove(e) {
  mx = e.clientX
  my = e.clientY
  if (dot.value) dot.value.style.transform = `translate(${mx}px, ${my}px) translate(-50%, -50%)`
}

function animateRing() {
  rx += (mx - rx) * 0.18
  ry += (my - ry) * 0.18
  if (ring.value) ring.value.style.transform = `translate(${rx}px, ${ry}px) translate(-50%, -50%)`
  rafId = requestAnimationFrame(animateRing)
}

function bindHoverElements() {
  document.querySelectorAll('a, button, .job-card, .stack-card, input').forEach((el) => {
    el.addEventListener('mouseenter', onHoverEnter)
    el.addEventListener('mouseleave', onHoverLeave)
  })
}

function onHoverEnter() {
  ring.value?.classList.add('hover')
}

function onHoverLeave() {
  ring.value?.classList.remove('hover')
}

function unbindHoverElements() {
  document.querySelectorAll('a, button, .job-card, .stack-card, input').forEach((el) => {
    el.removeEventListener('mouseenter', onHoverEnter)
    el.removeEventListener('mouseleave', onHoverLeave)
  })
}

onMounted(() => {
  window.addEventListener('mousemove', onMove)
  rafId = requestAnimationFrame(animateRing)
  // 延迟绑定，等待子组件渲染
  setTimeout(bindHoverElements, 300)
})

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', onMove)
  cancelAnimationFrame(rafId)
  unbindHoverElements()
})
</script>
