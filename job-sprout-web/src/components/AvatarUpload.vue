<script setup>
import { ref } from 'vue'
import { ElNotification } from 'element-plus'
import ImageUpload from './ImageUpload.vue'
import { imageUrl } from '@/api/file'
import { updateUserProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'
const user = useUserStore()
const busy = ref(false)
async function save(image) {
  busy.value = true
  try {
    // 保存完成后 API 层合并用户状态，所有导航头像立即同步。
    await updateUserProfile({ avatar: image.url })
    ElNotification.success({ title: '头像已更新' })
  } catch (e) {
    ElNotification.error({ title: '头像保存失败', message: e.message })
  } finally { busy.value = false }
}
</script>
<template>
  <div class="flex flex-wrap items-center gap-5">
    <div class="w-16 h-16 rounded-2xl overflow-hidden flex items-center justify-center text-2xl font-bold" style="background:var(--card-soft);color:var(--brand)">
      <img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="账号头像" class="w-full h-full object-cover" />
      <span v-else>{{ (user.userInfo?.nickname || user.userInfo?.username || '芽').charAt(0) }}</span>
    </div>
    <ImageUpload label="更换账号头像" :disabled="busy" @uploaded="save" />
  </div>
</template>
