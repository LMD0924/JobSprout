<script setup>
import { onMounted } from 'vue'
import { RouterView } from 'vue-router'
import GlassConfirmHost from './components/GlassConfirmHost.vue'
import CursorEffect from './components/CursorEffect.vue'
import PageTransition from './components/PageTransition.vue'
import ErrorBoundary from './components/ErrorBoundary.vue'
import BackButton from './components/BackButton.vue'
import { useThemeStore } from './stores/theme'

const theme = useThemeStore()

onMounted(() => {
  theme.initTheme()
})
</script>

<template>
  <CursorEffect />
  <ErrorBoundary>
    <RouterView />
  </ErrorBoundary>
  <PageTransition />
  <GlassConfirmHost />
  <BackButton />
</template>
