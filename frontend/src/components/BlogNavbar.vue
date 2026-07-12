<template>
  <header class="blog-navbar" :class="{ 'is-scrolled': scrolled }">
    <div class="navbar-inner">
      <router-link to="/" class="logo">
        <span class="logo-text">derive’s Blogs</span>
      </router-link>

      <nav class="nav-links">
        <router-link to="/" class="nav-item">博客</router-link>
        <router-link to="/archive" class="nav-item">归档</router-link>
      </nav>

      <div class="nav-actions">
        <el-tooltip :content="isDark ? '切换浅色模式' : '切换暗黑模式'" placement="bottom">
          <button class="theme-toggle" @click="themeStore.toggle()">
            <el-icon :size="20">
              <Sunny v-if="isDark" />
              <Moon v-else />
            </el-icon>
          </button>
        </el-tooltip>
        <router-link to="/admin" class="admin-link">
          <el-icon :size="18"><Setting /></el-icon>
        </router-link>
      </div>
    </div>
  </header>
  <div class="navbar-placeholder"></div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
  scrollThreshold: { type: Number, default: 50 }
})

const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)
const scrolled = ref(false)

const handleScroll = () => {
  scrolled.value = window.scrollY > props.scrollThreshold
}

onMounted(() => window.addEventListener('scroll', handleScroll))
onUnmounted(() => window.removeEventListener('scroll', handleScroll))
</script>

<style scoped>
.blog-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: var(--bg-nav);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid transparent;
  transition: all var(--transition);
}

.blog-navbar.is-scrolled {
  border-bottom-color: var(--border-color);
  box-shadow: var(--shadow);
}

.navbar-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-primary);
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  background: linear-gradient(135deg, var(--accent), var(--pink));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-links {
  display: flex;
  gap: 4px;
}

.nav-item {
  padding: 8px 18px;
  border-radius: 20px;
  color: var(--text-secondary);
  font-size: 14px;
  transition: all var(--transition);
}

.nav-item:hover,
.nav-item.router-link-active {
  color: var(--accent);
  background: rgba(155, 127, 212, 0.08);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.theme-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition);
}

.theme-toggle:hover {
  background: rgba(155, 127, 212, 0.1);
  color: var(--accent);
}

.admin-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  color: var(--text-muted);
  transition: all var(--transition);
}

.admin-link:hover {
  background: rgba(155, 127, 212, 0.1);
  color: var(--accent);
}

.navbar-placeholder {
  height: 64px;
}

@media (max-width: 768px) {
  .nav-links {
    display: none;
  }
}
</style>
