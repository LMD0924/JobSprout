<template>
  <div class="profile-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- 导航栏 -->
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

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-12">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 个人中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">个人信息</h1>
        <p class="text-lg" style="color:var(--text-soft)">管理你的基本资料、联系方式与求职意向</p>
      </section>

      <div class="grid lg:grid-cols-[320px_1fr] gap-6">
        <!-- 左栏：头像卡 -->
        <aside class="reveal glass-card p-8 flex flex-col items-center text-center h-fit">
          <!-- 头像 -->
          <div class="relative mb-6">
            <div class="w-28 h-28 rounded-3xl btn-brand flex items-center justify-center text-white text-4xl font-black">
              <img v-if="user.userInfo?.avatar" :src="imageUrl(user.userInfo.avatar)" alt="个人头像" class="w-full h-full object-cover rounded-3xl" />
              <span v-else>{{ (user.userInfo?.nickname || user.userInfo?.username || '芽').charAt(0) }}</span>
            </div>
            <div class="mt-3"><ImageUpload label="更换头像" :disabled="avatarSaving" @uploaded="saveAvatar" /></div>
          </div>
          <h2 class="text-xl font-bold mb-1">{{ user.userInfo?.nickname || user.userInfo?.username || '职芽用户' }}</h2>
          <p class="text-sm mb-4" style="color:var(--text-mute)">{{ user.userInfo?.email || '未设置邮箱' }}</p>
          <span class="px-3 py-1 rounded-full text-xs font-medium" style="background:color-mix(in srgb,var(--brand) 12%,transparent);color:var(--brand)">
            {{ roleLabel }}
          </span>

          <div class="w-full mt-6 pt-6" style="border-top:1px solid var(--line)">
            <div class="flex items-center justify-between text-sm mb-3">
              <span style="color:var(--text-mute)">注册时间</span>
              <span class="font-medium">{{ formatDate(user.userInfo?.createTime) }}</span>
            </div>
            <div class="flex items-center justify-between text-sm mb-3">
              <span style="color:var(--text-mute)">上次登录</span>
              <span class="font-medium">今天</span>
            </div>
            <div class="flex items-center justify-between text-sm mb-3">
              <span style="color:var(--text-mute)">信誉度</span>
              <span class="font-bold" :style="{ color: creditColor }">{{ creditScore }} / 100</span>
            </div>
            <div class="credit-track mt-1 mb-4"><div class="credit-fill" :style="{ width: creditScore + '%', background: creditColor }"></div></div>
            <div class="flex items-center justify-between text-sm">
              <span style="color:var(--text-mute)">账号状态</span>
              <span class="font-medium" style="color:#22c55e">正常</span>
            </div>
          </div>
        </aside>

        <!-- 右栏：表单 -->
        <div class="flex flex-col gap-6">
          <!-- 基本资料 -->
          <section class="reveal glass-card p-8">
            <div class="flex items-center gap-3 mb-8">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,var(--brand) 12%,transparent);color:var(--brand)">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">基本资料</h3>
                <p class="text-xs" style="color:var(--text-mute)">你的身份与联系方式</p>
              </div>
            </div>

            <div class="grid md:grid-cols-2 gap-5">
              <div class="form-field">
                <label class="form-label">用户名</label>
                <input class="form-input" :value="user.userInfo?.username || ''" disabled />
              </div>
              <div class="form-field">
                <label class="form-label">昵称</label>
                <input class="form-input" v-model="form.nickname" placeholder="请输入昵称" />
              </div>
              <div class="form-field">
                <label class="form-label">邮箱</label>
                <input class="form-input" v-model="form.email" placeholder="请输入邮箱" />
              </div>
              <div class="form-field">
                <label class="form-label">手机号</label>
                <input class="form-input" v-model="form.phone" placeholder="请输入手机号" />
              </div>
              <div class="form-field">
                <label class="form-label">性别</label>
                <select class="form-input" v-model="form.gender">
                  <option value="">未设置</option>
                  <option value="male">男</option>
                  <option value="female">女</option>
                </select>
              </div>
              <div class="form-field">
                <label class="form-label">出生日期</label>
                <input class="form-input" type="date" v-model="form.birthday" />
              </div>
            </div>

            <div class="form-field mt-5">
              <label class="form-label">个人简介</label>
              <textarea class="form-input form-textarea" v-model="form.bio" rows="3" placeholder="一句话介绍自己，让企业更了解你"></textarea>
            </div>

            <div class="flex justify-end gap-3 mt-6">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold">取消</button>
              <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveBasic">保存修改</button>
            </div>
          </section>

          <!-- 求职意向 -->
          <section class="reveal glass-card p-8">
            <div class="flex items-center gap-3 mb-8">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,var(--accent) 12%,transparent);color:var(--accent)">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">求职意向</h3>
                <p class="text-xs" style="color:var(--text-mute)">你的求职目标与期望</p>
              </div>
            </div>

            <div class="grid md:grid-cols-2 gap-5">
              <div class="form-field">
                <label class="form-label">期望职位</label>
                <input class="form-input" v-model="intent.position" placeholder="如：Java 后端开发" />
              </div>
              <div class="form-field">
                <label class="form-label">期望城市</label>
                <input class="form-input" v-model="intent.city" placeholder="如：深圳 / 北京" />
              </div>
              <div class="form-field">
                <label class="form-label">期望薪资</label>
                <select class="form-input" v-model="intent.salary">
                  <option value="">不限</option>
                  <option value="5-10K">5-10K</option>
                  <option value="10-15K">10-15K</option>
                  <option value="15-20K">15-20K</option>
                  <option value="20-30K">20-30K</option>
                  <option value="30K+">30K+</option>
                </select>
              </div>
              <div class="form-field">
                <label class="form-label">求职状态</label>
                <select class="form-input" v-model="intent.status">
                  <option value="seeking">正在找工作</option>
                  <option value="watching">观望中</option>
                  <option value="hired">已找到工作</option>
                </select>
              </div>
            </div>

            <div class="form-field mt-5">
              <label class="form-label">技能标签</label>
              <div class="tags-input flex flex-wrap gap-2 p-3 rounded-xl" style="background:var(--bg-deep)">
                <span v-for="(tag, i) in intent.tags" :key="tag" class="tag-chip">
                  {{ tag }}
                  <button class="tag-remove" @click="removeTag(i)">&times;</button>
                </span>
                <input
                  class="flex-1 min-w-[120px] bg-transparent outline-none text-sm"
                  v-model="tagInput"
                  placeholder="输入技能后回车"
                  @keydown.enter.prevent="addTag"
                />
              </div>
            </div>

            <div class="flex justify-end gap-3 mt-6">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold">取消</button>
              <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveIntent">保存意向</button>
            </div>
          </section>

          <!-- 账号安全 -->
          <section class="reveal glass-card p-8">
            <div class="flex items-center gap-3 mb-8">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,#f59e0b 12%,transparent);color:#f59e0b">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">账号安全</h3>
                <p class="text-xs" style="color:var(--text-mute)">修改密码与安全设置</p>
              </div>
            </div>

            <div class="grid md:grid-cols-3 gap-5">
              <div class="security-item glass-card p-5">
                <div class="flex items-center justify-between mb-3">
                  <span class="text-sm font-bold">登录密码</span>
                  <span class="text-xs font-medium" style="color:#22c55e">已设置</span>
                </div>
                <p class="text-xs mb-4" style="color:var(--text-mute)">建议定期更换密码</p>
                <button class="btn-ghost w-full py-2 rounded-lg text-xs font-semibold" @click="showPwdModal = true">修改密码</button>
              </div>
              <div class="security-item glass-card p-5">
                <div class="flex items-center justify-between mb-3">
                  <span class="text-sm font-bold">邮箱绑定</span>
                  <span class="text-xs font-medium" :style="{ color: form.email ? '#22c55e' : '#f59e0b' }">{{ form.email ? '已绑定' : '未绑定' }}</span>
                </div>
                <p class="text-xs mb-4 truncate" style="color:var(--text-mute)">{{ form.email || '绑定后可找回密码' }}</p>
                <button class="btn-ghost w-full py-2 rounded-lg text-xs font-semibold">{{ form.email ? '更换邮箱' : '立即绑定' }}</button>
              </div>
              <div class="security-item glass-card p-5">
                <div class="flex items-center justify-between mb-3">
                  <span class="text-sm font-bold">手机绑定</span>
                  <span class="text-xs font-medium" :style="{ color: form.phone ? '#22c55e' : '#f59e0b' }">{{ form.phone ? '已绑定' : '未绑定' }}</span>
                </div>
                <p class="text-xs mb-4" style="color:var(--text-mute)">{{ form.phone || '绑定后可快捷登录' }}</p>
                <button class="btn-ghost w-full py-2 rounded-lg text-xs font-semibold">{{ form.phone ? '更换手机' : '立即绑定' }}</button>
              </div>
            </div>
          </section>
        </div>
      </div>
    </div>

    <!-- 修改密码弹窗 -->
    <transition name="modal">
      <div v-if="showPwdModal" class="modal-overlay" @click.self="showPwdModal = false">
        <div class="modal-card glass">
          <div class="flex items-center justify-between mb-6">
            <h3 class="text-xl font-bold">修改密码</h3>
            <button class="modal-close" @click="showPwdModal = false">&times;</button>
          </div>
          <div class="form-field mb-4">
            <label class="form-label">当前密码</label>
            <input class="form-input" type="password" v-model="pwd.old" placeholder="请输入当前密码" />
          </div>
          <div class="form-field mb-4">
            <label class="form-label">新密码</label>
            <input class="form-input" type="password" v-model="pwd.new" placeholder="至少 6 位" />
          </div>
          <div class="form-field mb-6">
            <label class="form-label">确认新密码</label>
            <input class="form-input" type="password" v-model="pwd.confirm" placeholder="再次输入新密码" />
          </div>
          <div class="flex justify-end gap-3">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showPwdModal = false">取消</button>
            <button class="magnetic btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="savePassword">确认修改</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { imageUrl } from '@/api/file'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { useUserStore } from '@/stores/user'
