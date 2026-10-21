<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import GlassDialog from '@/components/GlassDialog.vue'
import { imageUrl } from '@/api/file'
import { getCompanyDetail } from '@/api/company'
import { useUserStore } from '@/stores/user'
const route = useRoute()
const user = useUserStore()
const company = ref(null)
const loading = ref(true)
const preview = ref(false)
const home = computed(() => ({ ADMIN: '/admin/companies', COMPANY: '/company/profile', STUDENT: '/jobs' })[user.role] || '/home')
const fields = [ ['industry', '所属行业'], ['size', '企业规模'], ['city', '所在城市'], ['address', '详细地址'], ['website', '官方网站'], ['contactName', '联系人'], ['contactPhone', '联系电话'], ['contactEmail', '联系邮箱'], ['id', '企业编号'], ['userId', '招聘账号编号'], ['createTime', '入驻时间'], ['updateTime', '更新时间'] ]
watch(() => route.params.id, async id => {
  loading.value = true
  company.value = null
  try { company.value = (await getCompanyDetail(id)).data }
  catch (e) { ElNotification.error({ title: '企业信息加载失败', message: e.message }) }
  finally { loading.value = false }
}, { immediate: true })
</script>
<template>
  <div class="min-h-screen relative">
    <div class="bg-grid"></div><div class="bg-glow g1"></div><div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="返回列表" :action-to="home" :links="[{ label: '企业信息', to: route.path }]" />
    <main class="relative max-w-[1120px] mx-auto px-5 md:px-10 pt-32 pb-20">
      <p class="text-sm font-semibold mb-5" style="color:var(--brand)">COMPANY / 企业主页</p>
      <p v-if="loading" class="glass-card p-8">正在加载…</p>
      <section v-else-if="company" class="space-y-6">
        <header class="glass-card p-7 md:p-10 flex flex-wrap items-center gap-6">
          <div class="w-24 h-24 rounded-3xl overflow-hidden flex items-center justify-center text-3xl font-bold" style="background:var(--card-soft);color:var(--brand)"><img v-if="company.logo" :src="imageUrl(company.logo)" alt="企业 Logo" class="w-full h-full object-cover" /><span v-else>{{ company.companyName?.charAt(0) }}</span></div>
          <div class="flex-1 min-w-0"><h1 class="text-3xl md:text-4xl font-black break-words">{{ company.companyName }}</h1><p class="mt-3 whitespace-pre-wrap" style="color:var(--text-soft)">{{ company.intro }}</p><p class="text-sm mt-4" style="color:var(--brand)">{{ {0:'等待审核',1:'审核通过',2:'审核未通过'}[company.auditStatus] || '' }}<span v-if="company.status != null"> · {{ company.status === 1 ? '正常' : '已冻结' }}</span></p></div>
        </header>
        <section class="glass-card p-7 md:p-10"><h2 class="text-xl font-bold mb-5">企业介绍</h2><p class="whitespace-pre-wrap leading-8 min-h-8" style="color:var(--text-soft)">{{ company.description }}</p></section>
        <section class="glass-card p-7 md:p-10"><h2 class="text-xl font-bold mb-6">企业资料</h2><dl class="grid sm:grid-cols-2 gap-x-10 gap-y-6"><div v-for="[key,label] in fields" :key="key"><dt class="text-sm mb-2" style="color:var(--text-soft)">{{ label }}</dt><dd class="min-h-6 break-words">{{ company[key] ?? '' }}</dd></div></dl></section>
        <section class="glass-card p-7 md:p-10"><h2 class="text-xl font-bold mb-5">认证信息</h2><p class="text-sm mb-2" style="color:var(--text-soft)">审核说明</p><p class="whitespace-pre-wrap min-h-6 mb-6">{{ company.auditRemark }}</p><p class="text-sm mb-3" style="color:var(--text-soft)">营业执照</p><button v-if="company.licenseUrl" class="block" aria-label="查看营业执照大图" @click="preview = true"><img :src="imageUrl(company.licenseUrl)" alt="营业执照" class="max-h-64 max-w-full rounded-xl" /></button></section>
      </section>
      <section v-else class="glass-card p-10 text-center" style="color:var(--text-soft)">暂无企业信息</section>
    </main>
    <GlassDialog v-model="preview" title="营业执照" width="900px"><img v-if="company?.licenseUrl" :src="imageUrl(company.licenseUrl)" alt="营业执照" class="w-full object-contain" /></GlassDialog>
  </div>
</template>
