<template>
  <nav
    id="nav"
    class="fixed left-1/2 -translate-x-1/2 z-50"
    :class="{ 'nav-scrolled': scrolled }"
  >
    <div class="nav-inner max-w-[1400px] mx-auto px-6 md:px-8 flex items-center justify-between h-20">
      <!-- Logo -->
      <router-link to="/" class="flex items-center gap-2.5 group flex-shrink-0">
        <div class="w-10 h-10 rounded-2xl btn-brand flex items-center justify-center">
          <img v-if="siteLogo" :src="imageUrl(siteLogo)" alt="平台 Logo" class="w-full h-full object-contain rounded-2xl" />
          <svg v-else class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 20V10" /><path d="M12 10c0-3 2-5 5-5 0 3-2 5-5 5z" /><path d="M12 13c0-2.5-1.8-4.5-4.5-4.5 0 2.5 1.8 4.5 4.5 4.5z" />
          </svg>
        </div>
        <span class="text-xl font-bold tracking-tight hidden sm:inline">职芽<span style="color:var(--brand)">.</span></span>
      </router-link>

      <!-- Desktop Nav links -->
      <div class="nav-links-scroll hidden md:flex items-center text-sm font-medium">
        <template v-for="item in activeLinks" :key="item.label">
          <router-link v-if="item.to" :to="item.to" class="nav-link" :class="{ active: isLinkActive(item) }">{{ item.label }}</router-link>
          <a v-else :href="item.href || '#'" class="nav-link" :class="{ active: isLinkActive(item) }">{{ item.label }}</a>
        </template>
      </div>

      <!-- Actions -->
      <div class="flex items-center gap-3 flex-shrink-0">
        <!-- 消息角标 -->
        <router-link v-if="showUserInfo && messageTarget" :to="messageTarget" class="relative theme-toggle" :title="messageLabel">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" /><path d="M13.73 21a2 2 0 0 1-3.46 0" />
          </svg>
          <span v-if="unreadCount > 0" class="msg-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
        </router-link>

        <GlobalSearch v-if="showUserInfo" />

        <ThemeToggle />

        <!-- 已登录：头像 + 下拉菜单 -->
        <template v-if="showUserInfo">
          <div class="user-dropdown-wrap" ref="dropdownRef">
            <button class="flex items-center gap-2 px-3 py-1.5 rounded-full card text-sm font-medium transition hover:shadow-lg" @click.stop="dropdownOpen = !dropdownOpen; mobileMenuOpen = false">
              <div class="w-7 h-7 rounded-full btn-brand flex items-center justify-center text-white text-xs font-bold">
                <img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="头像" class="w-full h-full object-cover rounded-[inherit]" />
                <span v-else>{{ avatarChar }}</span>
              </div>
              <span class="hidden sm:inline">{{ displayName }}</span>
              <svg class="w-3.5 h-3.5 transition-transform" :class="{ 'rotate-180': dropdownOpen }" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m6 9 6 6 6-6"/></svg>
            </button>

            <transition name="dropdown">
              <div v-if="dropdownOpen" class="user-dropdown glass">
                <div class="dropdown-header">
                  <div class="w-12 h-12 rounded-2xl btn-brand flex items-center justify-center text-white font-bold text-lg">
                    <img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="头像" class="w-full h-full object-cover rounded-[inherit]" />
                <span v-else>{{ avatarChar }}</span>
                  </div>
                  <div class="min-w-0">
                    <div class="font-bold truncate">{{ displayName }}</div>
                    <div class="text-xs mt-0.5 truncate" style="color:var(--text-mute)">{{ user.userInfo?.email || '未设置邮箱' }}</div>
                  </div>
                </div>

                <div class="dropdown-divider"></div>

                <!-- 企业用户显示企业工作台入口 -->
                <router-link v-if="currentSection === 'company'" to="/company/dashboard" class="dropdown-item dropdown-admin" @click="dropdownOpen = false">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 21h18M5 21V7l8-4v18M19 21V11l-6-4"/></svg>
                  <span>企业工作台</span>
                  <svg class="w-3 h-3 ml-auto" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
                </router-link>
                <div v-if="currentSection === 'company'" class="dropdown-divider"></div>

                <router-link v-if="currentSection === 'student'" to="/profile" class="dropdown-item" @click="dropdownOpen = false">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                  <span>个人信息</span>
                </router-link>
                <router-link v-if="currentSection === 'company'" to="/company/profile" class="dropdown-item" @click="dropdownOpen = false">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                  <span>企业资料</span>
                </router-link>
                <router-link v-if="currentSection === 'student'" to="/profile/security" class="dropdown-item" @click="dropdownOpen = false">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                  <span>账号安全</span>
                </router-link>

                <div class="dropdown-divider"></div>

                <button class="dropdown-item dropdown-danger" @click="handleLogout">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" x2="9" y1="12" y2="12"/></svg>
                  <span>退出登录</span>
                </button>
              </div>
            </transition>
          </div>
        </template>

        <!-- 未登录：显示登录 + 主按钮 -->
        <template v-else>
          <router-link v-if="showSecondary" :to="secondaryTo" class="nav-link text-sm font-medium px-3 hidden sm:inline">{{ secondaryText }}</router-link>
          <router-link :to="actionTo" class="magnetic px-5 py-2.5 rounded-full text-sm font-semibold btn-brand">{{ actionText }}</router-link>
        </template>

        <!-- 移动端汉堡按钮 + 菜单（相对图标定位） -->
        <div class="mobile-menu-wrap md:hidden" ref="mobileMenuRef">
          <button class="hamburger-btn" @click.stop="toggleMobileMenu" aria-label="菜单" :aria-expanded="mobileMenuOpen">
            <svg v-if="!mobileMenuOpen" class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 12h18M3 6h18M3 18h18"/></svg>
            <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12"/></svg>
          </button>

          <transition name="dropdown">
            <div v-if="mobileMenuOpen" class="mobile-menu glass">
              <router-link v-for="item in activeLinks" :key="item.label" :to="item.to || '#'" class="mobile-menu-item" :class="{ active: isLinkActive(item) }" @click="mobileMenuOpen = false">
                {{ item.label }}
              </router-link>
              <div class="dropdown-divider"></div>
              <router-link :to="actionTo" class="mobile-menu-item mobile-menu-cta" @click="mobileMenuOpen = false">{{ actionText }}</router-link>
            </div>
          </transition>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { getBranding } from '@/api/admin'