import { getUserProfile, updateUserProfile, changePassword } from '@/api/user'
import { getMyResume, createResume, updateResume } from '@/api/resume'
import { toDate } from '@/utils/format'

useScrollAnimations()

const user = useUserStore()

const roleLabel = computed(() => {
  const r = user.role.toLowerCase()
  if (r === 'admin') return '管理员'
  if (r === 'company') return '企业用户'
  return '学生用户'
})

// 信誉度（满分 100）
const creditScore = computed(() => user.userInfo?.creditScore ?? 100)
const creditColor = computed(() => {
  const v = creditScore.value
  if (v >= 80) return '#22c55e'
  if (v >= 60) return '#f59e0b'
  return '#ef4444'
})

// 基本资料
const form = reactive({
  nickname: user.userInfo?.nickname || user.userInfo?.username || '',
  email: user.userInfo?.email || '',
  phone: user.userInfo?.phone || '',
  gender: '',
  birthday: '',
  bio: '',
})

const rawUser = ref(null)
const rawResume = ref(null)

const RESUME_KEYS = ['realName', 'gender', 'birthday', 'phone', 'email', 'education', 'school', 'major', 'graduationYear', 'skills', 'selfIntro', 'projectExperience', 'internshipExperience', 'avatar']
function resumeToDTO(r) {
  const o = {}
  RESUME_KEYS.forEach((k) => { o[k] = r[k] ?? null })
  return o
}

