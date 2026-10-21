<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar" :class="{ collapsed: isCollapsed }">
      <!-- Logo -->
      <div class="sidebar-logo">
        <div class="w-9 h-9 rounded-xl flex items-center justify-center" style="background:var(--brand)">
          <svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 20V10" /><path d="M12 10c0-3 2-5 5-5 0 3-2 5-5 5z" /><path d="M12 13c0-2.5-1.8-4.5-4.5-4.5 0 2.5 1.8 4.5 4.5 4.5z" />
          </svg>
        </div>
        <div v-if="!isCollapsed" class="ml-3">
          <div class="font-bold text-sm">职芽后台</div>
          <div class="text-[10px]" style="color:var(--text-mute)">Admin Console</div>
        </div>
      </div>

      <!-- 菜单 -->
      <nav class="sidebar-nav">
        <div v-if="!isCollapsed" class="nav-group-label">概览</div>
        <router-link to="/admin/dashboard" class="sidebar-item" :class="{ active: route.path === '/admin/dashboard' }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/></svg>
          <span v-if="!isCollapsed">数据看板</span>
        </router-link>

        <div v-if="!isCollapsed" class="nav-group-label">运营管理</div>
        <router-link to="/admin/users" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/users') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
          <span v-if="!isCollapsed">用户管理</span>
          <span v-if="!isCollapsed && pendingCount.users" class="nav-badge">{{ pendingCount.users }}</span>
        </router-link>
        <router-link to="/admin/companies" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/companies') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 21h18M5 21V7l8-4v18M19 21V11l-6-4"/></svg>
          <span v-if="!isCollapsed">企业管理</span>
          <span v-if="!isCollapsed && pendingCount.companies" class="nav-badge">{{ pendingCount.companies }}</span>
        </router-link>
        <router-link to="/admin/jobs" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/jobs') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="9" x2="15" y1="13" y2="13"/><line x1="9" x2="15" y1="17" y2="17"/></svg>
          <span v-if="!isCollapsed">职位审核</span>
          <span v-if="!isCollapsed && pendingCount.jobs" class="nav-badge">{{ pendingCount.jobs }}</span>
        </router-link>

        <div v-if="!isCollapsed" class="nav-group-label">内容管理</div>
        <router-link to="/admin/applications" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/applications') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M4 4h16v16H4z"/><path d="M4 9h16M9 4v16"/></svg>
          <span v-if="!isCollapsed">投递管理</span>
        </router-link>
        <router-link to="/admin/interviews" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/interviews') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/><path d="M8 9h8M8 13h4"/></svg>
          <span v-if="!isCollapsed">面经审核</span>
          <span v-if="!isCollapsed && pendingCount.interviews" class="nav-badge">{{ pendingCount.interviews }}</span>
        </router-link>
        <router-link to="/admin/chat" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/chat') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 12c0-3.9 4-7 9-7s9 3.1 9 7-4 7-9 7c-1.4 0-2.7-.2-3.9-.7L3 21l1.3-3.6C3.5 16.2 3 14.2 3 12z"/></svg>
          <span v-if="!isCollapsed">聊天监控</span>
        </router-link>

        <div v-if="!isCollapsed" class="nav-group-label">系统</div>
        <router-link to="/admin/notifications" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/notifications') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9"/><path d="M10.3 21a1.94 1.94 0 0 0 3.4 0"/></svg>
          <span v-if="!isCollapsed">消息通知</span>
        </router-link>
        <router-link to="/admin/settings" class="sidebar-item" :class="{ active: route.path.startsWith('/admin/settings') }">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"/><circle cx="12" cy="12" r="3"/></svg>
          <span v-if="!isCollapsed">系统配置</span>
        </router-link>
      </nav>

      <!-- 底部：折叠按钮 -->
      <button class="sidebar-collapse-btn" @click="isCollapsed = !isCollapsed">
        <svg class="w-4 h-4 transition-transform" :class="{ 'rotate-180': isCollapsed }" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
        <span v-if="!isCollapsed">收起</span>
      </button>
    </aside>

    <!-- 右侧主区 -->
    <div class="admin-main">
      <!-- 顶栏 -->
      <header class="admin-topbar">
        <div class="flex items-center gap-3">
          <button class="topbar-icon-btn" @click="isCollapsed = !isCollapsed">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 12h18M3 6h18M3 18h18"/></svg>
          </button>
          <!-- 面包屑 -->
          <div class="breadcrumb">
            <span>后台管理</span>
            <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
            <span class="font-semibold">{{ currentMenuLabel }}</span>
          </div>
        </div>

        <div class="flex items-center gap-3">
          <ThemeToggle />
          <router-link to="/home" class="topbar-icon-btn" title="返回前台">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
          </router-link>
          <div class="admin-user">
            <div class="admin-avatar"><img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="头像" class="w-full h-full object-cover rounded-[inherit]" /><span v-else>{{ (user.userInfo?.username || 'A').charAt(0) }}</span></div>
            <div v-if="!isCollapsed" class="hidden md:block">
              <div class="text-sm font-semibold">{{ user.userInfo?.username || '管理员' }}</div>
              <div class="text-[10px]" style="color:var(--text-mute)">超级管理员</div>
            </div>
          </div>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="admin-content">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup>
