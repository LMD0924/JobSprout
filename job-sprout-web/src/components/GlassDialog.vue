<script setup>
import { nextTick, onBeforeUnmount, ref, watch } from 'vue'

const props = defineProps({
  modelValue: Boolean,
  title: { type: String, default: '详情' },
  width: { type: String, default: '640px' },
  closeOnClickModal: { type: Boolean, default: true },
})
const emit = defineEmits(['update:modelValue'])
const panel = ref(null)
let previousFocus
let previousOverflow
let opened = false
function close() { emit('update:modelValue', false) }
function keydown(event) {
  if (event.key === 'Escape') { event.stopPropagation(); close() }
  if (event.key !== 'Tab') return
  const nodes = [...panel.value.querySelectorAll('button:not(:disabled), a[href], input:not(:disabled), textarea:not(:disabled), select:not(:disabled), [tabindex="0"]')].filter(el => el.getClientRects().length)
  if (!nodes.length) { event.preventDefault(); return }
  const first = nodes[0], last = nodes.at(-1)
  if (event.shiftKey && (document.activeElement === first || document.activeElement === panel.value)) {
    event.preventDefault(); last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault(); first.focus()
  }
}
function restore() {
  if (!opened) return
  document.body.style.overflow = previousOverflow
  previousFocus?.focus?.()
  opened = false
}
watch(() => props.modelValue, async (visible) => {
  if (!visible) { restore(); return }
  previousFocus = document.activeElement
  previousOverflow = document.body.style.overflow
  document.body.style.overflow = 'hidden'
  opened = true
  await nextTick()
  panel.value?.focus()
}, { immediate: true })
onBeforeUnmount(restore)
</script>

<template>
  <Teleport to="body">
    <Transition name="glass-dialog">
      <div v-if="modelValue" class="sprout-dialog-overlay" @click.self="closeOnClickModal && close()">
        <section ref="panel" class="sprout-dialog-panel" :style="{ maxWidth: width }" role="dialog" aria-modal="true" :aria-label="title" tabindex="-1" @keydown="keydown">
          <header class="sprout-dialog-header"><h2>{{ title }}</h2><button type="button" class="sprout-dialog-close" aria-label="关闭弹窗" @click="close">×</button></header>
          <div class="sprout-dialog-body"><slot /></div>
          <footer v-if="$slots.footer" class="sprout-dialog-footer"><slot name="footer" /></footer>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>
