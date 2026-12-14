<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import ImageUpload from '@/components/ImageUpload.vue'
import AvatarUpload from '@/components/AvatarUpload.vue'
import { imageUrl } from '@/api/file'
import { getCompanyInfo, updateCompanyInfo } from '@/api/company'

const form = ref({})
const saved = ref(null)
const loading = ref(true)
const saving = ref(false)
const fields = [
  ['companyName', '企业名称', 100], ['industry', '所属行业', 50], ['size', '企业规模', 30],
  ['city', '所在城市', 50], ['address', '详细地址', 200], ['website', '官方网站', 200],
  ['contactName', '联系人', 50], ['contactPhone', '联系电话', 20], ['contactEmail', '联系邮箱', 100],
]
const auditLabel = computed(() => ({ 0: '等待审核', 1: '审核通过', 2: '审核未通过' })[saved.value?.auditStatus] || '待完善资料')
// 信誉度（满分 100）
const creditScore = computed(() => saved.value?.creditScore ?? 100)
const creditColor = computed(() => {
  const v = creditScore.value
  if (v >= 80) return '#22c55e'
  if (v >= 60) return '#f59e0b'
  return '#ef4444'
})
function fill(data) {
  saved.value = { ...data }
  form.value = Object.fromEntries([...fields.map(f => f[0]), 'logo', 'licenseUrl', 'intro', 'description'].map(key => [key, data?.[key] ?? '']))
}
async function load() {
  loading.value = true
  try { fill((await getCompanyInfo()).data || {}) }
  catch (e) { ElNotification.error({ title: '资料加载失败', message: e.message }) }
  finally { loading.value = false }
}
function cancel() { if (saved.value) fill(saved.value) }
async function save() {
  if (saving.value || !saved.value) return
  saving.value = true
  try {
    fill((await updateCompanyInfo(form.value)).data)
    ElNotification.success({ title: '企业资料已保存', message: saved.value.auditStatus === 0 ? '请等待管理员审核，审核通过后可发布职位。' : '企业主页已同步更新。' })
  } catch (e) { ElNotification.error({ title: '保存失败', message: e.message }) }
  finally { saving.value = false }
}
onMounted(load)
</script>