async function loadProfile() {
  try {
    const [ures, rres] = await Promise.all([
      getUserProfile().catch(() => null),
      getMyResume().catch(() => null),
    ])
    if (ures && ures.data) {
      rawUser.value = ures.data
      user.setSession(user.token, ures.data)
      form.nickname = ures.data.nickname || form.nickname
      form.email = ures.data.email || ''
      form.phone = ures.data.phone || ''
    }
    if (rres && rres.data) {
      rawResume.value = rres.data
      form.gender = rres.data.gender === 1 ? 'female' : rres.data.gender === 0 ? 'male' : ''
      const bd = toDate(rres.data.birthday)
      form.birthday = bd ? `${bd.getFullYear()}-${String(bd.getMonth() + 1).padStart(2, '0')}-${String(bd.getDate()).padStart(2, '0')}` : ''
      form.bio = rres.data.selfIntro || ''
    }
  } catch (e) {
    console.error('资料加载失败', e)
  }
}
onMounted(loadProfile)

async function saveBasic() {
  const nickname = form.nickname.trim()
  if (!nickname) {
    ElNotification({ title: '请填写昵称', message: '昵称不能为空', type: 'warning' })
    return
  }
  try {
    const updated = await updateUserProfile({
      nickname,
      email: form.email || null,
      phone: form.phone || null,
      avatar: rawUser.value?.avatar || null,
    })
    user.setSession(user.token, updated.data)
    rawUser.value = updated.data
    const genderVal = form.gender === 'female' ? 1 : form.gender === 'male' ? 0 : null
    const base = rawResume.value ? resumeToDTO(rawResume.value) : {}
    const payload = {
      ...base,
      realName: rawResume.value?.realName || nickname,
      phone: form.phone || null,
      email: form.email || null,
      gender: genderVal,
      birthday: form.birthday || null,
      selfIntro: form.bio || null,
    }
    if (user.role.toUpperCase() !== 'STUDENT') {
      ElNotification.success({ title: '保存成功', message: '基本资料已更新' })
      return
    }
    if (rawResume.value && rawResume.value.id) {
      await updateResume(rawResume.value.id, payload)
    } else {
      const created = await createResume(payload)
      if (created.data && created.data.id) rawResume.value = { ...payload, id: created.data.id }
    }
    ElNotification({ title: '保存成功', message: '基本资料已更新', type: 'success' })
  } catch (e) {
    console.error('资料保存失败', e)
    ElNotification.error({ title: '保存失败', message: e?.result?.message || '请稍后重试' })
  }
}

