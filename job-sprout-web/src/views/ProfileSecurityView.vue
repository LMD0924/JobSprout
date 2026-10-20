<template>
  <div class="min-h-screen relative">
    <!-- Background -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- NavBar -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="浏览职位"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '个人信息', to: '/profile' },
        { label: '投递记录', to: '/applications' },
        { label: '消息', to: '/messages' },
      ]"
    />

    <!-- Content -->
    <main class="relative z-10 mx-auto max-w-[800px] px-6 md:px-10 pt-36 pb-24">
      <!-- Page Title Section -->
      <section ref="titleRef" class="glass-card p-8 md:p-10 mb-6 reveal">
        <div class="flex items-start gap-4">
          <div class="security-icon-wrap">
            <svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 2l8 4v6c0 5-3.5 8.5-8 10-4.5-1.5-8-5-8-10V6l8-4z" />
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4" />
            </svg>
          </div>
          <div class="flex-1">
            <span class="block text-brand font-semibold tracking-wider mb-2">— 账号安全</span>
            <h1 class="text-3xl md:text-4xl font-bold text-white mb-3">账号安全</h1>
            <p class="text-white/60 leading-relaxed">
              管理你的密码、绑定方式与第三方账号，保障账户安全。建议定期更新密码并开启多重验证。
            </p>
          </div>
        </div>
      </section>

      <!-- 修改密码 Card -->
      <section ref="passwordRef" class="glass-card p-8 md:p-10 mb-6 reveal">
        <div class="flex items-center gap-3 mb-6">
          <svg class="w-6 h-6 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M7 11V7a5 5 0 0110 0v4M5 11h14a2 2 0 012 2v7a2 2 0 01-2 2H5a2 2 0 01-2-2v-7a2 2 0 012-2z" />
          </svg>
          <h2 class="text-xl font-semibold text-white">修改密码</h2>
        </div>
        <form @submit.prevent="handleSavePassword" class="space-y-5">
          <div>
            <label class="block text-sm text-white/70 mb-2">当前密码</label>
            <input
              v-model="passwordForm.current"
              type="password"
              class="form-input"
              placeholder="请输入当前密码"
            />
          </div>
          <div>
            <label class="block text-sm text-white/70 mb-2">新密码</label>
            <input
              v-model="passwordForm.next"
              type="password"
              class="form-input"
              placeholder="8-20位，包含字母和数字"
            />
          </div>
          <div>
            <label class="block text-sm text-white/70 mb-2">确认新密码</label>
            <input
              v-model="passwordForm.confirm"
              type="password"
              class="form-input"
              placeholder="请再次输入新密码"
            />
          </div>
          <div class="flex justify-end">
            <button type="submit" class="btn-brand">保存修改</button>
          </div>
        </form>
      </section>

      <!-- 绑定手机 Card -->
      <section ref="phoneRef" class="glass-card p-8 md:p-10 mb-6 reveal">
        <div class="flex items-center gap-3 mb-6">
          <svg class="w-6 h-6 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M3 5a2 2 0 012-2h2.5a1 1 0 01.95.68l1.05 3.15a1 1 0 01-.29 1.05L7.5 9.5a13 13 0 005 5l1.62-1.71a1 1 0 011.05-.29l3.15 1.05a1 1 0 01.68.95V17a2 2 0 01-2 2h-1A16 16 0 014 6V5z" />
          </svg>
          <h2 class="text-xl font-semibold text-white">绑定手机</h2>
        </div>
        <div v-if="!phoneForm.editing" class="flex items-center justify-between flex-wrap gap-4">
          <div class="flex items-center gap-3">
            <span class="text-white/60 text-sm">当前绑定：</span>
            <span class="text-white font-medium">{{ maskedPhone || '暂未绑定' }}</span>
            <span v-if="maskedPhone" class="px-2 py-0.5 text-xs rounded-full bg-green-500/20 text-green-300 border border-green-500/30">已绑定</span>
            <span v-else class="px-2 py-0.5 text-xs rounded-full bg-amber-500/20 text-amber-300 border border-amber-500/30">未绑定</span>
          </div>
          <button class="btn-ghost" @click="phoneForm.editing = true">更换手机号</button>
        </div>
        <div v-else class="space-y-5">
          <div>
            <label class="block text-sm text-white/70 mb-2">新手机号</label>
            <input
              v-model="phoneForm.newPhone"
              type="tel"
              class="form-input"
              placeholder="请输入新手机号"
            />
          </div>
          <div>
            <label class="block text-sm text-white/70 mb-2">验证码</label>
            <div class="flex gap-3">
              <input
                v-model="phoneForm.code"
                type="text"
                class="form-input flex-1"
                placeholder="请输入验证码"
              />
              <button
                class="btn-ghost whitespace-nowrap"
                :disabled="phoneForm.countdown > 0"
                @click="handleSendCode('phone')"
              >
                {{ phoneForm.countdown > 0 ? `${phoneForm.countdown}s 后重发` : '获取验证码' }}
              </button>
            </div>
          </div>
          <div class="flex justify-end gap-3">
            <button class="btn-ghost" @click="cancelPhoneEdit">取消</button>
            <button class="btn-brand" @click="handleSavePhone">确认更换</button>
          </div>
        </div>
      </section>

      <!-- 绑定邮箱 Card -->
      <section ref="emailRef" class="glass-card p-8 md:p-10 mb-6 reveal">
        <div class="flex items-center gap-3 mb-6">
          <svg class="w-6 h-6 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M3 7a2 2 0 012-2h14a2 2 0 012 2v10a2 2 0 01-2 2H5a2 2 0 01-2-2V7z" />
            <path stroke-linecap="round" stroke-linejoin="round" d="M3 7l9 6 9-6" />
          </svg>
          <h2 class="text-xl font-semibold text-white">绑定邮箱</h2>
        </div>
        <div class="flex items-center justify-between flex-wrap gap-4">
          <div class="flex items-center gap-3">
            <span class="text-white/60 text-sm">当前绑定：</span>
            <span class="text-white font-medium">{{ maskedEmail || '暂未绑定' }}</span>
            <span v-if="maskedEmail" class="px-2 py-0.5 text-xs rounded-full bg-green-500/20 text-green-300 border border-green-500/30">已绑定</span>
            <span v-else class="px-2 py-0.5 text-xs rounded-full bg-amber-500/20 text-amber-300 border border-amber-500/30">未绑定</span>
          </div>
          <button class="btn-ghost" @click="handleEditEmail">更换邮箱</button>
        </div>
      </section>

      <!-- 第三方账号 Card -->
      <section ref="thirdPartyRef" class="glass-card p-8 md:p-10 mb-6 reveal">
        <div class="flex items-center gap-3 mb-6">
          <svg class="w-6 h-6 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 2a10 10 0 100 20 10 10 0 000-20z" />
            <path stroke-linecap="round" stroke-linejoin="round" d="M2 12h20M12 2a15 15 0 010 20M12 2a15 15 0 000 20" />
          </svg>
          <h2 class="text-xl font-semibold text-white">第三方账号</h2>
        </div>
        <div class="space-y-4">
          <div
            v-for="item in thirdPartyAccounts"
            :key="item.platform"
            class="flex items-center justify-between flex-wrap gap-4 py-3 border-b border-white/10 last:border-0"
          >
            <div class="flex items-center gap-3">
              <span class="third-party-icon" :class="item.colorClass">
                <svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" :d="item.icon" />
                </svg>
              </span>
              <div>
                <div class="text-white font-medium">{{ item.platform }}</div>
                <div class="text-white/50 text-xs">{{ item.bound ? `已绑定 ${item.account}` : '未绑定' }}</div>
              </div>
            </div>
            <button
              :class="item.bound ? 'btn-ghost' : 'btn-brand'"
              @click="handleToggleThirdParty(item)"
            >
              {{ item.bound ? '解绑' : '绑定' }}
            </button>
          </div>
        </div>
      </section>

      <!-- 注销账号 Card (Danger Zone) -->
      <section ref="dangerRef" class="glass-card danger-card p-8 md:p-10 reveal">
        <div class="flex items-center gap-3 mb-6">
          <svg class="w-6 h-6 text-red-400" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
          </svg>
          <h2 class="text-xl font-semibold text-red-400">注销账号</h2>
        </div>
        <p class="text-white/70 leading-relaxed mb-4">
          注销账号将永久删除你的所有数据，包括简历、投递记录、收藏与消息，且无法恢复。
        </p>
        <ul class="text-white/60 text-sm space-y-2 mb-6 list-disc pl-5">
          <li>你的个人信息和简历将被永久删除</li>
          <li>所有投递记录和面试邀请将被清空</li>
          <li>已购买的增值服务将立即失效，不予退款</li>
          <li>账号注销后无法恢复，请谨慎操作</li>
        </ul>
        <div class="flex justify-end">
          <button class="btn-danger" @click="showDeleteConfirm = true">注销账号</button>
        </div>
      </section>
    </main>

    <!-- 注销确认弹窗 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click.self="showDeleteConfirm = false">
      <div class="modal-content">
        <div class="flex items-center gap-3 mb-4">
          <svg class="w-8 h-8 text-red-400" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
          </svg>
          <h3 class="text-lg font-semibold text-white">确认注销账号</h3>
        </div>
        <p class="text-white/70 mb-6">
          此操作不可撤销，请输入 <span class="text-red-400 font-medium">注销账号</span> 以确认。
        </p>
        <input
          v-model="deleteConfirmText"
          type="text"
          class="form-input mb-6"
          placeholder="请输入「注销账号」"
        />
        <div class="flex justify-end gap-3">
          <button class="btn-ghost" @click="showDeleteConfirm = false">取消</button>
          <button
            class="btn-danger"
            :disabled="deleteConfirmText !== '注销账号'"
            @click="handleDeleteAccount"
          >
            确认注销
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { useRouter } from 'vue-router'
import { getUserProfile, updateUserProfile, changePassword } from '@/api/user'

