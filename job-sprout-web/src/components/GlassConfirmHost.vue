<script setup>
import GlassDialog from './GlassDialog.vue'
import { activeConfirmation as current, settleConfirmation } from '@/utils/dialog'
</script>
<template>
  <GlassDialog :model-value="!!current" :title="current?.title" width="440px" @update:model-value="settleConfirmation(false)">
    <p class="leading-7 whitespace-pre-wrap" style="color:var(--text-soft)">{{ current?.message }}</p>
    <template #footer>
      <button class="btn-ghost px-5 py-2.5 rounded-xl" @click="settleConfirmation(false)">{{ current?.options.cancelButtonText || '取消' }}</button>
      <button class="btn-brand px-5 py-2.5 rounded-xl" @click="settleConfirmation(true)">{{ current?.options.confirmButtonText || '确认' }}</button>
    </template>
  </GlassDialog>
</template>
