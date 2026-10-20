import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', () => {
  // 默认亮色主题，读取 localStorage 记忆
  const isDark = ref(localStorage.getItem('theme') === 'dark')

  function applyTheme(dark) {
    document.documentElement.classList.toggle('dark', dark)
    localStorage.setItem('theme', dark ? 'dark' : 'light')
  }

  function initTheme() {
    applyTheme(isDark.value)
  }

  function toggleTheme() {
    isDark.value = !isDark.value
    applyTheme(isDark.value)
  }

  return { isDark, initTheme, toggleTheme }
})