useScrollAnimations()
const router = useRouter()

const titleRef = ref(null)
const passwordRef = ref(null)
const phoneRef = ref(null)
const emailRef = ref(null)
const thirdPartyRef = ref(null)
const dangerRef = ref(null)

// 当前用户资料
const rawProfile = ref(null)
const maskedPhone = ref('')
const maskedEmail = ref('')

function maskPhone(p) {
  if (!p) return ''
  return String(p).replace(/^(\d{3})\d{4}(\d{4})$/, '$1****$2')
}
function maskEmail(e) {
  if (!e) return ''
  const at = String(e).indexOf('@')
  if (at <= 0) return String(e)
  return String(e).slice(0, 1) + '****' + String(e).slice(at)
}

async function loadSecurity() {
  try {
    const res = await getUserProfile()
    if (res.data) {
      rawProfile.value = res.data
      maskedPhone.value = maskPhone(res.data.phone)
      maskedEmail.value = maskEmail(res.data.email)
    }
  } catch (e) {
    console.error('账号信息加载失败', e)
  }
}
onMounted(loadSecurity)

// 修改密码表单
const passwordForm = ref({
  current: '',
  next: '',
  confirm: '',
})

// 手机绑定表单
const phoneForm = ref({
  editing: false,
  newPhone: '',
  code: '',
  countdown: 0,
})