import { imageUrl } from '@/api/file'
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import ThemeToggle from './ThemeToggle.vue'
import GlobalSearch from './GlobalSearch.vue'
import { useUserStore } from '../stores/user'
import { getUnreadCount } from '../api/message'

const props = defineProps({
  links: { type: Array, default: null },
  showSecondary: { type: Boolean, default: true },
  secondaryText: { type: String, default: '登录' },
  secondaryTo: { type: String, default: '/login' },
  actionText: { type: String, default: '开始使用' },
  actionTo: { type: String, default: '/login' },
  showUserInfo: { type: Boolean, default: false },
})

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const scrolled = ref(false)
const siteLogo = ref('')
async function loadBranding() {
  if (!user.token) return
  try {
    const result = await getBranding()
    siteLogo.value = result.data?.siteLogo || ''
  } catch { /* 品牌配置不可用时保留默认图标。 */ }
}
const dropdownOpen = ref(false)
const mobileMenuOpen = ref(false)
const dropdownRef = ref(null)
const mobileMenuRef = ref(null)

// 一次点击即切换（避免外部点击监听与按钮点击竞争导致要多点几次）
function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value
  dropdownOpen.value = false
}

// ============ 按端自动配置导航链接 ============
const sectionLinks = {
  student: [
    { label: '首页', to: '/home' },
    { label: '职位', to: '/jobs' },
    { label: 'AI 面试', to: '/ai-interview' },
    { label: '简历诊断', to: '/resume-diagnose' },
    { label: '数据看板', to: '/data-dashboard' },
    { label: '立方看板', to: '/cube-dashboard' },
    { label: '面经社区', to: '/experience-community' },
    { label: '投递', to: '/applications' },
    { label: '消息', to: '/messages' },
    { label: '面试', to: '/interviews' },
    { label: '面试日历', to: '/interview-calendar' },
    { label: '信誉度', to: '/credit' },
    { label: 'Offer', to: '/offers' },
  ],
  company: [
    { label: '首页', to: '/company/dashboard' },
    { label: '职位管理', to: '/company/jobs' },
    { label: '简历管理', to: '/company/resumes' },
    { label: '面试管理', to: '/company/interviews' },
    { label: '招聘漏斗', to: '/company/funnel' },
    { label: 'Offer', to: '/company/offers' },
    { label: '企业资料', to: '/company/profile' },
  ],
  admin: [
    { label: '首页', to: '/admin/dashboard' },
    { label: '用户管理', to: '/admin/users' },
    { label: '职位审核', to: '/admin/jobs' },
    { label: '企业审核', to: '/admin/companies' },
    { label: '审计风控', to: '/admin/audit' },
    { label: '系统配置', to: '/admin/settings' },
  ],
}

