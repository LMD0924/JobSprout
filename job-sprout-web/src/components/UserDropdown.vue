<template>
  <div class="user-dropdown-wrap relative" ref="wrapRef">
    <!-- 触发器：头像 + 用户名 -->
    <button class="trigger flex items-center gap-2 px-3 py-1.5 rounded-full card text-sm font-medium transition-all hover:scale-105" @click="toggle">
      <div class="w-7 h-7 rounded-full btn-brand flex items-center justify-center text-white text-xs font-bold">
        <img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="头像" class="w-full h-full object-cover rounded-[inherit]" />
                <span v-else>{{ avatarChar }}</span>
      </div>
      <span class="hidden sm:inline">{{ displayName }}</span>
      <svg class="w-3.5 h-3.5 transition-transform duration-300" :class="{ 'rotate-180': open }" style="color:var(--text-mute)" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
        <path d="m6 9 6 6 6-6" />
      </svg>
    </button>

    <!-- 下拉面板 -->
    <transition name="dropdown">
      <div v-if="open" class="dropdown-panel absolute right-0 top-full mt-3 w-72 rounded-3xl glass p-2 shadow-2xl" style="border:1px solid var(--card-border)">
        <!-- 用户卡片头 -->
        <div class="px-4 py-4 mb-1" style="border-bottom:1px solid var(--line)">
          <div class="flex items-center gap-3">
            <div class="w-12 h-12 rounded-2xl btn-brand flex items-center justify-center text-white font-bold text-lg">
              <img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="头像" class="w-full h-full object-cover rounded-[inherit]" />
                <span v-else>{{ avatarChar }}</span>
            </div>
            <div class="min-w-0 flex-1">
              <div class="font-bold truncate">{{ displayName }}</div>
              <div class="text-xs mt-0.5 truncate" style="color:var(--text-mute)">{{ user.userInfo?.email || '未绑定邮箱' }}</div>
            </div>
          </div>
          <div class="flex items-center gap-2 mt-3">
            <span class="px-2.5 py-0.5 rounded-full text-xs font-medium" style="background:color-mix(in srgb,var(--brand) 12%,transparent);color:var(--brand)">
              {{ roleLabel }}
            </span>
            <span class="text-xs" style="color:var(--text-mute)">注册 {{ joinDays }} 天</span>
          </div>
        </div>

        <!-- 菜单项 -->
        <button v-for="item in menuItems" :key="item.label" class="menu-item w-full flex items-center gap-3 px-4 py-3 rounded-2xl text-sm font-medium transition-all" @click="handleClick(item)">
          <div class="w-8 h-8 rounded-xl flex items-center justify-center flex-shrink-0" :style="{ background: `color-mix(in srgb,${item.color} 12%,transparent)`, color: item.color }">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="item.icon"></svg>
          </div>
          <span class="flex-1 text-left">{{ item.label }}</span>
          <svg class="w-3.5 h-3.5" style="color:var(--text-mute);opacity:.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6" /></svg>
        </button>

        <!-- 分割线 -->
        <div class="my-1" style="border-top:1px solid var(--line)"></div>

        <!-- 退出 -->
        <button class="menu-item w-full flex items-center gap-3 px-4 py-3 rounded-2xl text-sm font-medium transition-all" style="color:#ef4444" @click="handleLogout">
          <div class="w-8 h-8 rounded-xl flex items-center justify-center flex-shrink-0" style="background:color-mix(in srgb,#ef4444 12%,transparent);color:#ef4444">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><path d="m16 17 5-5-5-5" /><path d="M21 12H9" /></svg>
          </div>
          <span class="flex-1 text-left">退出登录</span>
        </button>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { imageUrl } from '@/api/file'
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const user = useUserStore()
const open = ref(false)
const wrapRef = ref(null)

const avatarChar = computed(() => {
  const name = user.userInfo?.nickname || user.userInfo?.username || '芽'
  return name.charAt(0)
})

const displayName = computed(() => {
  return user.userInfo?.nickname || user.userInfo?.username || '职芽用户'
})

const roleLabel = computed(() => {
  const role = user.userInfo?.role
  if (role === 'admin') return '管理员'
  if (role === 'company') return '企业用户'
  return '学生用户'
})

const joinDays = computed(() => {
  const created = user.userInfo?.createTime
  if (!created) return 0
  const diff = Date.now() - new Date(created).getTime()
  return Math.max(0, Math.floor(diff / (1000 * 60 * 60 * 24)))
})

const menuItems = [
  { label: '个人信息', color: '#5B4BE0', to: '/profile', icon: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>' },
  { label: '账号安全', color: '#06b6d4', to: '/profile/security', icon: '<rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>' },
  { label: '我的简历', color: '#f59e0b', to: '/resume', icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>' },
  { label: '投递记录', color: '#ec4899', to: '/applications', icon: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>' },
]

const handleClick = (item) => {
  open.value = false
  router.push(item.to)
}

const handleLogout = () => {
  open.value = false
  user.logout()
  router.push('/login')
}

const toggle = () => {
  open.value = !open.value
}

const onClickOutside = (e) => {
  if (wrapRef.value && !wrapRef.value.contains(e.target)) {
    open.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', onClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', onClickOutside)
})
</script>

<style scoped>
.trigger {
  border: 1px solid var(--glass-border);
  transition: transform .3s, box-shadow .3s;
}
.trigger:hover {
  box-shadow: 0 8px 24px -8px var(--shadow-strong);
}

.dropdown-panel {
  z-index: 100;
}

.menu-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}

/* 下拉动画 */
.dropdown-enter-active { transition: all .25s cubic-bezier(.4, 0, .2, 1); }
.dropdown-leave-active { transition: all .18s ease; }
.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(.96);
}
</style>