const avatarSaving = ref(false)
async function saveAvatar(image) {
  avatarSaving.value = true
  try {
    const res = await updateUserProfile({ avatar: image.url })
    rawUser.value = res.data
    user.setSession(user.token, res.data)
    ElNotification.success({ title: '头像已更新', message: '新头像已保存' })
  } catch (e) {
    ElNotification.error({ title: '头像保存失败', message: e?.result?.message || '请重试' })
  } finally {
    avatarSaving.value = false
  }
}

// 求职意向
const intent = reactive({
  position: '',
  city: '',
  salary: '',
  status: 'seeking',
  tags: [],
})

const tagInput = ref('')

function addTag() {
  const v = tagInput.value.trim()
  if (v && !intent.tags.includes(v)) {
    intent.tags.push(v)
  }
  tagInput.value = ''
}

function removeTag(i) {
  intent.tags.splice(i, 1)
}

function saveIntent() {
  ElNotification({ title: '功能即将开放', message: '求职意向功能正在完善，暂未保存', type: 'info' })
}

// 修改密码
const showPwdModal = ref(false)
const pwd = reactive({ old: '', new: '', confirm: '' })

async function savePassword() {
  if (!pwd.old || !pwd.new || !pwd.confirm) {
    ElNotification({ title: '提示', message: '请填写完整', type: 'warning' })
    return
  }
  if (pwd.new !== pwd.confirm) {
    ElNotification({ title: '提示', message: '两次密码不一致', type: 'warning' })
    return
  }
  if (pwd.new.length < 6) {
    ElNotification({ title: '提示', message: '新密码至少 6 位', type: 'warning' })
    return
  }
  try {
    await changePassword({ oldPassword: pwd.old, newPassword: pwd.new })
    ElNotification({ title: '修改成功', message: '密码已更新，下次登录请使用新密码', type: 'success' })
    showPwdModal.value = false
    pwd.old = ''
    pwd.new = ''
    pwd.confirm = ''
  } catch (e) {
    console.error('密码修改失败', e)
    ElNotification.error({ title: '修改失败', message: e?.result?.message || '请稍后重试' })
  }
}

function formatDate(d) {
  if (!d) return '—'
  const date = new Date(d)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
/* 信誉度进度条 */
.credit-track {
  height: 6px;
  border-radius: 999px;
  background: color-mix(in srgb, var(--text-mute) 22%, transparent);
  overflow: hidden;
}
.credit-fill {
  height: 100%;
  border-radius: 999px;
  transition: width .4s ease, background .4s ease;
}
.form-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-soft);
}

.form-input {
  width: 100%;
  padding: 10px 14px;
  border-radius: 14px;
  border: 1px solid var(--glass-border);
  background: color-mix(in srgb, var(--glass-bg) 70%, transparent);
  backdrop-filter: blur(12px) saturate(180%);
  -webkit-backdrop-filter: blur(12px) saturate(180%);
  color: var(--text);
  font-size: 14px;
  outline: none;
  transition: border-color .15s, box-shadow .15s, background .15s;
}

.form-input:focus {
  border-color: var(--brand);
  background: var(--glass-bg-strong);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand) 14%, transparent), 0 1px 0 var(--glass-highlight) inset;
}

.form-input:disabled {
  opacity: .55;
  cursor: not-allowed;
}

.form-textarea {
  resize: vertical;
  font-family: inherit;
}

.tag-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
}

.tag-remove {
  font-size: 14px;
  line-height: 1;
  cursor: pointer;
  opacity: .6;
}

.tag-remove:hover {
  opacity: 1;
}

.security-item {
  border-radius: 16px;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, .35);
  backdrop-filter: blur(6px);
}

.modal-card {
  width: 90%;
  max-width: 420px;
  border-radius: 24px;
  padding: 28px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow), 0 30px 80px -16px rgba(0,0,0,.2);
}
html.dark .modal-card {
  border-color: rgba(124, 107, 255, .22);
  box-shadow: 0 30px 80px -16px rgba(124, 107, 255, .4);
}

.modal-close {
  font-size: 24px;
  line-height: 1;
  color: var(--text-mute);
  cursor: pointer;
  transition: color .15s;
}

.modal-close:hover {
  color: var(--text);
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity .2s;
}

.modal-enter-active .modal-card,
.modal-leave-active .modal-card {
  transition: transform .25s cubic-bezier(.4,0,.2,1);
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .modal-card,
.modal-leave-to .modal-card {
  transform: scale(.95) translateY(10px);
}
</style>