// 当前路由命中该链接时高亮（同端子路径也算命中，如 /admin/users/x 命中 /admin/users）
function isLinkActive(item) {
  if (item.to) {
    const to = item.to
    if (to === '/') return route.path === '/'
    return route.path === to || route.path.startsWith(to + '/')
  }
  if (item.href && item.href.startsWith('#')) {
    return route.path === '/' && window.location.hash === item.href
  }
  return false
}

const currentSection = computed(() => route.meta?.section || '')
const activeLinks = computed(() => {
  // 优先使用路由 meta.section 自动匹配，确保同端各页面链接一致
  if (currentSection.value && sectionLinks[currentSection.value]) {
    return sectionLinks[currentSection.value]
  }
  // 有显式 links prop 时使用它（welcome / login 等无 section 页面）
  if (props.links) return props.links
  return [
    { label: '首页', to: '/' },
    { label: '职位', href: '#jobs' },
  ]
})

// ============ 消息角标 ============
const unreadCount = ref(0)

async function loadUnread() {
  // 学生端拉取系统通知真实未读数；企业/管理员暂无统一未读接口，保持 0
  if (currentSection.value !== 'student') {
    unreadCount.value = 0
    return
  }
  try {
    const res = await getUnreadCount()
    unreadCount.value = Number(res.data) || 0
  } catch {
    unreadCount.value = 0
  }
}
const messageTarget = computed(() => {
  if (currentSection.value === 'company') return '/company/chat'
  if (currentSection.value === 'admin') return '/admin/notifications'
  return '/messages'
})
const messageLabel = computed(() => {
  if (currentSection.value === 'company') return '在线沟通'
  if (currentSection.value === 'admin') return '消息通知'
  return '消息通知'
})

// ============ 头像与名称 ============
const avatarChar = computed(() => {
  const name = user.userInfo?.nickname || user.userInfo?.username || '芽'
  return name.charAt(0)
})
const displayName = computed(() => user.userInfo?.nickname || user.userInfo?.username || '职芽用户')

// ============ 滚动效果 ============
function onScroll() {
  scrolled.value = window.scrollY > 20
}

// 点击外部关闭下拉
function onClickOutside(e) {
  if (dropdownRef.value && !dropdownRef.value.contains(e.target)) {
    dropdownOpen.value = false
  }
  // 点击菜单容器外关闭移动端菜单（用精确 ref，避免与按钮自身点击竞争）
  if (mobileMenuRef.value && !mobileMenuRef.value.contains(e.target)) {
    mobileMenuOpen.value = false
  }
}

function handleLogout() {
  dropdownOpen.value = false
  user.logout()
  router.push('/login')
}

// 路由变化时关闭所有弹层，并刷新未读数
watch(() => route.path, () => {
  dropdownOpen.value = false
  mobileMenuOpen.value = false
  loadUnread()
})

onMounted(() => {
  loadBranding()
  window.addEventListener('branding-updated', loadBranding)
  window.addEventListener('scroll', onScroll)
  document.addEventListener('click', onClickOutside)
  loadUnread()
})

onBeforeUnmount(() => {
  window.removeEventListener('branding-updated', loadBranding)
  window.removeEventListener('scroll', onScroll)
  document.removeEventListener('click', onClickOutside)
})
</script>

