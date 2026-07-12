<template>
  <div :class="{ dark: themeStore.isDark }">
    <router-view />
  </div>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'
import { onMounted } from 'vue'

const themeStore = useThemeStore()

onMounted(() => {
  // 应用初始主题
  if (themeStore.isDark) {
    document.documentElement.classList.add('dark')
  }
})
</script>
