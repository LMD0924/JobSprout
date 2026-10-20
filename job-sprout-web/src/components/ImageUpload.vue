<template>
  <div class="inline-flex flex-col items-start gap-2">
    <input ref="input" class="hidden" type="file" accept="image/jpeg,image/png,image/gif" @change="selectFile" />
    <button type="button" class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold"
      :disabled="busy || disabled" @click="input?.click()">
      {{ busy ? `上传中 ${progress}%` : label }}
    </button>
    <span v-if="hint" class="text-xs" style="color:var(--text-mute)">JPG / PNG / GIF，最大 5 MB（GIF 保存首帧）</span>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElNotification } from 'element-plus'
import { uploadImage } from '@/api/file'

const props = defineProps({
  label: { type: String, default: '上传图片' },
  hint: { type: Boolean, default: true },
  disabled: Boolean,
  context: [String, Number],
})
const emit = defineEmits(['uploaded'])
const input = ref(null)
const busy = ref(false)
const progress = ref(0)

async function selectFile(event) {
  const context = props.context
  const file = event.target.files?.[0]
  event.target.value = '' // 同一文件失败后可以重新选择。
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/gif'].includes(file.type) || file.size > 5 * 1024 * 1024) {
    ElNotification.warning({ title: '图片不符合要求', message: '请选择不超过 5 MB 的 JPG、PNG 或 GIF 图片' })
    return
  }
  busy.value = true
  progress.value = 0
  try {
    const result = await uploadImage(file, (e) => {
      if (e.total) progress.value = Math.round(e.loaded * 100 / e.total)
    })
    emit('uploaded', result.data, context)
  } catch (e) {
    ElNotification.error({ title: '上传失败', message: e?.result?.message || e?.response?.data?.message || '网络异常，请重试' })
  } finally {
    busy.value = false
  }
}
</script>