let phoneTimer = null

// 注销账号
const showDeleteConfirm = ref(false)
const deleteConfirmText = ref('')

// 第三方账号（后端暂无 OAuth 绑定，统一显示未绑定）
const thirdPartyAccounts = ref([
  {
    platform: '微信',
    account: '未绑定',
    bound: false,
    colorClass: 'icon-wechat',
    icon: 'M8.5 6a1.5 1.5 0 100 3 1.5 1.5 0 000-3zm6 0a1.5 1.5 0 100 3 1.5 1.5 0 000-3zM12 4a8 8 0 00-7.5 11.1L3 18l3.2-1A8 8 0 1012 4z',
  },
  {
    platform: 'QQ',
    account: '未绑定',
    bound: false,
    colorClass: 'icon-qq',
    icon: 'M12 2a10 10 0 100 20 10 10 0 000-20zM8 10a2 2 0 114 0 2 2 0 01-4 0zm4 0a2 2 0 114 0 2 2 0 01-4 0zm-2 5a4 4 0 008 0',
  },
  {
    platform: 'GitHub',
    account: '未绑定',
    bound: false,
    colorClass: 'icon-github',
    icon: 'M12 2a10 10 0 00-3.16 19.49c.5.09.68-.22.68-.48v-1.7c-2.78.6-3.37-1.34-3.37-1.34-.45-1.16-1.1-1.47-1.1-1.47-.9-.62.07-.6.07-.6 1 .07 1.53 1.03 1.53 1.03.9 1.52 2.34 1.08 2.91.83.09-.65.35-1.09.63-1.34-2.22-.25-4.55-1.11-4.55-4.94 0-1.09.39-1.98 1.03-2.68-.1-.25-.45-1.27.1-2.65 0 0 .84-.27 2.75 1.02a9.56 9.56 0 015 0c1.91-1.29 2.75-1.02 2.75-1.02.55 1.38.2 2.4.1 2.65.64.7 1.03 1.59 1.03 2.68 0 3.84-2.34 4.69-4.57 4.94.36.31.68.92.68 1.85v2.74c0 .27.18.58.69.48A10 10 0 0012 2z',
  },
])

