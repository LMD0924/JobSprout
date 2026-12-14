<template>
  <div class="auth-page min-h-screen flex items-center justify-center px-4 py-10">
    <!-- 背景装饰 -->
    <div class="auth-decoration auth-decoration-one"></div>
    <div class="auth-decoration auth-decoration-two"></div>

    <!-- 右上角主题切换 -->
    <div class="fixed top-6 right-6 z-50">
      <ThemeToggle />
    </div>

    <!-- 内联 Toast -->
    <transition name="toast">
      <div v-if="toast.show" class="auth-toast" :class="toast.type" @click="toast.show = false">
        <span class="toast-icon">{{ toast.type === 'success' ? '✓' : '✕' }}</span>
        <div>
          <p class="toast-title">{{ toast.title }}</p>
          <p class="toast-msg">{{ toast.message }}</p>
        </div>
      </div>
    </transition>

    <!-- 主卡片 -->
    <div class="auth-shell" :class="{ 'is-flipped': isRegister }">
      <!-- 左栏：表单区 -->
      <div class="auth-form-side">
        <!-- 登录表单 -->
        <transition name="fade-slide" mode="out-in">
          <div v-if="!isRegister" key="login" class="auth-form-inner">
            <p class="mb-3 text-sm font-semibold text-brand">SIGN IN</p>
            <h2 class="text-4xl font-black mb-2">欢迎回来</h2>
            <p class="mb-8 muted">
              <TypeWriter
                :texts="[
                  '登录你的职芽账号，继续职业旅程。',
                  '智能职位推荐，精准匹配你的方向。',
                  '与企业 HR 实时沟通，快速拿 offer。',
                ]"
                :type-speed="55"
                :pause-time="2000"
              />
            </p>

            <form @submit.prevent="submitLogin" novalidate>
              <div class="form-group">
                <label class="form-label">用户名</label>
                <input
                  v-model="loginForm.username"
                  type="text"
                  class="form-input"
                  :class="{ error: loginErrors.username }"
                  placeholder="请输入用户名"
                  @blur="validateLoginField('username')"
                />
                <p v-if="loginErrors.username" class="form-error">{{ loginErrors.username }}</p>
              </div>

              <div class="form-group">
                <label class="form-label">密码</label>
                <div class="input-wrap">
                  <input
                    v-model="loginForm.password"
                    :type="showLoginPwd ? 'text' : 'password'"
                    class="form-input pr-11"
                    :class="{ error: loginErrors.password }"
                    placeholder="请输入密码"
                    @blur="validateLoginField('password')"
                  />
                  <button type="button" class="pwd-toggle" @click="showLoginPwd = !showLoginPwd" tabindex="-1">
                    {{ showLoginPwd ? '🙈' : '👁' }}
                  </button>
                </div>
                <p v-if="loginErrors.password" class="form-error">{{ loginErrors.password }}</p>
              </div>

              <button type="submit" class="btn-brand auth-submit mt-3 w-full rounded-2xl py-3.5 text-sm font-bold" :disabled="loading">
                {{ loading ? '登录中…' : '登录' }}
              </button>
            </form>
          </div>

          <!-- 注册表单 -->
          <div v-else key="register" class="auth-form-inner">
            <p class="mb-3 text-sm font-semibold text-brand">SIGN UP</p>
            <h2 class="text-4xl font-black mb-2">创建账号</h2>
            <p class="mb-6 muted">
              <TypeWriter
                :texts="[
                  '加入职芽，开启你的职业旅程。',
                  '一键生成简历，投递进度实时追踪。',
                  '让每一颗职芽，都找到生长的土壤。',
                ]"
                :type-speed="55"
                :pause-time="2000"
              />
            </p>

            <form @submit.prevent="submitRegister" novalidate>
              <!-- 身份选择 -->
              <div class="form-group">
                <label class="form-label">选择身份</label>
                <div class="role-selector">
                  <div
                    class="role-card"
                    :class="{ active: registerForm.role === 'STUDENT' }"
                    @click="registerForm.role = 'STUDENT'; registerErrors.role = ''"
                  >
                    <div class="role-icon">🎓</div>
                    <div class="role-label">普通用户 / 求职者</div>
                    <div class="role-desc">找工作、投简历</div>
                  </div>
                  <div
                    class="role-card"
                    :class="{ active: registerForm.role === 'COMPANY' }"
                    @click="registerForm.role = 'COMPANY'; registerErrors.role = ''"
                  >
                    <div class="role-icon">🏢</div>
                    <div class="role-label">招聘方 / 企业</div>
                    <div class="role-desc">发布职位、招人才</div>
                  </div>
                </div>
                <p v-if="registerErrors.role" class="form-error">{{ registerErrors.role }}</p>
              </div>

              <div class="form-group">
                <label class="form-label">昵称</label>
                <input
                  v-model="registerForm.nickname"
                  type="text"
                  class="form-input"
                  :class="{ error: registerErrors.nickname }"
                  placeholder="请输入昵称（如：张同学、字节跳动）"
                  @blur="validateRegisterField('nickname')"
                />
                <p v-if="registerErrors.nickname" class="form-error">{{ registerErrors.nickname }}</p>
              </div>

              <div class="form-group">
                <label class="form-label">用户名</label>
                <input
                  v-model="registerForm.username"
                  type="text"
                  class="form-input"
                  :class="{ error: registerErrors.username }"
                  placeholder="登录用户名（4-20位）"
                  @blur="validateRegisterField('username')"
                />
                <p v-if="registerErrors.username" class="form-error">{{ registerErrors.username }}</p>
              </div>

              <div class="form-group">
                <label class="form-label">邮箱</label>
                <input
                  v-model="registerForm.email"
                  type="email"
                  class="form-input"
                  :class="{ error: registerErrors.email }"
                  placeholder="请输入邮箱"
                  @blur="validateRegisterField('email')"
                />
                <p v-if="registerErrors.email" class="form-error">{{ registerErrors.email }}</p>
              </div>

              <div class="form-group">
                <label class="form-label">密码</label>
                <div class="input-wrap">
                  <input
                    v-model="registerForm.password"
                    :type="showRegPwd ? 'text' : 'password'"
                    class="form-input pr-11"
                    :class="{ error: registerErrors.password }"
                    placeholder="请输入密码（6-20位）"
                    @blur="validateRegisterField('password')"
                  />
                  <button type="button" class="pwd-toggle" @click="showRegPwd = !showRegPwd" tabindex="-1">
                    {{ showRegPwd ? '🙈' : '👁' }}
                  </button>
                </div>
                <p v-if="registerErrors.password" class="form-error">{{ registerErrors.password }}</p>
              </div>

              <button type="submit" class="btn-brand auth-submit mt-3 w-full rounded-2xl py-3.5 text-sm font-bold" :disabled="loading">
                {{ loading ? '注册中…' : '注册' }}
              </button>
            </form>
          </div>
        </transition>
      </div>

      <!-- 右栏：介绍 + 切换按钮 -->
      <div class="auth-intro-side">
        <div class="auth-intro-inner">
          <div class="flex items-center gap-3 mb-8">
            <span class="auth-symbol">芽</span>
            <span class="text-xl font-black text-white">职芽<span class="text-violet-200">.</span></span>
          </div>

          <transition name="fade-slide" mode="out-in">
            <div v-if="!isRegister" key="intro-login">
              <h3 class="text-3xl xl:text-4xl font-black text-white leading-tight mb-5">
                还没有账号？<br />
                <span class="auth-gradient">立即加入</span>职芽
              </h3>
              <p class="text-white/70 leading-7 mb-8 max-w-sm">
                创建账号，享受智能职位推荐、在线简历管理、与企业 HR 实时沟通。
              </p>
            </div>
            <div v-else key="intro-register">
              <h3 class="text-3xl xl:text-4xl font-black text-white leading-tight mb-5">
                已有账号？<br />
                <span class="auth-gradient">回到登录</span>继续
              </h3>
              <p class="text-white/70 leading-7 mb-8 max-w-sm">
                登录职芽，继续寻找适合你的机会，或与下一位优秀人才相遇。
              </p>
            </div>
          </transition>

          <button class="btn-intro" @click="toggleMode">
            {{ isRegister ? '去登录' : '去注册' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login, register } from '../../api/auth.js'
import { useUserStore } from '../../stores/user.js'
import ThemeToggle from '../ThemeToggle.vue'
import TypeWriter from '../TypeWriter.vue'
import { useScrollAnimations } from '../../composables/useScrollAnimations.js'

useScrollAnimations()

const router = useRouter()
const route = useRoute()
const user = useUserStore()

const isRegister = ref(false)
const loading = ref(false)
const showLoginPwd = ref(false)
const showRegPwd = ref(false)

// Toast 通知
const toast = reactive({ show: false, type: 'success', title: '', message: '' })
function showToast(type, title, message) {
  toast.type = type
  toast.title = title
  toast.message = message
  toast.show = true
  setTimeout(() => { toast.show = false }, 3500)
}

function toggleMode() {
  isRegister.value = !isRegister.value
}

// ---------------- 登录 ----------------
const loginForm = reactive({ username: '', password: '' })
const loginErrors = reactive({ username: '', password: '' })

function validateLoginField(field) {
  loginErrors[field] = ''
  if (field === 'username' && !loginForm.username.trim()) loginErrors.username = '请输入用户名'
  if (field === 'password') {
    if (!loginForm.password) loginErrors.password = '请输入密码'
    else if (loginForm.password.length < 6) loginErrors.password = '密码至少 6 位'
  }
}

function validateLoginForm() {
  validateLoginField('username')
  validateLoginField('password')
  return !loginErrors.username && !loginErrors.password
}

async function submitLogin() {
  if (!validateLoginForm()) return
  loading.value = true
  try {
    const result = await login(loginForm)
    const data = result?.data ?? result
    user.setSession(data.token, data.userInfo)
    showToast('success', '登录成功', `欢迎回来，${data.userInfo?.nickname || data.userInfo?.username || '职芽用户'}`)
    const homeByRole = { STUDENT: '/home', COMPANY: '/company/dashboard', ADMIN: '/admin/dashboard' }
    const fallback = homeByRole[data.userInfo?.role] || '/home'
    const redirect = route.query.redirect ? String(route.query.redirect) : ''
    const target = redirect && redirect !== '/' && redirect !== '/login' ? redirect : fallback
    await router.push(target)
  } catch (error) {
    showToast('error', '登录失败', error?.result?.message || error?.response?.data?.message || error?.message || '请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

// ---------------- 注册 ----------------
const registerForm = reactive({ role: 'STUDENT', nickname: '', username: '', email: '', password: '' })
const registerErrors = reactive({ role: '', nickname: '', username: '', email: '', password: '' })

const emailRe = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function validateRegisterField(field) {
  registerErrors[field] = ''
  const val = (registerForm[field] || '').trim()
  switch (field) {
    case 'nickname':
      if (!val) registerErrors.nickname = '请输入昵称'
      break
    case 'username':
      if (!val) registerErrors.username = '请输入用户名'
      else if (val.length < 4 || val.length > 20) registerErrors.username = '用户名 4-20 位'
      break
    case 'email':
      if (!val) registerErrors.email = '请输入邮箱'
      else if (!emailRe.test(val)) registerErrors.email = '邮箱格式不正确'
      break
    case 'password':
      if (!val) registerErrors.password = '请输入密码'
      else if (val.length < 6 || val.length > 20) registerErrors.password = '密码 6-20 位'
      break
  }
}

function validateRegisterForm() {
  if (!registerForm.role) registerErrors.role = '请选择身份'
  validateRegisterField('nickname')
  validateRegisterField('username')
  validateRegisterField('email')
  validateRegisterField('password')
  return !registerErrors.role && !registerErrors.nickname && !registerErrors.username && !registerErrors.email && !registerErrors.password
}

async function submitRegister() {
  if (!validateRegisterForm()) return
  loading.value = true
  try {
    await register(registerForm)
    showToast('success', '注册成功', `欢迎加入职芽，${registerForm.nickname}！请登录`)
    loginForm.username = registerForm.username
    loginForm.password = ''
    isRegister.value = false
  } catch (error) {
    showToast('error', '注册失败', error?.result?.message || error?.response?.data?.message || error?.message || '请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style>
/* ============================================================
   登录 / 注册 左右翻转卡片
   ============================================================ */

.auth-page {
  position: relative;
  overflow: hidden;
  background: var(--bg, #F4F5FA);
  color: var(--text, #14172A);
}
html.dark .auth-page {
  background: var(--bg, #000);
  color: var(--text, #F2F3F8);
}

/* 背景光斑 */
.auth-decoration {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  pointer-events: none;
  z-index: 0;
}
.auth-decoration-one {
  width: 42vw; height: 42vw;
  top: -16vw; left: -12vw;
  background: var(--glow-1, rgba(124, 107, 255, .35));
}
.auth-decoration-two {
  width: 36vw; height: 36vw;
  bottom: -14vw; right: -10vw;
  background: var(--glow-2, rgba(91, 75, 224, .25));
}
html.dark .auth-decoration { opacity: .55; }

/* ============ Toast ============ */
.auth-toast {
  position: fixed;
  top: 5.5rem;
  right: 1.5rem;
  z-index: 100;
  display: flex;
  align-items: flex-start;
  gap: 0.6rem;
  padding: 0.9rem 1.2rem;
  border-radius: 16px;
  backdrop-filter: blur(16px);
  box-shadow: 0 12px 40px -8px rgba(0, 0, 0, .2);
  cursor: pointer;
  max-width: 360px;
}
.auth-toast.success {
  background: rgba(76, 175, 80, .15);
  border: 1px solid rgba(76, 175, 80, .4);
}
.auth-toast.error {
  background: rgba(244, 67, 54, .15);
  border: 1px solid rgba(244, 67, 54, .4);
}
html.dark .auth-toast.success {
  background: rgba(76, 175, 80, .2);
}
html.dark .auth-toast.error {
  background: rgba(244, 67, 54, .2);
}
.toast-icon {
  font-size: 1.1rem;
  line-height: 1.4;
  flex-shrink: 0;
}
.toast-title {
  font-weight: 700;
  font-size: .9rem;
  margin: 0;
}
.toast-msg {
  font-size: .8rem;
  color: var(--text-mute, #969AB0);
  margin: 2px 0 0;
}

.toast-enter-active, .toast-leave-active {
  transition: all .3s cubic-bezier(.16, 1, .3, 1);
}
.toast-enter-from {
  opacity: 0;
  transform: translateX(40px);
}
.toast-leave-to {
  opacity: 0;
  transform: translateX(40px);
}

/* ============ 主卡片 ============ */
.auth-shell {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 960px;
  min-height: 600px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  border-radius: 32px;
  overflow: hidden;
  background: var(--card-solid, #F7F8FB);
  border: 1px solid var(--card-border, rgba(0, 0, 0, .10));
  box-shadow: 0 24px 60px -24px rgba(0, 0, 0, .15);
}

.auth-form-side,
.auth-intro-side {
  position: relative;
  transition: transform .8s cubic-bezier(.65, 0, .35, 1);
  will-change: transform;
}

.auth-form-side {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem 3.5rem;
  background: var(--card-solid, #F7F8FB);
  z-index: 2;
}
html.dark .auth-form-side {
  background: #0A0A0F;
}

.auth-form-inner {
  width: 100%;
  max-width: 380px;
}

.auth-intro-side {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  background: linear-gradient(150deg, var(--brand, #5B4BE0), var(--brand-2, #4A3BC9), var(--accent, #7C6BFF));
  color: #fff;
  z-index: 1;
  overflow: hidden;
}
html.dark .auth-intro-side {
  background: linear-gradient(150deg, #0A0A0F, #050508 60%, #0A0A1A);
  box-shadow: inset 0 0 0 1px rgba(124, 107, 255, .25);
}

.auth-intro-side::before {
  content: "";
  position: absolute;
  width: 60%; height: 60%;
  top: -20%; right: -20%;
  border-radius: 50%;
  background: rgba(255, 255, 255, .18);
  filter: blur(80px);
  pointer-events: none;
}
.auth-intro-side::after {
  content: "";
  position: absolute;
  width: 50%; height: 50%;
  bottom: -18%; left: -18%;
  border-radius: 50%;
  background: rgba(255, 255, 255, .12);
  filter: blur(80px);
  pointer-events: none;
}

.auth-intro-inner {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 360px;
}

/* ============ 翻转 ============ */
.auth-shell.is-flipped .auth-form-side {
  transform: translateX(100%);
  border-radius: 0 32px 32px 0;
}
.auth-shell.is-flipped .auth-intro-side {
  transform: translateX(-100%);
  border-radius: 32px 0 0 32px;
}

@media (max-width: 860px) {
  .auth-shell {
    grid-template-columns: 1fr;
    min-height: auto;
    max-width: 520px;
  }
  .auth-form-side,
  .auth-intro-side {
    padding: 2.5rem 1.75rem;
    transform: none !important;
  }
  .auth-intro-side {
    order: -1;
    padding: 2.25rem 1.75rem;
  }
  .auth-shell.is-flipped .auth-form-side,
  .auth-shell.is-flipped .auth-intro-side {
    border-radius: 0;
  }
}

/* ============ 文字 ============ */
.text-brand { color: var(--brand, #5B4BE0); }
.muted { color: var(--text-mute, #969AB0); }

.auth-symbol {
  width: 44px; height: 44px;
  display: inline-flex; align-items: center; justify-content: center;
  border-radius: 14px;
  background: rgba(255, 255, 255, .18);
  border: 1px solid rgba(255, 255, 255, .35);
  color: #fff;
  font-weight: 900;
  backdrop-filter: blur(8px);
}

.auth-gradient {
  background: linear-gradient(120deg, #C4B5FD, #fff, #A78BFA);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: authGrad 6s ease infinite;
}
@keyframes authGrad {
  0%,100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

/* ============ 表单组件 ============ */
.form-group {
  margin-bottom: 1rem;
}
.form-label {
  display: block;
  margin-bottom: 0.4rem;
  font-weight: 600;
  font-size: .85rem;
  color: var(--text-soft, #575C75);
}
.input-wrap {
  position: relative;
}
.form-input {
  width: 100%;
  padding: 0.7rem 0.9rem;
  border-radius: 14px;
  border: 1px solid rgba(0, 0, 0, .12);
  background: #FFFFFF;
  color: var(--text, #14172A);
  font-size: .9rem;
  outline: none;
  transition: border-color .25s, box-shadow .25s, background .25s;
  box-sizing: border-box;
}
.form-input::placeholder {
  color: var(--text-mute, #A0A4B8);
}
.form-input:focus {
  border-color: var(--brand, #5B4BE0);
  box-shadow: 0 0 0 3px rgba(91, 75, 224, .12);
}
.form-input.error {
  border-color: #F44336;
  box-shadow: 0 0 0 3px rgba(244, 67, 54, .1);
}
html.dark .form-input {
  background: rgba(255, 255, 255, .06);
  border-color: rgba(124, 107, 255, .25);
  color: var(--text, #F2F3F8);
}
html.dark .form-input::placeholder {
  color: rgba(255, 255, 255, .35);
}
html.dark .form-input:focus {
  border-color: var(--brand, #7C6BFF);
  background: rgba(255, 255, 255, .10);
  box-shadow: 0 0 0 3px rgba(124, 107, 255, .15);
}
html.dark .form-input.error {
  border-color: #F44336;
  background: rgba(244, 67, 54, .08);
}
.form-error {
  margin-top: 0.3rem;
  font-size: .75rem;
  color: #F44336;
}

/* 密码可见切换 */
.pwd-toggle {
  position: absolute;
  right: 0.6rem;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1.1rem;
  line-height: 1;
  padding: 0.25rem;
  opacity: .5;
  transition: opacity .2s;
}
.pwd-toggle:hover {
  opacity: 1;
}

/* ============ 按钮 ============ */
.btn-brand {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: var(--brand, #5B4BE0);
  background: #ECEDF2;
  border: 1px solid #C9CBD4;
  box-shadow: 0 2px 6px -2px rgba(0, 0, 0, .08);
  transition:
    transform .3s cubic-bezier(.16,1,.3,1),
    box-shadow .3s cubic-bezier(.16,1,.3,1),
    background .3s,
    border-color .3s,
    color .3s;
  cursor: pointer;
  overflow: hidden;
}
.btn-brand:hover {
  transform: translateY(-3px);
  background: #E3E5EC;
  border-color: #A9ACB8;
  box-shadow: 0 10px 22px -8px rgba(0, 0, 0, .22);
}
.btn-brand:active {
  transform: translateY(-1px) scale(.96);
  background: #DDE0E8;
  border-color: #8E91A0;
  box-shadow: 0 2px 6px -3px rgba(0, 0, 0, .2);
}
.btn-brand:disabled {
  opacity: .6;
  cursor: not-allowed;
  transform: none;
}
html.dark .btn-brand {
  color: #fff;
  background: linear-gradient(135deg, var(--brand, #7C6BFF), var(--brand-2, #6B5AE0));
  border: 1px solid rgba(167, 139, 250, .35);
  box-shadow: 0 0 0 1px rgba(167, 139, 250, .25) inset;
}
html.dark .btn-brand:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px -8px rgba(124, 107, 255, .8),
  0 0 0 1px rgba(167, 139, 250, .6) inset;
}
html.dark .btn-brand:active {
  transform: translateY(-1px) scale(.96);
}

.btn-intro {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0.85rem 2rem;
  border-radius: 16px;
  font-weight: 700;
  font-size: .9rem;
  color: #fff;
  background: rgba(255, 255, 255, .12);
  border: 1px solid rgba(255, 255, 255, .35);
  backdrop-filter: blur(8px);
  transition: all .3s cubic-bezier(.16,1,.3,1);
  cursor: pointer;
}
.btn-intro:hover {
  background: rgba(255, 255, 255, .22);
  transform: translateY(-3px);
  box-shadow: 0 10px 24px -8px rgba(0, 0, 0, .3);
}
.btn-intro:active {
  transform: translateY(-1px) scale(.96);
}
html.dark .btn-intro {
  background: rgba(124, 107, 255, .15);
  border-color: rgba(167, 139, 250, .5);
}
html.dark .btn-intro:hover {
  background: rgba(124, 107, 255, .28);
  box-shadow: 0 10px 24px -8px rgba(124, 107, 255, .7);
}

/* ============ 动画 ============ */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity .35s ease, transform .35s ease;
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}

/* ============ 角色选择卡片 ============ */
.role-selector {
  display: flex;
  gap: 0.75rem;
  width: 100%;
}
.role-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  padding: 0.9rem 0.5rem;
  border-radius: 16px;
  border: 2px solid var(--card-border, rgba(0, 0, 0, .10));
  background: var(--card-solid, #F7F8FB);
  cursor: pointer;
  transition: all .25s cubic-bezier(.16, 1, .3, 1);
  text-align: center;
}
.role-card:hover {
  border-color: var(--brand, #5B4BE0);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px -6px rgba(0, 0, 0, .12);
}
.role-card.active {
  border-color: var(--brand, #5B4BE0);
  background: rgba(91, 75, 224, .08);
  box-shadow: 0 0 0 3px rgba(91, 75, 224, .12);
}
.role-icon {
  font-size: 1.75rem;
  line-height: 1;
}
.role-label {
  font-weight: 700;
  font-size: .85rem;
  color: var(--text, #14172A);
}
.role-desc {
  font-size: .72rem;
  color: var(--text-mute, #969AB0);
}
html.dark .role-card {
  background: rgba(255, 255, 255, .04);
  border-color: rgba(124, 107, 255, .2);
}
html.dark .role-card.active {
  border-color: var(--brand, #7C6BFF);
  background: rgba(124, 107, 255, .12);
  box-shadow: 0 0 0 3px rgba(124, 107, 255, .15);
}
html.dark .role-label {
  color: var(--text, #F2F3F8);
}
</style>
