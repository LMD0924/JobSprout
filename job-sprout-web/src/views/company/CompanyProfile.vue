<template>
  <div class="min-h-screen relative overflow-hidden bg-base">
    <!-- Background decoration -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- NavBar -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="发布职位"
      action-to="/company/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '工作台', to: '/company/dashboard' },
        { label: '职位管理', to: '/company/jobs' },
        { label: '简历管理', to: '/company/resumes' },
      ]"
    />

    <!-- Main content -->
    <main class="relative z-10 mx-auto max-w-[1000px] px-6 md:px-10 pt-36 pb-24">
      <!-- Page title section -->
      <section ref="titleRef" class="reveal glass-card p-8 md:p-10 mb-6">
        <div class="flex items-center gap-3 mb-3">
          <span class="h-px w-8 bg-brand"></span>
          <span class="text-sm font-semibold tracking-wider uppercase text-brand">企业设置</span>
        </div>
        <h1 class="text-3xl md:text-4xl font-bold text-gradient mb-2">企业信息</h1>
        <p class="text-sub text-base">管理企业资料、认证信息与展示偏好</p>
      </section>

      <!-- 企业 Logo card -->
      <section ref="logoRef" class="reveal glass-card p-6 md:p-8 mb-6">
        <div class="flex items-center gap-2 mb-5">
          <svg class="w-5 h-5 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
          </svg>
          <h2 class="text-lg font-semibold text-main">企业 Logo</h2>
        </div>
        <div class="flex flex-col md:flex-row items-start md:items-center gap-6">
          <div class="logo-preview shrink-0">
            <img v-if="form.logoUrl" :src="imageUrl(form.logoUrl)" alt="企业 Logo" class="w-[120px] h-[120px] object-cover" />
            <span v-else class="text-4xl font-bold text-brand">{{ form.name ? form.name.charAt(0) : '企' }}</span>
          </div>
          <div class="flex flex-col gap-3">
            <ImageUpload label="更换 Logo" :disabled="saving" @uploaded="setLogo" />
            <p class="text-hint text-sm">支持 JPG/PNG, 建议尺寸 200×200</p>
          </div>
        </div>
      </section>

      <!-- 基本信息表单 card -->
      <section ref="basicRef" class="reveal glass-card p-6 md:p-8 mb-6">
        <div class="flex items-center gap-2 mb-6">
          <svg class="w-5 h-5 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4" />
          </svg>
          <h2 class="text-lg font-semibold text-main">基本信息</h2>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-5">
          <!-- 企业名称 -->
          <div class="form-field md:col-span-2">
            <label class="form-label">企业名称</label>
            <input v-model="form.name" type="text" class="form-input" placeholder="请输入企业名称" />
          </div>

          <!-- 所属行业 -->
          <div class="form-field">
            <label class="form-label">所属行业</label>
            <el-select v-model="form.industry" placeholder="请选择所属行业" class="w-full" size="large">
              <el-option
                v-for="item in industryOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 企业规模 -->
          <div class="form-field">
            <label class="form-label">企业规模</label>
            <el-select v-model="form.scale" placeholder="请选择企业规模" class="w-full" size="large">
              <el-option
                v-for="item in scaleOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 所在城市 -->
          <div class="form-field">
            <label class="form-label">所在城市</label>
            <input v-model="form.city" type="text" class="form-input" placeholder="请输入所在城市" />
          </div>

          <!-- 详细地址 -->
          <div class="form-field">
            <label class="form-label">详细地址</label>
            <input v-model="form.address" type="text" class="form-input" placeholder="请输入详细地址" />
          </div>

          <!-- 一句话简介 -->
          <div class="form-field md:col-span-2">
            <label class="form-label">一句话简介</label>
            <input v-model="form.intro" type="text" class="form-input" placeholder="用一句话介绍您的企业" />
          </div>

          <!-- 详细描述 -->
          <div class="form-field md:col-span-2">
            <label class="form-label">详细描述</label>
            <textarea
              v-model="form.description"
              rows="5"
              class="form-input resize-none"
              placeholder="详细介绍企业的业务、文化、愿景等"
            ></textarea>
          </div>
        </div>
      </section>

      <!-- 企业认证 card -->
      <section ref="verifyRef" class="reveal glass-card p-6 md:p-8 mb-6">
        <div class="flex items-center justify-between mb-6">
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
            </svg>
            <h2 class="text-lg font-semibold text-main">企业认证</h2>
          </div>
          <span :class="['verify-badge', form.verified ? 'verified' : 'unverified']">
            <span class="dot"></span>
            {{ form.verified ? '已认证' : '未认证' }}
          </span>
        </div>
        <div class="flex flex-col gap-4">
          <p class="text-sub text-sm">
            上传营业执照以完成企业认证。认证通过后，企业主页将展示认证标识，提升求职者信任度。
          </p>
          <div class="license-upload">
            <div class="license-preview" v-if="form.licenseUrl">
              <img :src="imageUrl(form.licenseUrl)" alt="营业执照" />
            </div>
            <div class="license-placeholder" v-else>
              <svg class="w-10 h-10 text-hint" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M9 13h6m-3-3v6m-9 1V7a2 2 0 012-2h14a2 2 0 012 2v10a2 2 0 01-2 2H5a2 2 0 01-2-2z" />
              </svg>
              <p class="text-hint text-sm mt-2">请通过下方按钮上传营业执照</p>
              <p class="text-hint text-xs mt-1">支持 JPG / PNG / GIF，最大 5 MB</p>
            </div>
          </div>
          <ImageUpload label="上传营业执照" :disabled="saving" @uploaded="setLicense" />
          <p class="text-hint text-sm">上传后点击底部“保存修改”，材料将进入管理员审核。</p>
        </div>
      </section>

      <!-- 展示偏好 card -->
      <section ref="prefRef" class="reveal glass-card p-6 md:p-8 mb-6">
        <div class="flex items-center gap-2 mb-6">
          <svg class="w-5 h-5 text-brand" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
          <h2 class="text-lg font-semibold text-main">展示偏好</h2>
        </div>
        <div class="flex flex-col gap-1">
          <div class="pref-row">
            <div class="pref-info">
              <p class="pref-title">是否展示企业规模</p>
              <p class="pref-desc">在企业主页与职位详情中展示企业规模信息</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="form.prefShowScale" />
              <span class="toggle-slider"></span>
            </label>
          </div>
          <div class="pref-row">
            <div class="pref-info">
              <p class="pref-title">是否展示融资阶段</p>
              <p class="pref-desc">在企业主页中展示当前融资阶段</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="form.prefShowFunding" />
              <span class="toggle-slider"></span>
            </label>
          </div>
          <div class="pref-row">
            <div class="pref-info">
              <p class="pref-title">是否在职位列表中优先展示</p>
              <p class="pref-desc">本企业发布的职位将在职位列表中获得更高的展示权重</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="form.prefPriorityList" />
              <span class="toggle-slider"></span>
            </label>
          </div>
        </div>
      </section>
    </main>

    <!-- Save bar -->
    <div class="save-bar">
      <div class="mx-auto max-w-[1000px] px-6 md:px-10 flex items-center justify-end gap-3">
        <button class="btn-ghost" @click="loadProfile">取消</button>
        <button class="btn-brand inline-flex items-center gap-2" :disabled="saving" @click="handleSave">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" />
          </svg>
          {{ saving ? '保存中…' : '保存修改' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { imageUrl } from '@/api/file'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getCompanyInfo, updateCompanyInfo } from '@/api/company'

// Scroll reveal animations
const titleRef = ref(null)
const logoRef = ref(null)
const basicRef = ref(null)
const verifyRef = ref(null)
const prefRef = ref(null)
useScrollAnimations()

// Industry options
const industryOptions = [
  { label: '互联网/IT', value: 'internet' },
  { label: '金融', value: 'finance' },
  { label: '教育/培训', value: 'education' },
  { label: '医疗/健康', value: 'healthcare' },
  { label: '制造业', value: 'manufacturing' },
  { label: '电子商务', value: 'ecommerce' },
  { label: '房地产', value: 'realestate' },
  { label: '文化传媒', value: 'media' },
  { label: '新能源', value: 'energy' },
  { label: '其他', value: 'other' },
]

// Scale options
const scaleOptions = [
  { label: '0-20人', value: '0-20' },
  { label: '20-99人', value: '20-99' },
  { label: '100-499人', value: '100-499' },
  { label: '500-999人', value: '500-999' },
  { label: '1000-9999人', value: '1000-9999' },
  { label: '10000人以上', value: '10000+' },
]

// 企业资料表单（真实接口）
const form = reactive({
  logoUrl: '',
  name: '',
  industry: '',
  scale: '',
  city: '',
  address: '',
  intro: '',
  description: '',
  verified: false,
  licenseUrl: '',
  prefShowScale: true,
  prefShowFunding: true,
  prefPriorityList: false,
})
const saving = ref(false)
function setLicense(image) {
  form.licenseUrl = image.url
  ElNotification.success({ title: '上传成功', message: '请保存修改以提交认证材料' })
}
function setLogo(image) {
  form.logoUrl = image.url
  ElNotification.success({ title: '上传成功', message: '请点击保存修改以更新企业 Logo' })
}

// 行业下拉 value 为 code，后端存中文，加载/保存时做转换
function industryLabel(code) {
  const o = industryOptions.find((x) => x.value === code)
  return o ? o.label : code
}
function industryCode(label) {
  const o = industryOptions.find((x) => x.label === label)
  return o ? o.value : (label || '')
}

async function loadProfile() {
  try {
    const res = await getCompanyInfo()
    const d = res.data
    if (!d) return
    form.licenseUrl = d.licenseUrl || ''
    form.logoUrl = d.logo || ''
    form.name = d.companyName || ''
    form.industry = d.industry ? industryCode(d.industry) : ''
    form.scale = d.size || ''
    form.city = d.city || ''
    form.address = d.address || ''
    form.intro = d.intro || ''
    form.description = d.description || ''
    form.verified = Number(d.auditStatus) === 1
  } catch (e) {
    console.error('企业信息加载失败', e)
    ElNotification.error({ title: '加载失败', message: '企业信息加载失败，请稍后重试' })
  }
}

async function handleSave() {
  if (!form.name.trim()) {
    ElNotification.warning({ title: '请填写企业名称' })
    return
  }
  saving.value = true
  try {
    await updateCompanyInfo({
      companyName: form.name.trim(),
      logo: form.logoUrl,
      licenseUrl: form.licenseUrl,
      industry: form.industry ? industryLabel(form.industry) : '',
      size: form.scale,
      city: form.city,
      address: form.address,
      intro: form.intro,
      description: form.description,
    })
    ElNotification.success({ title: '保存成功', message: '企业资料已更新' })
    loadProfile()
  } catch (e) {
    console.error('保存失败', e)
    ElNotification.error({ title: '保存失败', message: e?.result?.message || '请稍后重试' })
  } finally {
    saving.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
/* Page background follows global theme */
.bg-base {
  background-color: var(--bg);
}

/* Brand color utility (Tailwind does not register brand by default) */
.bg-brand {
  background: var(--brand);
}

/* Gradient title text */
.text-gradient {
  background: linear-gradient(135deg, var(--brand) 0%, var(--accent) 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: var(--brand);
}

/* Text levels (.text-brand is provided globally as var(--brand)) */
.text-main { color: var(--text); }
.text-sub  { color: var(--text-soft); }
.text-hint { color: var(--text-mute); }

/* Logo preview */
.logo-preview {
  width: 120px;
  height: 120px;
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid var(--card-border);
  background: var(--card-soft);
  display: flex;
  align-items: center;
  justify-content: center;
}
.logo-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* Form fields */
.form-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.form-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-soft);
}

/* Element Plus select overrides */
.form-field :deep(.el-select) {
  width: 100%;
}
.form-field :deep(.el-select .el-select__wrapper) {
  background: var(--card-soft);
  border: 1px solid var(--card-border);
  border-radius: 10px;
  box-shadow: none;
  min-height: 44px;
}
.form-field :deep(.el-select .el-select__wrapper:hover) {
  border-color: color-mix(in srgb, var(--brand) 45%, var(--card-border));
}
.form-field :deep(.el-select .el-select__wrapper.is-focused) {
  border-color: var(--brand);
  box-shadow: 0 0 0 2px color-mix(in srgb, var(--brand) 15%, transparent);
}
.form-field :deep(.el-select__placeholder),
.form-field :deep(.el-select__selected-item) {
  color: var(--text);
}
.form-field :deep(.el-select__placeholder.is-transparent) {
  color: var(--text-mute);
}

/* Verification badge */
.verify-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
}
.verify-badge .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}
.verify-badge.verified {
  background: color-mix(in srgb, #16a34a 12%, transparent);
  color: #16a34a;
  border: 1px solid color-mix(in srgb, #16a34a 30%, transparent);
}
.verify-badge.verified .dot {
  background: #16a34a;
}
.verify-badge.unverified {
  background: color-mix(in srgb, #ca8a04 12%, transparent);
  color: #ca8a04;
  border: 1px solid color-mix(in srgb, #ca8a04 30%, transparent);
}
.verify-badge.unverified .dot {
  background: #ca8a04;
}

/* License upload */
.license-upload {
  border: 1px dashed var(--card-border);
  border-radius: 12px;
  background: var(--card-soft);
  padding: 24px;
  transition: all 0.2s ease;
}
.license-upload:hover {
  border-color: color-mix(in srgb, var(--brand) 50%, var(--card-border));
  background: color-mix(in srgb, var(--brand) 5%, var(--card-soft));
}
.license-preview {
  display: flex;
  justify-content: center;
}
.license-preview img {
  max-height: 200px;
  border-radius: 8px;
}
.license-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 16px;
}

/* Preference rows */
.pref-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid var(--line);
}
.pref-row:last-child {
  border-bottom: none;
}
.pref-info {
  flex: 1;
}
.pref-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  margin-bottom: 4px;
}
.pref-desc {
  font-size: 13px;
  color: var(--text-mute);
}

/* Toggle switch */
.toggle {
  position: relative;
  display: inline-block;
  width: 44px;
  height: 24px;
  flex-shrink: 0;
}
.toggle input {
  opacity: 0;
  width: 0;
  height: 0;
}
.toggle-slider {
  position: absolute;
  cursor: pointer;
  inset: 0;
  background: var(--bg-deep);
  border: 1px solid var(--card-border);
  border-radius: 999px;
  transition: 0.25s;
}
.toggle-slider::before {
  content: '';
  position: absolute;
  width: 18px;
  height: 18px;
  left: 2px;
  top: 50%;
  transform: translateY(-50%);
  background: var(--card-solid);
  border: 1px solid var(--card-border);
  border-radius: 50%;
  transition: 0.25s;
}
.toggle input:checked + .toggle-slider {
  background: linear-gradient(135deg, var(--brand), var(--accent));
  border-color: transparent;
}
.toggle input:checked + .toggle-slider::before {
  transform: translate(20px, -50%);
  border-color: transparent;
}

/* Save bar */
.save-bar {
  position: sticky;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 30;
  padding: 14px 0;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(16px) saturate(180%);
  -webkit-backdrop-filter: blur(16px) saturate(180%);
  border-top: 1px solid var(--nav-border);
}
</style>