<style scoped>
/* 导航链接过多时横向滚动，避免挤压 Logo 与操作区 */
.nav-links-scroll {
  gap: 14px;
  flex: 1 1 auto;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
  padding: 4px 2px;
}
.nav-links-scroll::-webkit-scrollbar { display: none; }
.nav-links-scroll .nav-link { white-space: nowrap; flex-shrink: 0; }
@media (min-width: 1280px) { .nav-links-scroll { gap: 22px; } }
.mobile-menu-item.active {
  color: var(--brand);
  font-weight: 700;
  background: color-mix(in srgb, var(--brand) 10%, transparent);
}

.user-dropdown-wrap {
  position: relative;
}

.user-dropdown {
  position: absolute;
  top: calc(100% + 12px);
  right: 0;
  min-width: 260px;
  border-radius: 20px;
  padding: 8px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow), 0 20px 60px -12px rgba(0,0,0,.12);
  z-index: 100;
}
html.dark .user-dropdown {
  border-color: rgba(124, 107, 255, .22);
  box-shadow: 0 20px 60px -12px rgba(0, 0, 0, .6), 0 0 1px rgba(124, 107, 255, .2);
}

.dropdown-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px 14px;
}

.dropdown-divider {
  height: 1px;
  background: var(--line);
  margin: 4px 10px;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text);
  cursor: pointer;
  transition: background .15s, color .15s;
  width: 100%;
  text-align: left;
}

.dropdown-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}

.dropdown-danger:hover {
  background: color-mix(in srgb, #ef4444 8%, transparent);
  color: #ef4444;
}

.dropdown-admin {
  background: color-mix(in srgb, var(--brand) 6%, transparent);
  color: var(--brand);
  font-weight: 600;
}
.dropdown-admin:hover {
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
}

/* 消息角标 */
.msg-badge {
  position: absolute;
  top: -2px;
  right: -2px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  border: 2px solid var(--bg);
  box-shadow: 0 2px 8px rgba(239, 68, 68, .4);
}

/* 移动端汉堡按钮：仅用背景/颜色反馈，不做位移旋转，保证点击命中稳定 */
.hamburger-btn {
  width: 40px; height: 40px;
  display: inline-flex; align-items: center; justify-content: center;
  border-radius: 14px;
  background: var(--card-solid);
  border: 1px solid var(--card-border);
  color: var(--text);
  cursor: pointer;
  transition: background .2s, color .2s, border-color .2s;
}
html:not(.dark) .hamburger-btn { border-color: rgba(0, 0, 0, .12); }
.hamburger-btn:hover, .hamburger-btn[aria-expanded="true"] {
  color: var(--brand);
  border-color: var(--brand);
  background: color-mix(in srgb, var(--brand) 10%, transparent);
}

/* 汉堡按钮容器：菜单相对它定位在正下方 */
.mobile-menu-wrap {
  position: relative;
}

/* 移动端菜单：对齐到汉堡图标正下方（右对齐） */
.mobile-menu {
  position: absolute;
  top: calc(100% + 12px);
  right: 0;
  left: auto;
  transform: none;
  width: 300px;
  max-width: calc(100vw - 32px);
  border-radius: 20px;
  padding: 8px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow), 0 20px 60px -12px rgba(0,0,0,.12);
  z-index: 100;
}
html.dark .mobile-menu {
  border-color: rgba(124, 107, 255, .22);
  box-shadow: 0 20px 60px -12px rgba(0, 0, 0, .6);
}
.mobile-menu-item {
  display: block;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 500;
  color: var(--text);
  transition: background .15s, color .15s;
}
.mobile-menu-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}
.mobile-menu-cta {
  text-align: center;
  font-weight: 700;
  color: var(--brand);
  background: color-mix(in srgb, var(--brand) 8%, transparent);
}

/* 下拉动画 */
.dropdown-enter-active {
  transition: all .25s cubic-bezier(.4, 0, .2, 1);
}
.dropdown-leave-active {
  transition: all .18s ease;
}
.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(.96);
}
.mobile-menu.dropdown-enter-from,
.mobile-menu.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(.96);
  transform-origin: top right;
}
</style>