import { imageUrl } from '@/api/file'
import { ref, computed } from 'vue'
import { useRoute, RouterView, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import ThemeToggle from '@/components/ThemeToggle.vue'

const route = useRoute()
const router = useRouter()
const user = useUserStore()
const isCollapsed = ref(false)

const pendingCount = ref({
  users: 0,
  companies: 3,
  jobs: 5,
  interviews: 2,
})

const menuItems = [
  { path: '/admin/dashboard', label: '数据看板' },
  { path: '/admin/users', label: '用户管理' },
  { path: '/admin/companies', label: '企业管理' },
  { path: '/admin/jobs', label: '职位审核' },
  { path: '/admin/applications', label: '投递管理' },
  { path: '/admin/interviews', label: '面经审核' },
  { path: '/admin/chat', label: '聊天监控' },
  { path: '/admin/notifications', label: '消息通知' },
  { path: '/admin/settings', label: '系统配置' },
]

const currentMenuLabel = computed(() => {
  const m = menuItems.find(m => route.path.startsWith(m.path))
  return m ? m.label : ''
})
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg);
}

/* =================== 侧边栏 =================== */
.admin-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 240px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border-right: 1px solid var(--glass-border);
  display: flex;
  flex-direction: column;
  z-index: 50;
  transition: width .3s cubic-bezier(.16, 1, .3, 1);
}
html.dark .admin-sidebar {
  background: rgba(10, 10, 15, .85);
  border-color: rgba(124, 107, 255, .12);
}
.admin-sidebar.collapsed {
  width: 68px;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  padding: 20px 18px;
  border-bottom: 1px solid var(--line);
  height: 68px;
  flex-shrink: 0;
}

.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 12px 10px;
}
.sidebar-nav::-webkit-scrollbar { width: 4px; }
.sidebar-nav::-webkit-scrollbar-thumb { background: var(--card-border); border-radius: 2px; }

.nav-group-label {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: .05em;
  color: var(--text-mute);
  padding: 16px 14px 6px;
}

.sidebar-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  margin-bottom: 2px;
}
.sidebar-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}
.sidebar-item.active {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
  font-weight: 600;
}
.sidebar-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 60%;
  border-radius: 2px;
  background: var(--brand);
}
.sidebar-item { position: relative; }

.nav-badge {
  margin-left: auto;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sidebar-collapse-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  margin: 8px 10px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-mute);
  cursor: pointer;
  transition: all .15s;
  border-top: 1px solid var(--line);
}
.sidebar-collapse-btn:hover {
  background: var(--bg-deep);
  color: var(--text);
}

/* =================== 主区 =================== */
.admin-main {
  flex: 1;
  margin-left: 240px;
  transition: margin-left .3s cubic-bezier(.16, 1, .3, 1);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}
.admin-sidebar.collapsed + .admin-main,
.admin-sidebar.collapsed ~ .admin-main {
  margin-left: 68px;
}

/* 顶栏 */
.admin-topbar {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 24px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid var(--glass-border);
}
html.dark .admin-topbar {
  background: rgba(10, 10, 15, .8);
  border-color: rgba(124, 107, 255, .1);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--text-mute);
}

.topbar-icon-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.topbar-icon-btn:hover {
  background: var(--bg-deep);
  color: var(--brand);
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 12px 4px 4px;
  border-radius: 999px;
  background: var(--bg-deep);
}
.admin-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--brand);
  color: #fff;
  font-weight: bold;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}
html.dark .admin-avatar { background: var(--accent); }

/* 内容区 */
.admin-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* 响应式：小屏自动折叠 */
@media (max-width: 768px) {
  .admin-sidebar { width: 68px; }
  .admin-sidebar .sidebar-logo > div,
  .admin-sidebar span,
  .admin-sidebar .nav-group-label { display: none; }
  .admin-main { margin-left: 68px; }
}
</style>
