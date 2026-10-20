<template>
  <div class="not-found-page min-h-screen flex items-center justify-center">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <div class="relative text-center px-6 max-w-lg">
      <div class="text-[120px] md:text-[180px] font-black leading-none grad-text mb-4">404</div>
      <h1 class="text-2xl md:text-3xl font-bold mb-3">页面走丢了</h1>
      <p class="text-sm mb-8" style="color:var(--text-soft)">
        你访问的页面不存在或已被移除，请检查地址或返回首页
      </p>
      <div class="flex items-center justify-center gap-3">
        <button class="btn-brand px-6 py-3 rounded-2xl text-sm font-semibold" @click="goHome">返回首页</button>
        <button class="btn-ghost px-6 py-3 rounded-2xl text-sm font-semibold" @click="goBack">返回上一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const goHome = () => router.push('/home')
const goBack = () => router.go(-1)
</script>