async function handleSavePassword() {
  const { current, next, confirm } = passwordForm.value
  if (!current || !next || !confirm) {
    ElNotification({ title: '提示', message: '请填写完整', type: 'warning' })
    return
  }
  if (next !== confirm) {
    ElNotification({ title: '提示', message: '两次输入的新密码不一致', type: 'warning' })
    return
  }
  if (next.length < 6) {
    ElNotification({ title: '提示', message: '新密码至少 6 位', type: 'warning' })
    return
  }
  try {
    await changePassword({ oldPassword: current, newPassword: next })
    passwordForm.value = { current: '', next: '', confirm: '' }
    ElNotification({ title: '修改成功', message: '密码已更新，下次登录请使用新密码', type: 'success' })
  } catch (e) {
    console.error('密码修改失败', e)
    ElNotification.error({ title: '修改失败', message: e?.result?.message || '请稍后重试' })
  }
}

function handleSendCode() {
  // 短信网关尚未接入，验证码功能暂不可用，可直接保存新手机号
  ElNotification({ title: '暂未开通', message: '短信验证码服务暂未开通，可直接保存新手机号', type: 'info' })
}

function cancelPhoneEdit() {
  phoneForm.value.editing = false
  phoneForm.value.newPhone = ''
  phoneForm.value.code = ''
  if (phoneTimer) {
    clearInterval(phoneTimer)
    phoneTimer = null
  }
  phoneForm.value.countdown = 0
}

async function handleSavePhone() {
  const np = phoneForm.value.newPhone.trim()
  if (!/^1\d{10}$/.test(np)) {
    ElNotification({ title: '手机号格式错误', message: '请输入正确的 11 位手机号', type: 'warning' })
    return
  }
  try {
    await updateUserProfile({
      nickname: rawProfile.value?.nickname,
      email: rawProfile.value?.email || null,
      phone: np,
      avatar: rawProfile.value?.avatar || null,
    })
    if (rawProfile.value) rawProfile.value.phone = np
    maskedPhone.value = maskPhone(np)
    cancelPhoneEdit()
    ElNotification({ title: '更换成功', message: '手机号已更新', type: 'success' })
  } catch (e) {
    console.error('手机号更新失败', e)
    ElNotification.error({ title: '更换失败', message: e?.result?.message || '请稍后重试' })
  }
}

function handleEditEmail() {
  // 邮箱在“个人信息”页统一维护
  router.push('/profile')
}

function handleToggleThirdParty(item) {
  ElNotification({ title: '暂未开放', message: item.platform + ' 账号绑定功能即将上线', type: 'info' })
}

function handleDeleteAccount() {
  ElNotification({ title: '暂未开放', message: '账号注销功能即将上线，如需帮助请联系管理员', type: 'info' })
  showDeleteConfirm.value = false
  deleteConfirmText.value = ''
}

onUnmounted(() => {
  if (phoneTimer) {
    clearInterval(phoneTimer)
    phoneTimer = null
  }
})
</script>

<style scoped>
.security-icon-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: rgba(var(--brand-rgb, 99, 102, 241), 0.15);
  border: 1px solid rgba(var(--brand-rgb, 99, 102, 241), 0.3);
  color: var(--brand, #6366f1);
  flex-shrink: 0;
}

.security-icon-wrap svg {
  width: 28px;
  height: 28px;
}

.danger-card {
  border: 1px solid rgba(239, 68, 68, 0.4);
  box-shadow: 0 0 0 1px rgba(239, 68, 68, 0.1), 0 20px 50px rgba(0, 0, 0, 0.25);
}

.btn-danger {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 600;
  font-size: 14px;
  color: #fff;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border: 1px solid rgba(239, 68, 68, 0.5);
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-danger:hover:not(:disabled) {
  background: linear-gradient(135deg, #f87171, #ef4444);
  box-shadow: 0 6px 18px rgba(239, 68, 68, 0.35);
  transform: translateY(-1px);
}

.btn-danger:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.third-party-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  flex-shrink: 0;
}

.third-party-icon svg {
  width: 22px;
  height: 22px;
}

.icon-wechat {
  background: rgba(34, 197, 94, 0.15);
  border: 1px solid rgba(34, 197, 94, 0.3);
  color: #22c55e;
}

.icon-qq {
  background: rgba(59, 130, 246, 0.15);
  border: 1px solid rgba(59, 130, 246, 0.3);
  color: #3b82f6;
}

.icon-github {
  background: rgba(168, 85, 247, 0.15);
  border: 1px solid rgba(168, 85, 247, 0.3);
  color: #a855f7;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 60;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(6px);
  padding: 20px;
}

.modal-content {
  width: 100%;
  max-width: 440px;
  padding: 28px;
  border-radius: 18px;
  background: rgba(20, 22, 30, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.btn-ghost:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
