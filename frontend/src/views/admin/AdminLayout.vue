<template>
  <div class="admin-layout-page" :class="{ dark: themeStore.isDark }">
    <!-- 登录拦截 -->
    <div v-if="!userStore.isLoggedIn" class="login-overlay">
      <div class="login-card">
        <div class="login-header">
          <h2>博客管理后台</h2>
          <p>请输入管理员账号登录</p>
        </div>
        <el-form @submit.prevent="handleLogin" size="large">
          <el-form-item>
            <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="User" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock"
                      show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleLogin" :loading="logining" style="width:100%">
              登录
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <!-- 管理后台 -->
    <template v-else>
      <!-- 侧边栏 -->
      <aside class="admin-sidebar-custom">
        <router-link to="/" class="sidebar-logo">
          <span class="logo-text">derive’s Blogs</span>
        </router-link>

        <el-menu
          :default-active="activeMenu"
          :router="true"
          :background-color="isDark ? '#21233a' : '#ffffff'"
          :text-color="isDark ? '#b8b0cc' : '#7b6b9a'"
          :active-text-color="isDark ? '#c8b8f0' : '#7b5ea7'"
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/admin/articles">
            <el-icon><Document /></el-icon>
            <span>文章管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/categories">
            <el-icon><Collection /></el-icon>
            <span>分类 & 标签</span>
          </el-menu-item>
        </el-menu>

        <div class="sidebar-footer">
          <button class="theme-btn" @click="themeStore.toggle()">
            <el-icon><Sunny v-if="themeStore.isDark" /><Moon v-else /></el-icon>
            <span>{{ themeStore.isDark ? '浅色模式' : '暗黑模式' }}</span>
          </button>
          <button class="logout-btn" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </button>
        </div>
      </aside>

      <!-- 主内容区 -->
      <main class="admin-main-custom">
        <router-view />
      </main>
    </template>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useThemeStore } from '@/stores/theme'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const themeStore = useThemeStore()
const userStore = useUserStore()
const isDark = computed(() => themeStore.isDark)

const loginForm = ref({ username: '', password: '' })
const logining = ref(false)

const activeMenu = computed(() => {
  const path = route.path
  if (path.includes('categories')) return '/admin/categories'
  if (path.includes('articles')) return '/admin/articles'
  return '/admin/dashboard'
})

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  logining.value = true
  try {
    await userStore.login(loginForm.value.username, loginForm.value.password)
    ElMessage.success('登录成功')
  } catch {
    // 错误已在拦截器处理
  } finally {
    logining.value = false
  }
}

const handleLogout = () => {
  userStore.logout()
}
</script>

<style scoped>
.admin-layout-page {
  display: flex;
  min-height: 100vh;
  background: var(--bg-primary);
}

/* 登录遮罩 */
.login-overlay {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-primary);
  z-index: 9999;
}

.login-card {
  width: 380px;
  padding: 40px 36px;
  background: var(--bg-card);
  border-radius: 16px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-hover);
}

.login-header {
  text-align: center;
  margin-bottom: 28px;
}

.login-icon {
  font-size: 42px;
  display: block;
  margin-bottom: 8px;
}

.login-header h2 {
  font-size: 22px;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.login-header p {
  font-size: 13px;
  color: var(--text-muted);
}

/* 侧边栏 */
.admin-sidebar-custom {
  width: 220px;
  background: var(--bg-secondary);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  transition: background var(--transition), border var(--transition);
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 20px 20px 28px;
  color: var(--text-primary);
  font-size: 18px;
  font-weight: 700;
  border-bottom: 1px solid var(--border-color);
}

.logo-icon { font-size: 24px; }

.logo-text {
  background: linear-gradient(135deg, var(--accent), var(--pink));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.admin-sidebar-custom :deep(.el-menu) {
  border-right: none;
  flex: 1;
  padding: 8px 0;
}

.admin-sidebar-custom :deep(.el-menu-item) {
  margin: 2px 8px;
  border-radius: 8px;
  font-size: 14px;
  height: 42px;
  line-height: 42px;
}

.admin-sidebar-custom :deep(.el-menu-item:hover) {
  background: rgba(155, 127, 212, 0.08) !important;
}

.admin-sidebar-custom :deep(.el-menu-item.is-active) {
  background: rgba(155, 127, 212, 0.12) !important;
}

.sidebar-footer {
  padding: 16px 12px;
  border-top: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.theme-btn, .logout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 10px 12px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition);
}

.theme-btn:hover, .logout-btn:hover {
  background: rgba(155, 127, 212, 0.08);
  color: var(--accent);
}

/* 主内容 */
.admin-main-custom {
  margin-left: 220px;
  flex: 1;
  padding: 24px;
  background: var(--bg-primary);
  min-height: 100vh;
  transition: background var(--transition);
}
</style>