<template>
  <div class="min-h-screen relative company-profile-page">
    <div class="bg-grid"></div><div class="bg-glow g1"></div><div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="职位管理" action-to="/company/jobs" :links="[{ label: '工作台', to: '/company/dashboard' }, { label: '职位管理', to: '/company/jobs' }, { label: '企业资料', to: '/company/profile' }]" />
    <main class="relative mx-auto max-w-[1200px] px-5 md:px-10 pt-32 pb-16">
      <header class="profile-heading">
        <div><p class="eyebrow">COMPANY PROFILE · 企业中心</p><h1 class="text-4xl md:text-5xl font-black tracking-tight mt-3">让人才认识你的企业</h1><p class="mt-4" style="color:var(--text-soft)">完善品牌、业务与联系信息，建立真实可信的企业主页。</p></div>
        <router-link v-if="saved?.id" :to="`/companies/${saved.id}`" class="btn-ghost px-5 py-3 rounded-xl shrink-0">查看企业主页 ↗</router-link>
      </header>
      <p v-if="loading" class="glass-card p-8 mt-8">正在加载企业资料…</p>
      <div v-else-if="!saved" class="glass-card p-8 mt-8"><button class="btn-brand px-5 py-3 rounded-xl" @click="load">重新加载</button></div>
      <form v-else class="profile-layout mt-8" @submit.prevent="save">
        <aside class="space-y-5">
          <section class="glass-card p-6">
            <div class="brand-preview"><img v-if="form.logo" :src="imageUrl(form.logo)" alt="企业 Logo" /><span v-else>{{ form.companyName?.charAt(0) || '企' }}</span></div>
            <h2 class="text-xl font-bold mt-4 break-words">{{ form.companyName }}</h2>
            <p class="text-sm mt-2 mb-5" style="color:var(--text-soft)">{{ form.intro }}</p>
            <ImageUpload label="上传企业 Logo" :disabled="saving" @uploaded="image => form.logo = image.url" />
          </section>
          <section class="glass-card p-6">
            <p class="eyebrow">认证进度</p><h2 class="text-lg font-bold mt-3">{{ auditLabel }}</h2>
            <div class="credit-box mt-4">
              <div class="flex items-center justify-between text-sm">
                <span style="color:var(--text-mute)">信誉度</span>
                <span class="font-bold" :style="{ color: creditColor }">{{ creditScore }} / 100</span>
              </div>
              <div class="credit-track mt-2"><div class="credit-fill" :style="{ width: creditScore + '%', background: creditColor }"></div></div>
              <p class="text-xs mt-2" style="color:var(--text-mute)">及时回复求职者的沟通消息可维护良好信誉</p>
            </div>
            <p v-if="saved.status === 0" class="mt-3 text-red-500">企业已被冻结，暂不能发布职位。</p>
            <p v-if="saved.auditStatus === 2" class="mt-3 text-sm whitespace-pre-wrap" style="color:var(--text-soft)">未通过原因：{{ saved.auditRemark }}</p>
            <p class="text-sm leading-6 mt-3" style="color:var(--text-soft)">修改企业名称或营业执照后需重新审核。审核通过后方可发布招聘职位。</p>
          </section>
        </aside>
        <div class="space-y-5 min-w-0">
          <section class="glass-card p-6 md:p-8">
            <h2 class="section-heading">01 / 基本资料</h2>
            <div class="profile-fields">
              <label v-for="[key, label, limit] in fields" :key="key" :class="{ 'wide': key === 'companyName' || key === 'address' }">
                <span>{{ label }}<span v-if="key === 'companyName'" class="text-red-500"> *</span></span>
                <input v-model="form[key]" :type="key === 'contactEmail' ? 'email' : 'text'" :required="key === 'companyName'" :maxlength="limit" :disabled="saving" :placeholder="`填写${label}`" />
              </label>
              <label class="wide"><span>一句话介绍</span><input v-model="form.intro" maxlength="255" :disabled="saving" placeholder="用一句话介绍企业" /></label>
              <label class="wide"><span>企业介绍</span><textarea v-model="form.description" rows="7" :disabled="saving" placeholder="介绍业务方向、团队文化与发展愿景"></textarea></label>
            </div>
          </section>
          <section class="glass-card p-6 md:p-8">
            <h2 class="section-heading">02 / 营业执照</h2>
            <img v-if="form.licenseUrl" :src="imageUrl(form.licenseUrl)" alt="营业执照" class="max-h-64 max-w-full object-contain rounded-xl mb-5" />
            <ImageUpload label="上传营业执照" :disabled="saving" @uploaded="image => form.licenseUrl = image.url" />
          </section>
          <section class="glass-card p-6 md:p-8"><h2 class="section-heading">03 / 账号头像</h2><AvatarUpload /><p class="text-sm mt-3" style="color:var(--text-soft)">头像上传后立即保存，并同步到导航栏。</p></section>
          <footer class="profile-actions glass-card">
            <span class="text-sm" style="color:var(--text-soft)">企业资料修改后请保存</span>
            <div class="flex gap-3"><button type="button" class="btn-ghost px-6 py-3 rounded-xl" :disabled="saving" @click="cancel">取消修改</button><button type="submit" class="btn-brand px-6 py-3 rounded-xl" :disabled="saving">{{ saving ? '保存中…' : '保存修改' }}</button></div>
          </footer>
        </div>
      </form>
    </main>
  </div>
</template>
<style scoped>
/* 信誉度进度条 */
.credit-box { padding-top: 2px; }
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
.profile-heading { display:flex; justify-content:space-between; gap:24px; align-items:center; }
.eyebrow { color:var(--brand); font-size:12px; font-weight:700; letter-spacing:.12em; }
.profile-layout { display:grid; grid-template-columns:280px minmax(0,1fr); gap:24px; align-items:start; }
.brand-preview { width:88px; height:88px; border-radius:24px; background:var(--card-soft); display:flex; align-items:center; justify-content:center; color:var(--brand); font-size:36px; font-weight:800; overflow:hidden; }
.brand-preview img { width:100%; height:100%; object-fit:cover; }
.section-heading { font-size:18px; font-weight:750; margin-bottom:24px; }
.profile-fields { display:grid; grid-template-columns:1fr 1fr; gap:20px; }
.profile-fields label { display:flex; flex-direction:column; gap:9px; font-size:13px; color:var(--text-soft); }
.profile-fields .wide { grid-column:1/-1; }
.profile-fields input,.profile-fields textarea { width:100%; padding:12px 14px; border:1px solid var(--line); border-radius:12px; background:var(--glass-bg); color:var(--text); outline:none; resize:vertical; }
.profile-fields input:focus,.profile-fields textarea:focus { border-color:var(--brand); box-shadow:0 0 0 3px color-mix(in srgb,var(--brand) 12%,transparent); }
.profile-actions { padding:20px 24px; display:flex; align-items:center; justify-content:space-between; gap:16px; flex-wrap:wrap; }
@media(max-width:850px) { .profile-layout { grid-template-columns:1fr; } .profile-heading { align-items:flex-start; flex-direction:column; } }
@media(max-width:540px) { .profile-fields { grid-template-columns:1fr; } .profile-actions>div { width:100%; } .profile-actions button { flex:1; } }
</style>
