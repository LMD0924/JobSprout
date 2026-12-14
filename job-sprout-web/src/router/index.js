import { createRouter, createWebHistory } from 'vue-router'
import { ElNotification } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'welcome',
      component: () => import('@/components/welcome.vue'),
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/components/login/AuthView.vue'),
    },

    // =================== 学生 / 求职者端 ===================
    {
      path: '/home',
      name: 'home',
      component: () => import('@/views/HomeView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('@/views/ProfileView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/profile/security',
      name: 'profile-security',
      component: () => import('@/views/ProfileSecurityView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/resume',
      name: 'resume',
      component: () => import('@/views/ResumeView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/chat',
      name: 'chat',
      component: () => import('@/views/ChatView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/jobs',
      name: 'jobs',
      component: () => import('@/views/JobsView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/jobs/:id',
      name: 'job-detail',
      component: () => import('@/views/JobDetailView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/applications',
      name: 'applications',
      component: () => import('@/views/ApplicationsView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/messages',
      name: 'messages',
      component: () => import('@/views/MessagesView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/interviews',
      name: 'interviews',
      component: () => import('@/views/InterviewsView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/interview-calendar',
      name: 'interview-calendar',
      component: () => import('@/views/InterviewCalendarView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/ai-interview',
      name: 'ai-interview',
      component: () => import('@/views/AiInterviewView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/resume-diagnose',
      name: 'resume-diagnose',
      component: () => import('@/views/ResumeDiagnoseView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/data-dashboard',
      name: 'data-dashboard',
      component: () => import('@/views/DataDashboardView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/cube-dashboard',
      name: 'cube-dashboard',
      component: () => import('@/views/CubeDashboardView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/credit',
      name: 'credit',
      component: () => import('@/views/CreditView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/experience-community',
      name: 'experience-community',
      component: () => import('@/views/ExperienceCommunityView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },
    {
      path: '/offers',
      name: 'offers',
      component: () => import('@/views/OffersView.vue'),
      meta: { requiresAuth: true, section: 'student' },
    },

    // =================== 招聘方 / 企业端 ===================
    {
      path: '/company',
      redirect: '/company/dashboard',
    },
    {
      path: '/company/dashboard',
      name: 'company-dashboard',
      component: () => import('@/views/company/CompanyDashboard.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/jobs',
      name: 'company-jobs',
      component: () => import('@/views/company/CompanyJobs.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/resumes',
      name: 'company-resumes',
      component: () => import('@/views/company/CompanyResumes.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/interviews',
      name: 'company-interviews',
      component: () => import('@/views/company/CompanyInterviews.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/chat',
      name: 'company-chat',
      component: () => import('@/views/company/CompanyChat.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/profile',
      name: 'company-profile',
      component: () => import('@/views/company/CompanyProfile.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/funnel',
      name: 'company-funnel',
      component: () => import('@/views/company/CompanyFunnelView.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },
    {
      path: '/company/offers',
      name: 'company-offers',
      component: () => import('@/views/company/CompanyOffersView.vue'),
      meta: { requiresAuth: true, section: 'company' },
    },

    // =================== 管理员后台 ===================
    {
      path: '/admin',
      redirect: '/admin/dashboard',
    },
    {
      path: '/admin/dashboard',
      name: 'admin-dashboard',
      component: () => import('@/views/admin/AdminDashboard.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/users',
      name: 'admin-users',
      component: () => import('@/views/admin/UserManage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/jobs',
      name: 'admin-jobs',
      component: () => import('@/views/admin/JobManage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/companies',
      name: 'admin-companies',
      component: () => import('@/views/admin/CompanyManage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/applications',
      name: 'admin-applications',
      component: () => import('@/views/admin/ApplicationManage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/interviews',
      name: 'admin-interviews',
      component: () => import('@/views/admin/InterviewManage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/chat',
      name: 'admin-chat',
      component: () => import('@/views/admin/ChatMonitor.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/notifications',
      name: 'admin-notifications',
      component: () => import('@/views/admin/NotificationManage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/settings',
      name: 'admin-settings',
      component: () => import('@/views/admin/SystemSettings.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },
    {
      path: '/admin/audit',
      name: 'admin-audit',
      component: () => import('@/views/admin/AuditView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, section: 'admin' },
    },

    {
      path: '/companies/:id',
      name: 'company-detail',
      component: () => import('@/views/CompanyDetailView.vue'),
      meta: { requiresAuth: true },
    },
    // =================== 404 兜底 ===================
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue'),
    },
  ],
})

// 各身份对应的首页
const HOME_BY_ROLE = { STUDENT: '/home', COMPANY: '/company/dashboard', ADMIN: '/admin/dashboard' }
const SECTION_ROLE = { student: 'STUDENT', company: 'COMPANY', admin: 'ADMIN' }
const ROLE_NAME = { STUDENT: '普通用户', COMPANY: '企业', ADMIN: '管理员' }

router.beforeEach((to) => {
  const user = useUserStore()
  const isLoggedIn = !!user.token

  // 公开页面：欢迎页、登录/注册页
  const isPublic = to.path === '/' || to.path === '/login'

  // 已登录用户访问登录页：直接进入对应身份首页
  if (to.path === '/login' && isLoggedIn) {
    return { path: HOME_BY_ROLE[user.role] || '/home' }
  }

  // 欢迎页始终可访问（公开落地页），不因失效 token 被劫持跳转
  if (isPublic) return true

  // 未登录：任何非公开页面（含 404 兜底）一律跳登录，并记录来源
  if (!isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 已登录：角色权限校验，meta.section 与用户身份不匹配则提示无权限并回到自己的首页
  if (to.meta.section) {
    const requiredRole = SECTION_ROLE[to.meta.section]
    if (user.role !== requiredRole) {
      const current = ROLE_NAME[user.role] || '未知'
      ElNotification.error({
        title: '无权限访问',
        message: '当前登录身份为「' + current + '」，无法访问该页面',
      })
      return { path: HOME_BY_ROLE[user.role] || '/login' }
    }
  }

  return true
})

export default router
