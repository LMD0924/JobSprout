<template>
  <div class="file-upload-wrap">
    <input
      ref="input"
      class="hidden-file-input"
      type="file"
      accept=".doc,.docx,.pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/pdf"
      @change="selectFile"
    />
    <button type="button" class="chat-icon-btn" :disabled="busy || disabled" title="发送文件（DOC / DOCX / PDF）" @click="input?.click()">
      <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
        <path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48"/>
      </svg>
    </button>
    <span v-if="busy" class="upload-progress">{{ progress }}%</span>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElNotification } from 'element-plus'
import { uploadDocument } from '@/api/file'

const props = defineProps({ disabled: Boolean })
const emit = defineEmits(['uploaded'])
const input = ref(null)
const busy = ref(false)
const progress = ref(0)

async function selectFile(event) {
  const file = event.target.files?.[0]
  event.target.value = '' // 允许同一文件失败后重新选择
  if (!file) return
  const lower = file.name.toLowerCase()
  if (!/\.(doc|docx|pdf)$/.test(lower)) {
    ElNotification.warning({ title: '文件类型不支持', message: '仅支持 DOC、DOCX、PDF 文件' })
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElNotification.warning({ title: '文件过大', message: '单个文件不能超过 5 MB' })
    return
  }
  busy.value = true
  progress.value = 0
  try {
    const result = await uploadDocument(file, (e) => {
      if (e.total) progress.value = Math.round(e.loaded * 100 / e.total)
    })
    emit('uploaded', result.data)
  } catch (e) {
    ElNotification.error({ title: '上传失败', message: e?.result?.message || e?.response?.data?.message || '网络异常，请重试' })
  } finally {
    busy.value = false
  }
}
</script>

<style scoped>
.file-upload-wrap { position: relative; display: inline-flex; }
.hidden-file-input { display: none; }
.chat-icon-btn {
  width: 36px; height: 36px; border-radius: 10px; border: none;
  display: flex; align-items: center; justify-content: center;
  color: var(--text-soft); background: transparent; cursor: pointer; transition: all .15s;
}
.chat-icon-btn:hover:not(:disabled) { background: var(--bg-deep); color: var(--brand); }
.chat-icon-btn:disabled { opacity: .45; cursor: not-allowed; }
.upload-progress {
  position: absolute; bottom: -10px; left: 50%; transform: translateX(-50%);
  font-size: 10px; color: var(--brand); white-space: nowrap;
}
</style>
