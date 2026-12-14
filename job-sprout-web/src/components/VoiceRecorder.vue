<template>
  <div class="vr-wrap">
    <button type="button" class="chat-icon-btn" :class="{ recording: recording }" :disabled="disabled || busy"
            :title="recording ? '点击结束录音' : '发送语音消息'" @click="toggle">
      <svg v-if="!recording" class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
        <rect x="9" y="2" width="6" height="12" rx="3"/><path d="M5 10a7 7 0 0 0 14 0M12 17v5M8 22h8"/>
      </svg>
      <svg v-else class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><rect x="6" y="6" width="12" height="12" rx="2"/></svg>
    </button>
    <div v-if="recording" class="vr-indicator">
      <span class="vr-dot"></span> 录音中 {{ fmtDuration(duration) }} · 点击方块发送
    </div>
  </div>
</template>

<script setup>
import { ref, onBeforeUnmount } from 'vue'
import { ElNotification } from 'element-plus'
import { uploadAudio } from '@/api/boost'

const props = defineProps({ disabled: Boolean })
const emit = defineEmits(['uploaded'])
const recording = ref(false)
const busy = ref(false)
const duration = ref(0)
let recorder = null
let stream = null
let chunks = []
let timer = null

async function toggle() {
  if (recording.value) { stop(); return }
  if (!navigator.mediaDevices?.getUserMedia || typeof MediaRecorder === 'undefined') {
    ElNotification.warning({ title: '不支持录音', message: '当前浏览器不支持语音录制' })
    return
  }
  try {
    stream = await navigator.mediaDevices.getUserMedia({ audio: true })
  } catch {
    ElNotification.warning({ title: '无法录音', message: '请允许浏览器使用麦克风' })
    return
  }
  chunks = []
  const candidates = ['audio/webm;codecs=opus', 'audio/webm', 'audio/mp4', 'audio/ogg']
  const mimeType = candidates.find((t) => MediaRecorder.isTypeSupported?.(t)) || ''
  recorder = new MediaRecorder(stream, mimeType ? { mimeType } : undefined)
  recorder.ondataavailable = (e) => { if (e.data.size) chunks.push(e.data) }
  recorder.onstop = send
  recorder.start()
  duration.value = 0
  recording.value = true
  timer = setInterval(() => { duration.value++; if (duration.value >= 120) stop() }, 1000)
}

function stop() {
  if (recorder && recorder.state !== 'inactive') recorder.stop()
  if (timer) { clearInterval(timer); timer = null }
  if (stream) { stream.getTracks().forEach((t) => t.stop()); stream = null }
  recording.value = false
}

async function send() {
  if (!chunks.length) return
  busy.value = true
  const mimeType = recorder?.mimeType || 'audio/webm'
  const blob = new Blob(chunks, { type: mimeType })
  const dur = duration.value
  try {
    const result = await uploadAudio(blob, dur)
    emit('uploaded', result.data)
  } catch (e) {
    ElNotification.error({ title: '语音发送失败', message: e?.result?.message || '请重试' })
  } finally {
    busy.value = false
    chunks = []
  }
}

function fmtDuration(sec) { return `${String(Math.floor(sec / 60)).padStart(2, '0')}:${String(sec % 60).padStart(2, '0')}` }
onBeforeUnmount(() => { if (timer) clearInterval(timer); if (stream) stream.getTracks().forEach((t) => t.stop()) })
</script>

<style scoped>
.vr-wrap { position: relative; display: inline-flex; }
.chat-icon-btn {
  width: 36px; height: 36px; border-radius: 10px; border: none;
  display: flex; align-items: center; justify-content: center;
  color: var(--text-soft); background: transparent; cursor: pointer; transition: all .15s;
}
.chat-icon-btn:hover:not(:disabled) { background: var(--bg-deep); color: var(--brand); }
.chat-icon-btn.recording { color: #ef4444; background: color-mix(in srgb, #ef4444 12%, transparent); animation: vr-pulse 1s infinite; }
.chat-icon-btn:disabled { opacity: .45; cursor: not-allowed; }
@keyframes vr-pulse { 0%,100% { opacity: 1 } 50% { opacity: .55 } }
.vr-indicator {
  position: absolute; bottom: calc(100% + 8px); left: 0;
  white-space: nowrap; font-size: 11px; padding: 6px 10px; border-radius: 8px;
  background: color-mix(in srgb, #ef4444 15%, var(--glass-bg-strong, #222));
  border: 1px solid color-mix(in srgb, #ef4444 35%, transparent); color: #ef4444; z-index: 20;
}
.vr-dot { display: inline-block; width: 7px; height: 7px; border-radius: 50%; background: #ef4444; margin-right: 4px; animation: vr-pulse 1s infinite; }
</style>
